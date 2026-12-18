import 'package:flutter/material.dart';
import 'package:intl/intl.dart';

import '../models/task_model.dart';
import '../theme/app_theme.dart';

/// Reusable form for creating a task (when [task] is null) or editing one.
///
/// Pops with the resulting [TaskModel]. For a new task the returned id is 0;
/// the caller is responsible for assigning a real id.
class AddEditTaskScreen extends StatefulWidget {
  final TaskModel? task;
  final List<String> existingCategories;

  const AddEditTaskScreen({
    super.key,
    this.task,
    this.existingCategories = const [],
  });

  bool get isEditing => task != null;

  @override
  State<AddEditTaskScreen> createState() => _AddEditTaskScreenState();
}

class _AddEditTaskScreenState extends State<AddEditTaskScreen> {
  static const List<String> _priorities = ['High', 'Medium', 'Low'];
  static const String _defaultCategory = 'Personal';

  final _formKey = GlobalKey<FormState>();
  late final TextEditingController _titleController;
  late final TextEditingController _descriptionController;
  late final TextEditingController _categoryController;

  late String _priority;
  DateTime? _date;
  TimeOfDay? _time;

  @override
  void initState() {
    super.initState();
    final task = widget.task;
    _titleController = TextEditingController(text: task?.title ?? '');
    _descriptionController =
        TextEditingController(text: task?.description ?? '');
    _categoryController = TextEditingController(text: task?.category ?? '');
    _priority = task?.priority ?? 'Medium';

    final due = task?.dueDate;
    if (due != null) {
      _date = DateTime(due.year, due.month, due.day);
      _time = TimeOfDay.fromDateTime(due);
    }
  }

  @override
  void dispose() {
    _titleController.dispose();
    _descriptionController.dispose();
    _categoryController.dispose();
    super.dispose();
  }

  List<String> get _categoryOptions {
    final seen = <String>{};
    final result = <String>[];
    for (final c in widget.existingCategories) {
      final trimmed = c.trim();
      if (trimmed.isNotEmpty && seen.add(trimmed.toLowerCase())) {
        result.add(trimmed);
      }
    }
    return result;
  }

  Future<void> _pickDate() async {
    final now = DateTime.now();
    final picked = await showDatePicker(
      context: context,
      initialDate: _date ?? DateTime(now.year, now.month, now.day),
      firstDate: DateTime(2000),
      lastDate: DateTime(2100),
    );
    if (picked == null || !mounted) return;
    setState(() {
      _date = picked;
      _time ??= const TimeOfDay(hour: 9, minute: 0);
    });
  }

  Future<void> _pickTime() async {
    final picked = await showTimePicker(
      context: context,
      initialTime: _time ?? const TimeOfDay(hour: 9, minute: 0),
    );
    if (picked == null || !mounted) return;
    setState(() {
      _time = picked;
      if (_date == null) {
        final now = DateTime.now();
        _date = DateTime(now.year, now.month, now.day);
      }
    });
  }

  void _clearDueDate() {
    setState(() {
      _date = null;
      _time = null;
    });
  }

  void _save() {
    if (!_formKey.currentState!.validate()) return;
    FocusScope.of(context).unfocus();

    DateTime? due;
    final date = _date;
    if (date != null) {
      final time = _time ?? const TimeOfDay(hour: 9, minute: 0);
      due = DateTime(date.year, date.month, date.day, time.hour, time.minute);
    }

    final category = _categoryController.text.trim();
    Navigator.of(context).pop(
      TaskModel(
        id: widget.task?.id ?? 0,
        title: _titleController.text.trim(),
        description: _descriptionController.text.trim(),
        priority: _priority,
        category: category.isEmpty ? _defaultCategory : category,
        dueDate: due,
        isCompleted: widget.task?.isCompleted ?? false,
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    final isEditing = widget.isEditing;
    final categories = _categoryOptions;
    final typedCategory = _categoryController.text.trim().toLowerCase();

    return Scaffold(
      backgroundColor: AppTheme.background,
      appBar: AppBar(
        backgroundColor: AppTheme.background,
        surfaceTintColor: Colors.transparent,
        elevation: 0,
        foregroundColor: AppTheme.onSurface,
        title: Text(
          isEditing ? 'Edit Task' : 'New Task',
          style: const TextStyle(fontWeight: FontWeight.bold),
        ),
      ),
      body: SafeArea(
        child: Form(
          key: _formKey,
          child: SingleChildScrollView(
            keyboardDismissBehavior: ScrollViewKeyboardDismissBehavior.onDrag,
            padding: const EdgeInsets.fromLTRB(20, 8, 20, 24),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                TextFormField(
                  key: const Key('title_field'),
                  controller: _titleController,
                  textInputAction: TextInputAction.next,
                  textCapitalization: TextCapitalization.sentences,
                  decoration: _inputDecoration('Title *'),
                  validator: (value) => (value == null || value.trim().isEmpty)
                      ? 'Title is required'
                      : null,
                ),
                const SizedBox(height: 16),
                TextFormField(
                  key: const Key('description_field'),
                  controller: _descriptionController,
                  minLines: 3,
                  maxLines: 6,
                  keyboardType: TextInputType.multiline,
                  textCapitalization: TextCapitalization.sentences,
                  decoration: _inputDecoration('Description (optional)'),
                ),
                const SizedBox(height: 24),
                const _SectionLabel('Priority'),
                const SizedBox(height: 8),
                SizedBox(
                  width: double.infinity,
                  child: SegmentedButton<String>(
                    key: const Key('priority_selector'),
                    showSelectedIcon: false,
                    segments: _priorities
                        .map((p) => ButtonSegment<String>(
                      value: p,
                      label: Text(p),
                    ))
                        .toList(),
                    selected: {_priority},
                    onSelectionChanged: (selection) =>
                        setState(() => _priority = selection.first),
                    style: ButtonStyle(
                      backgroundColor: WidgetStateProperty.resolveWith(
                            (states) => states.contains(WidgetState.selected)
                            ? AppTheme.primaryContainer
                            : AppTheme.surface,
                      ),
                      foregroundColor: WidgetStateProperty.resolveWith(
                            (states) => states.contains(WidgetState.selected)
                            ? AppTheme.onPrimaryContainer
                            : AppTheme.onSurfaceVariant,
                      ),
                    ),
                  ),
                ),
                const SizedBox(height: 24),
                const _SectionLabel('Category'),
                const SizedBox(height: 8),
                TextFormField(
                  key: const Key('category_field'),
                  controller: _categoryController,
                  textInputAction: TextInputAction.done,
                  textCapitalization: TextCapitalization.words,
                  onChanged: (_) => setState(() {}),
                  decoration: _inputDecoration(
                    'Category (default: $_defaultCategory)',
                  ),
                ),
                if (categories.isNotEmpty) ...[
                  const SizedBox(height: 10),
                  Wrap(
                    spacing: 8,
                    runSpacing: 8,
                    children: categories.map((c) {
                      final selected = c.toLowerCase() == typedCategory;
                      return ChoiceChip(
                        label: Text(c),
                        selected: selected,
                        showCheckmark: false,
                        selectedColor: AppTheme.primaryContainer,
                        backgroundColor: AppTheme.surfaceVariant,
                        labelStyle: TextStyle(
                          fontSize: 13,
                          color: selected
                              ? AppTheme.onPrimaryContainer
                              : AppTheme.onSurfaceVariant,
                        ),
                        side: BorderSide.none,
                        onSelected: (_) {
                          setState(() => _categoryController.text = c);
                        },
                      );
                    }).toList(),
                  ),
                ],
                const SizedBox(height: 24),
                const _SectionLabel('Due date & time'),
                const SizedBox(height: 8),
                Row(
                  children: [
                    Expanded(
                      child: _PickerField(
                        key: const Key('date_picker_field'),
                        icon: Icons.calendar_today_outlined,
                        text: _date != null
                            ? DateFormat('EEE, MMM d, y').format(_date!)
                            : 'Set date',
                        isSet: _date != null,
                        onTap: _pickDate,
                      ),
                    ),
                    const SizedBox(width: 12),
                    Expanded(
                      child: _PickerField(
                        key: const Key('time_picker_field'),
                        icon: Icons.schedule,
                        text: _time != null ? _time!.format(context) : 'Set time',
                        isSet: _time != null,
                        onTap: _pickTime,
                      ),
                    ),
                    if (_date != null)
                      IconButton(
                        key: const Key('clear_due_button'),
                        tooltip: 'Clear due date',
                        onPressed: _clearDueDate,
                        icon: const Icon(Icons.close, size: 20),
                        color: AppTheme.onSurfaceVariant,
                      ),
                  ],
                ),
                const SizedBox(height: 32),
                SizedBox(
                  width: double.infinity,
                  child: FilledButton(
                    key: const Key('save_task_button'),
                    onPressed: _save,
                    style: FilledButton.styleFrom(
                      backgroundColor: AppTheme.primary,
                      foregroundColor: Colors.white,
                      padding: const EdgeInsets.symmetric(vertical: 14),
                      shape: RoundedRectangleBorder(
                        borderRadius: BorderRadius.circular(12),
                      ),
                    ),
                    child: Text(
                      isEditing ? 'Save Changes' : 'Add Task',
                      style: const TextStyle(
                        fontSize: 16,
                        fontWeight: FontWeight.w600,
                      ),
                    ),
                  ),
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }

  InputDecoration _inputDecoration(String label) {
    OutlineInputBorder border(Color color, [double width = 1]) =>
        OutlineInputBorder(
          borderRadius: BorderRadius.circular(12),
          borderSide: BorderSide(color: color, width: width),
        );

    return InputDecoration(
      labelText: label,
      alignLabelWithHint: true,
      filled: true,
      fillColor: AppTheme.surface,
      border: border(AppTheme.outlineVariant),
      enabledBorder: border(AppTheme.outlineVariant),
      focusedBorder: border(AppTheme.primary, 2),
      errorBorder: border(AppTheme.error),
      focusedErrorBorder: border(AppTheme.error, 2),
    );
  }
}

class _SectionLabel extends StatelessWidget {
  final String text;

  const _SectionLabel(this.text);

  @override
  Widget build(BuildContext context) {
    return Text(
      text,
      style: const TextStyle(
        fontSize: 14,
        fontWeight: FontWeight.w600,
        color: AppTheme.onSurface,
      ),
    );
  }
}

class _PickerField extends StatelessWidget {
  final IconData icon;
  final String text;
  final bool isSet;
  final VoidCallback onTap;

  const _PickerField({
    super.key,
    required this.icon,
    required this.text,
    required this.isSet,
    required this.onTap,
  });

  @override
  Widget build(BuildContext context) {
    return InkWell(
      borderRadius: BorderRadius.circular(12),
      onTap: onTap,
      child: Container(
        padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 14),
        decoration: BoxDecoration(
          color: AppTheme.surface,
          borderRadius: BorderRadius.circular(12),
          border: Border.all(color: AppTheme.outlineVariant),
        ),
        child: Row(
          children: [
            Icon(
              icon,
              size: 18,
              color: isSet ? AppTheme.primary : AppTheme.onSurfaceVariant,
            ),
            const SizedBox(width: 8),
            Expanded(
              child: Text(
                text,
                maxLines: 1,
                overflow: TextOverflow.ellipsis,
                style: TextStyle(
                  fontSize: 14,
                  color: isSet ? AppTheme.onSurface : AppTheme.onSurfaceVariant,
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }
}
