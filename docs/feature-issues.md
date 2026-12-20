# Feature specifications

## Kcal ↔ Macros in Goal

Extend the Goals sheet with two conversion modes. Keep the existing manual editor available for goals whose calorie and macro targets were set independently.

- Accept protein, available carbs, fat and fibre in grams. Show estimated kcal and each macro's calorie share.
- Accept kcal and percentages for the same four macros. Derive and preview the grams before saving.
- Use 4 kcal/g for protein and available carbs, 9 kcal/g for fat and 2 kcal/g for fibre. Treat carbs as excluding fibre in line with [EU nutrition labelling, Annex XIV](https://eur-lex.europa.eu/eli/reg/2011/1169/oj/eng). All four shares participate in the 100% split.
- Accept decimal input with a comma or period, and allow zero in individual macro fields. Reject negatives, non-finite values, out-of-range values and percentage splits that do not total 100%. A saved calorie goal must round to at least 1 kcal. Preserve existing settings until Save and retain whole-unit storage and backup compatibility.

## Show percentage of kcal

- Show the calorie share of protein, available carbs, fat and fibre alongside grams on the daily overview and the monthly macro tiles. Retain the daily grams-to-goal bars.
- Divide estimated macro energy by logged calories. For the month use aggregate calories and macro quantities across tracked days, so higher-calorie days contribute proportionally. Retain average daily grams in the tiles.
- Display a dash for the share when logged calories are zero. Do not normalize the shares or cap them at 100%, because label calories and macro-derived energy can differ. Keep English and German labels.

## Automatic Daily Backup

- Add folder selection and an opt-in switch under Profile. Use Android's folder picker and retain access to the selected folder across restarts. Store the folder grant and scheduling state on the device.
- Use Android's background scheduler and the existing restorable JSON export. Skip automatic backups when a successful run has already been recorded on the same local date for the selected folder. Never replace existing manual backups. Report the last successful date and advise re-selecting a folder if access is lost.
- Cancel scheduling when disabled. Saved files remain in the selected folder when disabled or when switching folders. Clean up incomplete files after a failed write where the provider allows it. Android may defer background work. Choosing a synced folder can copy data through that folder's provider.
