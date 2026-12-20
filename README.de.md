<p align="right"><a href="README.md">English</a> · <b>Deutsch</b></p>

<p align="center"><img src="logo.png" width="96" alt="MacroBandit"></p>

<h1 align="center">MacroBandit</h1>

<p align="center">
  Kostenloser, werbefreier Makro- &amp; Kalorien-Tracker für Android.<br>
  Funktioniert offline, ohne Konto, alle Daten bleiben auf deinem Handy.
</p>

<p align="center">
  <img src="app/fastlane/metadata/android/de-DE/images/phoneScreenshots/1.png" width="200" alt="Heute">
  <img src="app/fastlane/metadata/android/de-DE/images/phoneScreenshots/4.png" width="200" alt="Suche">
  <img src="app/fastlane/metadata/android/de-DE/images/phoneScreenshots/3.png" width="200" alt="Monat">
  <img src="app/fastlane/metadata/android/de-DE/images/phoneScreenshots/6.png" width="200" alt="Gewicht">
</p>

---

## Funktionen

- **Kein Konto, kein Server** – alles wird auf dem Gerät gespeichert (SQLite)
- **Schnelleingabe** wie `200g Milch 3,5` – Menge wird erkannt, Kalorien und Makros sofort berechnet
- **7 140 Grundlebensmittel offline** aus dem Bundeslebensmittelschlüssel BLS 4.0 (Max Rubner-Institut)
- **Barcode-Scanner** (zxing, ohne Google-Dienste) und Online-Suche – Produktdaten von Open Food Facts; der einzige Netzzugriff, nur auf Anfrage
- **Eigene Lebensmittel & Vorlagen** – Favoriten und ganze Mahlzeiten speichern, mit einem Tipp eintragen
- **Wochen- & Monatsstatistik** – Summen, Durchschnitte, erreichte Ziele
- **Gewichts-Tracker** mit Verlauf und 7-Tage-Trend
- **TDEE-Rechner** (Mifflin-St-Jeor) – Ergebnis als Kalorienziel übernehmen
- **Sicherung & Wiederherstellung** als JSON-Datei, CSV-Export
- Deutsch & Englisch, helles & dunkles Design

## Ziele und Sicherungen

In den Zielen lassen sich Kalorien und Makroanteile aus Gramm berechnen und Gramm aus Kalorien und Makroanteilen. Kohlenhydrate werden ohne Ballaststoffe gezählt. Tages- und Monatsübersichten zeigen den Anteil an den erfassten Kalorien neben den Grammangaben.

Unter **Profil → Automatische tägliche Sicherung** kannst du einen Ordner wählen und tägliche JSON-Sicherungen aktivieren. Android kann die Ausführung im Hintergrund verzögern.

[Funktionsbeschreibung](docs/feature-issues.md) · [KI-Nutzung und Originalanfragen](docs/AI_USAGE.md) · [Debug-APK-Veröffentlichungen des Forks](https://github.com/amanfucci/macrobandit/releases)

## Tagebuch und Gewichtsverlauf

Du kannst mehrere Messungen pro Tag mit Uhrzeit speichern. Der Verlauf zeigt die einzelnen Werte und den Tagesdurchschnitt. Das Diagramm und der Trend verwenden Tagesdurchschnitte.

Beim Eintragen oder Bearbeiten von Mahlzeiten kannst du die Uhrzeit wählen. Bei neu eingetragenen Vorlagen lassen sich die Mengen aller Zutaten einzeln bearbeiten. Ältere Einträge behalten ihre bisherige Gesamtmenge als bearbeitbaren Wert. Kohlenhydrate und Ballaststoffe werden getrennt berechnet.

JSON-Sicherungen enthalten die Uhrzeiten und erfassten Zutaten. Ältere Sicherungen lassen sich weiterhin importieren. CSV-Exporte enthalten die erfassten Uhrzeiten.

## Download

Signierte APKs gibt es auf der [Release-Seite](https://github.com/CrashBandit82/macrobandit/releases)
(`arm64-v8a` passt für fast alle aktuellen Handys). Eine F-Droid-Veröffentlichung ist in Arbeit.

## Bauen

Die App liegt in [`app/`](app/) – siehe [app/README.md](app/README.md).

## Datenquellen

- Max Rubner-Institut (2025): Bundeslebensmittelschlüssel (BLS), Version 4.0 – Deutsche Nährstoffdatenbank. Karlsruhe. DOI: [10.25826/Data20251217-134202-0](https://doi.org/10.25826/Data20251217-134202-0) – frei nutzbar, auch für App-Entwicklung.
- [Open Food Facts](https://de.openfoodfacts.org) – Open Database License (ODbL).

## Lizenz

[GNU AGPL-3.0](LICENSE) – © CrashBandit82

Alessandro Manfucci ist Mitautor der Änderungen im Fork an Makrozielen, Tagebuch, Gewichtserfassung und Datensicherung. [@amanfucci](https://github.com/amanfucci)
