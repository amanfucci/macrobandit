/// EU nutrition-label factors. Carbohydrate excludes fibre.
enum Macro {
  protein(4),
  carbs(4),
  fat(9),
  fiber(2);

  const Macro(this.kcalPerGram);

  final int kcalPerGram;

  double energy(double grams) => grams * kcalPerGram;

  /// Fraction of recorded calories. It can exceed 1 when source data disagree.
  double? share(double grams, double loggedKcal) =>
      loggedKcal.isFinite && loggedKcal > 0 && grams.isFinite && grams >= 0 ? energy(grams) / loggedKcal : null;
}

double macroKcal(List<double> grams) =>
    Macro.values.fold(0, (total, macro) => total + macro.energy(grams[macro.index]));

bool validMacroPercentages(List<double> percentages) =>
    percentages.every((p) => p.isFinite && p >= 0 && p <= 100) &&
    (percentages.reduce((a, b) => a + b) - 100).abs() < 0.000001;

List<double> gramsForMacroPercentages(double kcal, List<double> percentages) => [
  for (final m in Macro.values) kcal * (percentages[m.index] / 100) / m.kcalPerGram,
];

/// Seed editable, two-decimal percentages while preserving a sum of 100.
List<double> macroPercentages(List<double> grams) {
  final kcal = macroKcal(grams);
  if (kcal == 0) return [25, 50, 20, 5];
  final units = [for (final m in Macro.values) (m.energy(grams[m.index]) / kcal * 10000).round()];
  var largest = 0;
  for (var i = 1; i < units.length; i++) {
    if (units[i] > units[largest]) largest = i;
  }
  units[largest] += 10000 - units.reduce((a, b) => a + b);
  return [for (final n in units) n / 100];
}
