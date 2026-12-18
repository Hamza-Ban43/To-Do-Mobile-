import 'package:flutter_test/flutter_test.dart';
import 'package:shared_preferences/shared_preferences.dart';
import 'package:taskflow_flutter/models/task_model.dart';
import 'package:taskflow_flutter/services/task_storage.dart';

void main() {
  setUp(() {
    SharedPreferences.setMockInitialValues({});
  });

  test('load returns null when nothing has been saved', () async {
    expect(await TaskStorage.load(), isNull);
  });

  test('save then load round-trips every task property', () async {
    final due = DateTime(2027, 1, 5, 14, 30);
    await TaskStorage.save([
      TaskModel(
        id: 7,
        title: 'Write report',
        description: 'Two pages',
        priority: 'High',
        category: 'University',
        dueDate: due,
        isCompleted: true,
      ),
      TaskModel(id: 8, title: 'No due date'),
    ]);

    final loaded = await TaskStorage.load();
    expect(loaded, isNotNull);
    expect(loaded!.length, 2);
    expect(loaded[0].id, 7);
    expect(loaded[0].title, 'Write report');
    expect(loaded[0].description, 'Two pages');
    expect(loaded[0].priority, 'High');
    expect(loaded[0].category, 'University');
    expect(loaded[0].dueDate, due);
    expect(loaded[0].isCompleted, isTrue);
    expect(loaded[1].dueDate, isNull);
  });

  test('an empty saved list loads as empty, not null', () async {
    await TaskStorage.save([]);
    expect(await TaskStorage.load(), isEmpty);
  });

  test('corrupt stored data loads as null instead of throwing', () async {
    SharedPreferences.setMockInitialValues({'taskflow_tasks_v1': 'not json'});
    expect(await TaskStorage.load(), isNull);
  });
}
