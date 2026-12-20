import 'package:flutter_test/flutter_test.dart';
import 'package:macrobandit/core/macro_energy.dart';

void main() {
  test('fibre contributes separately from available carbohydrate', () {
    final grams = [100.0, 100.0, 20.0, 10.0];
    final kcal = macroKcal(grams);
    final percentages = macroPercentages(grams);
    expect(kcal, 1000);
    expect(percentages, [40, 40, 18, 2]);
    expect(gramsForMacroPercentages(kcal, percentages), grams);
  });

  test('seeded percentages add up after rounding', () {
    final percentages = macroPercentages([9, 7, 5, 0]);
    expect(validMacroPercentages(percentages), isTrue);
    expect(percentages.last, 0);
    expect(validMacroPercentages([30, 30, 30, 0]), isFalse);
    expect(validMacroPercentages([double.nan, 40, 30, 30]), isFalse);
    expect(validMacroPercentages([-1, 41, 30, 30]), isFalse);
  });

  test('shares handle zero logged kcal without inventing a percentage', () {
    expect(Macro.fiber.share(20, 0), isNull);
    expect(Macro.fiber.share(0, 100), 0);
    expect(Macro.fiber.share(10, 100), 0.2);
    expect(Macro.fiber.share(10, 10), 2);
  });
}
