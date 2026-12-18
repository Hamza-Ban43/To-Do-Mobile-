import 'dart:convert';

import 'package:shared_preferences/shared_preferences.dart';

import '../models/task_model.dart';

/// Persists the task list locally as a JSON string in shared_preferences.
class TaskStorage {
  static const String _key = 'taskflow_tasks_v1';

  /// Returns the saved tasks, or `null` when nothing has been saved yet
  /// (or the stored data is unreadable). An empty list means the user
  /// deliberately has no tasks.
  static Future<List<TaskModel>?> load() async {
    try {
      final prefs = await SharedPreferences.getInstance();
      final raw = prefs.getString(_key);
      if (raw == null) return null;

      final decoded = jsonDecode(raw);
      if (decoded is! List) return null;

      final tasks = <TaskModel>[];
      for (final item in decoded) {
        try {
          tasks.add(TaskModel.fromJson(Map<String, dynamic>.from(item as Map)));
        } catch (_) {
          // Skip a single malformed entry instead of losing every task.
        }
      }
      return tasks;
    } catch (_) {
      return null;
    }
  }

  static Future<void> save(List<TaskModel> tasks) async {
    try {
      final prefs = await SharedPreferences.getInstance();
      await prefs.setString(
        _key,
        jsonEncode(tasks.map((t) => t.toJson()).toList()),
      );
    } catch (_) {
      // Persistence is best-effort; the in-memory list stays authoritative.
    }
  }
}
