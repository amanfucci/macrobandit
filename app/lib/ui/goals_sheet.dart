import 'package:flutter/material.dart';

import '../core/macro_energy.dart';
import '../data/models.dart';
import 'theme.dart';
import 'widgets.dart';

/// Edit daily goals (kcal + macros in g). Pops true when saved.
class GoalsSheet extends StatefulWidget {
  const GoalsSheet({super.key});

  @override
  State<GoalsSheet> createState() => _GoalsSheetState();
}

enum _GoalInput { manual, grams, percentages }

class _GoalsSheetState extends State<GoalsSheet> {
  final _form = GlobalKey<FormState>();
  late final Goals _g = context.session.user.goals;
  late final _ctrls = [
    _g.kcal,
    _g.protein,
    _g.carbs,
    _g.fat,
    _g.fiber,
  ].map((v) => TextEditingController(text: '$v')).toList();
  late final _percentCtrls = [
    for (final value in macroPercentages([
      _g.protein.toDouble(),
      _g.carbs.toDouble(),
      _g.fat.toDouble(),
      _g.fiber.toDouble(),
    ]))
      TextEditingController(text: value.toString()),
  ];
  var _mode = _GoalInput.manual;
  var _busy = false;
  String? _conversionError;

  @override
  void dispose() {
    for (final c in [..._ctrls, ..._percentCtrls]) {
      c.dispose();
    }
    super.dispose();
  }

  /// Goals are stored as whole numbers: "0,4" would become 0.
  String? _wholeNumber(String? v) {
    final error = positiveNumber(context)(v);
    if (error != null) return error;
    final number = parseNum(v!)!;
    return !number.isFinite || number > 16000000 || number.round() < 1 ? context.t.invalidWholeNumber : null;
  }

  String? _number(String? input, double maximum) {
    final value = parseNum(input ?? '');
    return value == null || !value.isFinite || value < 0 || value > maximum ? context.t.invalidMacroInput : null;
  }

  List<double>? _values(Iterable<TextEditingController> fields, double maximum) {
    if (fields.any((c) => _number(c.text, maximum) != null)) return null;
    return [for (final c in fields) parseNum(c.text)!];
  }

  (double, List<double>)? get _conversion {
    if (_mode == _GoalInput.percentages) {
      final percentages = _values(_percentCtrls, 100);
      final kcal = parseNum(_ctrls.first.text);
      if (percentages == null ||
          !validMacroPercentages(percentages) ||
          kcal == null ||
          _wholeNumber(_ctrls.first.text) != null) {
        return null;
      }
      return (kcal, gramsForMacroPercentages(kcal, percentages));
    }
    final grams = _values(_ctrls.skip(1), 1000000);
    if (grams == null) return null;
    final kcal = _mode == _GoalInput.grams ? macroKcal(grams) : parseNum(_ctrls.first.text);
    return kcal == null || !kcal.isFinite ? null : (kcal, grams);
  }

  void _switchMode(_GoalInput next) {
    final converted = _conversion;
    if (converted != null) {
      final (kcal, grams) = converted;
      if (_mode == _GoalInput.grams) _ctrls.first.text = kcal.round().toString();
      if (_mode == _GoalInput.percentages) {
        for (final (i, grams) in grams.indexed) {
          _ctrls[i + 1].text = grams.toStringAsFixed(4);
        }
      }
      if (next == _GoalInput.percentages) {
        for (final (i, share) in macroPercentages(grams).indexed) {
          _percentCtrls[i].text = share.toString();
        }
      }
    }
    setState(() {
      _mode = next;
      _conversionError = null;
    });
  }

  void _changed(String _) => setState(() => _conversionError = null);

  Future<void> _save() async {
    if (!_form.currentState!.validate()) return;
    final converted = _conversion;
    if (converted == null || converted.$1.round() == 0) {
      setState(
        () => _conversionError = _mode == _GoalInput.percentages
            ? context.t.macroPercentTotal
            : context.t.invalidWholeNumber,
      );
      return;
    }
    final (kcal, grams) = converted;
    setState(() => _busy = true);
    try {
      final session = context.session;
      final user = await session.api.updateGoals(
        Goals(
          kcal: kcal.round(),
          protein: grams[0].round(),
          carbs: grams[1].round(),
          fat: grams[2].round(),
          fiber: grams[3].round(),
        ),
      );
      session.updateUser(user);
      if (mounted) Navigator.pop(context, true);
    } on Object catch (e) {
      if (mounted) {
        showError(context, e);
        setState(() => _busy = false);
      }
    }
  }

  @override
  Widget build(BuildContext context) {
    final t = context.t;
    final macros = [
      (t.macroProtein, context.c.protein),
      (t.macroCarbs, context.c.carbs),
      (t.macroFat, context.c.fat),
      (t.macroFiber, context.c.fiber),
    ];
    final converted = _mode == _GoalInput.manual ? null : _conversion;
    return SingleChildScrollView(
      padding: const EdgeInsets.fromLTRB(20, 0, 20, 24),
      child: Form(
        key: _form,
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            Text(t.goalsTitle, style: context.tt.titleLarge),
            const SizedBox(height: 16),
            DropdownButtonFormField<_GoalInput>(
              initialValue: _mode,
              decoration: InputDecoration(labelText: t.goalInputMode),
              isExpanded: true,
              items: [
                DropdownMenuItem(value: _GoalInput.manual, child: Text(t.goalManual)),
                DropdownMenuItem(value: _GoalInput.grams, child: Text(t.goalFromGrams)),
                DropdownMenuItem(value: _GoalInput.percentages, child: Text(t.goalFromPercent)),
              ],
              onChanged: _busy ? null : (mode) => _switchMode(mode!),
            ),
            const SizedBox(height: 12),
            if (_mode != _GoalInput.grams) ...[
              TextFormField(
                key: const ValueKey('goal-kcal'),
                controller: _ctrls[0],
                decoration: InputDecoration(labelText: t.calorieGoalLabel),
                keyboardType: const TextInputType.numberWithOptions(decimal: true),
                validator: _wholeNumber,
                onChanged: _changed,
              ),
              const SizedBox(height: 12),
            ],
            for (final (i, (label, color)) in macros.indexed)
              Padding(
                padding: const EdgeInsets.only(bottom: 10),
                child: TextFormField(
                  key: ValueKey((_mode, i)),
                  controller: _mode == _GoalInput.percentages ? _percentCtrls[i] : _ctrls[i + 1],
                  decoration: InputDecoration(
                    labelText: _mode == _GoalInput.percentages ? '$label (%)' : t.gramsLabel(label),
                    prefixIcon: Icon(Icons.circle, size: 10, color: color),
                    prefixIconConstraints: const BoxConstraints(minWidth: 30),
                  ),
                  keyboardType: const TextInputType.numberWithOptions(decimal: true),
                  validator: (value) => _number(value, _mode == _GoalInput.percentages ? 100 : 1000000),
                  onChanged: _changed,
                ),
              ),
            if (_mode != _GoalInput.manual) ...[
              if (converted != null)
                Text(
                  [
                    if (_mode == _GoalInput.grams) '${fmtNum(context, converted.$1, 0)} kcal',
                    for (final m in Macro.values)
                      '${macros[m.index].$1} ${_mode == _GoalInput.grams ? fmtEnergyShare(context, m.share(converted.$2[m.index], converted.$1)) : '${fmtNum(context, converted.$2[m.index], 0)} g'}',
                  ].join(' · '),
                  style: context.tt.bodyMedium,
                ),
              Text(t.goalEnergyExplanation, style: context.tt.bodySmall),
            ],
            if (_conversionError != null) Text(_conversionError!, style: TextStyle(color: context.c.error)),
            const SizedBox(height: 10),
            Row(
              children: [
                Expanded(
                  child: OutlinedButton(onPressed: () => Navigator.pop(context), child: Text(t.cancel)),
                ),
                const SizedBox(width: 10),
                Expanded(
                  child: GradientButton(label: t.save, busy: _busy, onPressed: _save),
                ),
              ],
            ),
          ],
        ),
      ),
    );
  }
}
