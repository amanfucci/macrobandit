<p align="right"><b>English</b> · <a href="README.de.md">Deutsch</a></p>

<p align="center"><img src="logo.png" width="96" alt="MacroBandit"></p>

<h1 align="center">MacroBandit</h1>

<p align="center">
  Free, ad-free macro &amp; calorie tracker for Android.<br>
  Works offline, no account, all data stays on your phone.
</p>

<p align="center">
  <img src="app/fastlane/metadata/android/de-DE/images/phoneScreenshots/1.png" width="200" alt="Today">
  <img src="app/fastlane/metadata/android/de-DE/images/phoneScreenshots/4.png" width="200" alt="Search">
  <img src="app/fastlane/metadata/android/de-DE/images/phoneScreenshots/3.png" width="200" alt="Month">
  <img src="app/fastlane/metadata/android/de-DE/images/phoneScreenshots/6.png" width="200" alt="Weight">
</p>

---

## Features

- **No account, no server** – everything is stored on the device (SQLite)
- **Quick entry** like `200g milk 3.5` – amount detected, calories and macros calculated instantly
- **7,140 basic foods offline** from the German food database BLS 4.0 (Max Rubner-Institut)
- **Barcode scanner** (zxing, no Google services) and online search – product data from Open Food Facts; the only network access, on request only
- **Own foods & meal templates** – save favourites and whole meals, apply them with one tap
- **Two-way macro goals** – calculate calories and percentages from grams, or grams from calories and percentages
- **Daily & monthly macro calorie shares** – see protein, available carbs, fat and fibre alongside grams
- **Weekly & monthly statistics** – totals, averages, goal achievement
- **Weight tracker** with timed weigh-ins, daily averages and a 7-day trend
- **Timed diary** with editable meal times, portions and individual template ingredients
- **TDEE calculator** (Mifflin-St Jeor) – take the result as your calorie goal
- **Backup & restore** as a JSON file, CSV export, and optional daily backups to a chosen folder
- German & English, light & dark theme

## Goals and backups

The Goals editor uses 4 kcal/g for protein and available carbs, 9 for fat and 2 for fibre. Available carbs exclude fibre. Diary percentages use logged kcal, and may differ from 100% in total because food labels and calculated macro energy can differ.

In **Profile → Automatic daily backup**, pick a folder and turn on daily backups. Android schedules them in the background when possible. The files use the same JSON format as manual backups. Choose a folder you trust for your diary data.

See [feature specifications](docs/feature-issues.md) and [AI usage and original human prompts](docs/AI_USAGE.md).

## Diary and weight history

Log more than one weigh-in per day. The history shows each reading and its local time. The chart and trend use daily averages. Existing readings with no recorded time stay date-only.

Use the time picker when adding food or applying a template, or tap Edit in the diary to change a meal's time and grams. Each newly logged template meal keeps its own ingredient amounts and nutrition. When you change one ingredient, the app recalculates calories, protein, available carbs, fat and fibre from that saved ingredient data. Older template meals retain total-grams editing.

JSON backups preserve times and logged ingredients, and the app still imports earlier backups. CSV exports include recorded times.

## Download

The fork publishes debug-signed APKs on its [GitHub Releases page](https://github.com/amanfucci/macrobandit/releases). A different signing key requires a clean installation, so export a backup before uninstalling.

Upstream signed APKs are on the [upstream releases page](https://github.com/CrashBandit82/macrobandit/releases)
(`arm64-v8a` fits almost every current phone). An F-Droid release is in progress.

## Build

The app lives in [`app/`](app/) – see [app/README.md](app/README.md).

## Data sources

- Max Rubner-Institut (2025): Bundeslebensmittelschlüssel (BLS), Version 4.0 – Deutsche Nährstoffdatenbank. Karlsruhe. DOI: [10.25826/Data20251217-134202-0](https://doi.org/10.25826/Data20251217-134202-0) – free to use, also for app development.
- [Open Food Facts](https://world.openfoodfacts.org) – Open Database License (ODbL).

## License

[GNU AGPL-3.0](LICENSE) – © CrashBandit82

Alessandro Manfucci co-authored the fork’s macro goals, diary, weigh-in, and backup changes. [@amanfucci](https://github.com/amanfucci)
