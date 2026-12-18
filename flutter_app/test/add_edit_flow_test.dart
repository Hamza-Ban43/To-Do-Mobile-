import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:shared_preferences/shared_preferences.dart';
import 'package:taskflow_flutter/screens/home_screen.dart';
import 'package:taskflow_flutter/services/task_storage.dart';
import 'package:taskflow_flutter/theme/app_theme.dart';

Future<void> _pumpHome(WidgetTester tester) async {
  tester.view.physicalSize = const Size(1080, 2400);
  tester.view.devicePixelRatio = 3;
  addTearDown(tester.view.reset);

  await tester.pumpWidget(
    MaterialApp(theme: AppTheme.lightTheme, home: const HomeScreen()),
  );
  await tester.pumpAndSettle();
}

void main() {
  setUp(() {
    SharedPreferences.setMockInitialValues({});
  });

  testWidgets('shows validation error and does not save without a title',
          (tester) async {
        await _pumpHome(tester);

        await tester.tap(find.text('Add Task'));
        await tester.pumpAndSettle();

        expect(find.byKey(const Key('save_task_button')), findsOneWidget);
        await tester.tap(find.byKey(const Key('save_task_button')));
        await tester.pumpAndSettle();

        expect(find.text('Title is required'), findsOneWidget);
        // Still on the form, nothing was added.
        expect(find.byKey(const Key('title_field')), findsOneWidget);
      });

  testWidgets('adds a new task, shows it on Home and persists it',
          (tester) async {
        await _pumpHome(tester);
        expect(find.text('3 tasks'), findsOneWidget);

        await tester.tap(find.text('Add Task'));
        await tester.pumpAndSettle();

        await tester.enterText(find.byKey(const Key('title_field')), 'Brand new task');
        await tester.enterText(find.byKey(const Key('category_field')), 'Errands');
        await tester.tap(find.text('High'));
        await tester.pumpAndSettle();
        await tester.tap(find.byKey(const Key('save_task_button')));
        await tester.pumpAndSettle();

        expect(find.text('Brand new task'), findsOneWidget);
        expect(find.text('4 tasks'), findsOneWidget);

        final saved = await TaskStorage.load();
        expect(saved, isNotNull);
        expect(saved!.length, 4);
        final added = saved.firstWhere((t) => t.title == 'Brand new task');
        expect(added.category, 'Errands');
        expect(added.priority, 'High');
      });

  testWidgets('tapping a card opens prefilled edit mode and updates in place',
          (tester) async {
        await _pumpHome(tester);

        await tester.tap(find.text('Finish UI design project'));
        await tester.pumpAndSettle();

        expect(find.text('Save Changes'), findsOneWidget);
        final titleField =
        tester.widget<TextFormField>(find.byKey(const Key('title_field')));
        expect(titleField.controller!.text, 'Finish UI design project');

        await tester.enterText(
            find.byKey(const Key('title_field')), 'Finish UI design - final');
        await tester.tap(find.byKey(const Key('save_task_button')));
        await tester.pumpAndSettle();

        expect(find.text('Finish UI design - final'), findsOneWidget);
        expect(find.text('Finish UI design project'), findsNothing);
        // Edited, not duplicated.
        expect(find.text('3 tasks'), findsOneWidget);
      });

  testWidgets('due date can be cleared while editing', (tester) async {
    await _pumpHome(tester);

    await tester.tap(find.text('Finish UI design project'));
    await tester.pumpAndSettle();

    await tester.tap(find.byKey(const Key('clear_due_button')));
    await tester.pumpAndSettle();
    await tester.tap(find.byKey(const Key('save_task_button')));
    await tester.pumpAndSettle();

    final saved = await TaskStorage.load();
    final edited = saved!.firstWhere((t) => t.id == 1);
    expect(edited.dueDate, isNull);
    expect(saved.length, 3);
  });

  testWidgets('deleting a task persists the deletion', (tester) async {
    await _pumpHome(tester);

    await tester.tap(find.byIcon(Icons.delete_outline).first);
    await tester.pumpAndSettle();
    await tester.tap(find.text('Delete'));
    await tester.pumpAndSettle();

    expect(find.text('2 tasks'), findsOneWidget);
    final saved = await TaskStorage.load();
    expect(saved!.length, 2);
  });
}
