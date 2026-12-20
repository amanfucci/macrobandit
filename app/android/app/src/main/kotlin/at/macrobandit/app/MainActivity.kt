package at.macrobandit.app

import android.app.Activity
import android.content.Intent
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodChannel

/**
 * Adds "saveFile" (the user picks a location, bytes are written there) and
 * "openFile" (the user picks a file, its bytes are returned) via the Storage
 * Access Framework.
 */
class MainActivity : FlutterActivity() {
    private var pendingResult: MethodChannel.Result? = null
    private var pendingBytes: ByteArray? = null
    private var pendingRequest = 0

    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)
        MethodChannel(flutterEngine.dartExecutor.binaryMessenger, "at.macrobandit.app/files")
            .setMethodCallHandler { call, result ->
                val backups = DailyBackups(applicationContext)
                try {
                    when (call.method) {
                        "backupStatus" -> result.success(backups.status())
                        "setDailyBackup" -> {
                            backups.setEnabled(call.argument<Boolean>("enabled") == true)
                            result.success(backups.status())
                        }
                        "saveFile", "openFile", "chooseBackupFolder" -> {
                            if (pendingResult != null) {
                                return@setMethodCallHandler result.error("busy", null, null)
                            }
                            val (request, intent) = when (call.method) {
                                "saveFile" -> SAVE_REQUEST to Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                                    addCategory(Intent.CATEGORY_OPENABLE)
                                    type = call.argument<String>("mime")
                                    putExtra(Intent.EXTRA_TITLE, call.argument<String>("name"))
                                }
                                "openFile" -> OPEN_REQUEST to Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                                    addCategory(Intent.CATEGORY_OPENABLE)
                                    type = "*/*"
                                }
                                else -> FOLDER_REQUEST to Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).apply {
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or
                                        Intent.FLAG_GRANT_WRITE_URI_PERMISSION or
                                        Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION or
                                        Intent.FLAG_GRANT_PREFIX_URI_PERMISSION)
                                }
                            }
                            pendingResult = result
                            pendingBytes = call.argument<ByteArray>("bytes")
                            pendingRequest = request
                            startActivityForResult(intent, request)
                        }
                        else -> result.notImplemented()
                    }
                } catch (_: Exception) {
                    if (pendingResult == result) {
                        pendingResult = null
                        pendingBytes = null
                        pendingRequest = 0
                    }
                    result.error("file_operation", null, null)
                }
            }
    }

    @Deprecated("startActivityForResult keeps the activity free of extra dependencies")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != pendingRequest) return
        val result = pendingResult ?: return
        val bytes = pendingBytes
        pendingResult = null
        pendingBytes = null
        pendingRequest = 0
        val uri = data?.data
        if (requestCode == FOLDER_REQUEST) {
            if (resultCode != Activity.RESULT_OK || uri == null) return result.success(null)
            return try {
                val backups = DailyBackups(applicationContext)
                backups.setFolder(uri, data.flags)
                result.success(backups.status())
            } catch (_: Exception) {
                result.error("folder_permission", null, null)
            }
        }
        if (requestCode == OPEN_REQUEST) {
            if (resultCode != Activity.RESULT_OK || uri == null) return result.success(null)
            return try {
                result.success(contentResolver.openInputStream(uri)?.use { it.readBytes() })
            } catch (e: Exception) {
                result.error("read", e.message, null)
            }
        }
        if (resultCode != Activity.RESULT_OK || uri == null || bytes == null) return result.success(false)
        try {
            contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
            result.success(true)
        } catch (e: Exception) {
            result.error("write", e.message, null)
        }
    }

    companion object {
        private const val SAVE_REQUEST = 4711
        private const val OPEN_REQUEST = 4712
        private const val FOLDER_REQUEST = 4713
    }
}
