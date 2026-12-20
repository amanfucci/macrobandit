package at.macrobandit.app

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.DocumentsContract
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import io.flutter.FlutterInjector
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.embedding.engine.dart.DartExecutor
import io.flutter.plugin.common.MethodChannel
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

internal class DailyBackups(private val context: Context) {
    private val resolver = context.contentResolver
    private val preferences = context.getSharedPreferences("daily_backups", Context.MODE_PRIVATE)

    val tree: Uri?
        get() = preferences.getString("tree", null)?.let(Uri::parse)
    val generation: String?
        get() = preferences.getString("generation", null)
    val lastDate: String?
        get() = preferences.getString("last_date", null)

    fun status(): Map<String, Any?> {
        val folder = tree
        return mapOf(
            "folder" to preferences.getString("name", null),
            "enabled" to (generation != null),
            "lastDate" to lastDate,
            "error" to if (folder != null && !canWrite(folder)) "permission"
                else preferences.getString("error", null),
        )
    }

    fun canWrite(uri: Uri): Boolean =
        resolver.persistedUriPermissions.any { it.uri == uri && it.isWritePermission }

    fun setFolder(uri: Uri, flags: Int) {
        val old = tree
        val modes = flags and (Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        check(modes and Intent.FLAG_GRANT_WRITE_URI_PERMISSION != 0)
        resolver.takePersistableUriPermission(uri, modes)
        val document = DocumentsContract.buildDocumentUriUsingTree(uri, DocumentsContract.getTreeDocumentId(uri))
        val label = runCatching {
            resolver.query(document, arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME), null, null, null)
                ?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
        }.getOrNull() ?: DocumentsContract.getTreeDocumentId(uri).substringAfterLast('/')
        if (old != uri) {
            val wasEnabled = generation != null
            setEnabled(false)
            preferences.edit().putString("tree", uri.toString()).putString("name", label)
                .remove("last_date").remove("error").apply()
            if (old != null) {
                val grant = resolver.persistedUriPermissions.firstOrNull { it.uri == old }
                val releaseFlags = (if (grant?.isReadPermission == true) Intent.FLAG_GRANT_READ_URI_PERMISSION else 0) or
                    (if (grant?.isWritePermission == true) Intent.FLAG_GRANT_WRITE_URI_PERMISSION else 0)
                if (releaseFlags != 0) runCatching { resolver.releasePersistableUriPermission(old, releaseFlags) }
            }
            if (wasEnabled) setEnabled(true)
        } else {
            preferences.edit().putString("name", label).remove("error").apply()
        }
    }

    fun setEnabled(enabled: Boolean) {
        val manager = WorkManager.getInstance(context)
        if (!enabled) {
            preferences.edit().remove("generation").apply()
            manager.cancelUniqueWork(WORK)
            return
        }
        check(tree?.let(::canWrite) == true)
        val id = generation ?: UUID.randomUUID().toString()
        preferences.edit().putString("generation", id).remove("error").apply()
        val request = PeriodicWorkRequestBuilder<DailyBackupWorker>(1, TimeUnit.DAYS)
            .setInputData(androidx.work.workDataOf("generation" to id))
            .build()
        manager.enqueueUniquePeriodicWork(WORK, ExistingPeriodicWorkPolicy.UPDATE, request)
    }

    fun record(id: String, date: String? = null, error: String? = null) {
        if (generation != id) return
        preferences.edit().apply {
            if (date != null) putString("last_date", date)
            putString("error", error)
        }.apply()
    }

    private companion object {
        const val WORK = "macrobandit-daily-backup"
    }
}

class DailyBackupWorker(context: Context, parameters: WorkerParameters) : Worker(context, parameters) {
    override fun doWork(): Result {
        val backup = DailyBackups(applicationContext)
        val id = inputData.getString("generation") ?: return Result.success()
        val folder = backup.tree ?: return Result.success()
        if (backup.generation != id) return Result.success()
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(Date())
        if (!backup.canWrite(folder)) {
            backup.record(id, error = "permission")
            return Result.success()
        }
        if (backup.lastDate == today) return Result.success()
        val resolver = applicationContext.contentResolver
        var output: Uri? = null
        return try {
            val bytes = exportSnapshot() ?: throw IOException("Backup snapshot unavailable")
            if (isStopped || backup.generation != id) return Result.success()
            val parent = DocumentsContract.buildDocumentUriUsingTree(folder, DocumentsContract.getTreeDocumentId(folder))
            val newDocument = DocumentsContract.createDocument(
                resolver, parent, "application/json", "macrobandit-backup-$today.json",
            ) ?: throw IOException("Could not create backup")
            output = newDocument
            val stream = resolver.openOutputStream(newDocument, "w") ?: throw IOException("Could not open backup")
            stream.use { it.write(bytes) }
            if (isStopped || backup.generation != id) {
                DocumentsContract.deleteDocument(resolver, newDocument)
                return Result.success()
            }
            backup.record(id, date = today)
            Result.success()
        } catch (_: SecurityException) {
            output?.let { runCatching { DocumentsContract.deleteDocument(resolver, it) } }
            backup.record(id, error = "permission")
            Result.success()
        } catch (_: Exception) {
            output?.let { runCatching { DocumentsContract.deleteDocument(resolver, it) } }
            backup.record(id, error = "write")
            if (runAttemptCount >= 3) Result.success() else Result.retry()
        }
    }

    private fun exportSnapshot(): ByteArray? {
        val main = Handler(Looper.getMainLooper())
        val done = CountDownLatch(1)
        var engine: FlutterEngine? = null
        var bytes: ByteArray? = null
        main.post {
            try {
                val loader = FlutterInjector.instance().flutterLoader()
                loader.startInitialization(applicationContext)
                loader.ensureInitializationComplete(applicationContext, null)
                val workerEngine = FlutterEngine(applicationContext)
                engine = workerEngine
                MethodChannel(workerEngine.dartExecutor.binaryMessenger, "at.macrobandit.app/backup-worker")
                    .setMethodCallHandler { call, result ->
                        when (call.method) {
                            "ready", "failed" -> {
                                bytes = call.arguments as? ByteArray
                                result.success(null)
                                done.countDown()
                            }
                            else -> result.notImplemented()
                        }
                    }
                workerEngine.dartExecutor.executeDartEntrypoint(
                    DartExecutor.DartEntrypoint(loader.findAppBundlePath(), "dailyBackupEntryPoint")
                )
            } catch (_: Exception) {
                done.countDown()
            }
        }
        return try {
            if (done.await(90, TimeUnit.SECONDS)) bytes else null
        } finally {
            main.post { engine?.destroy() }
        }
    }
}
