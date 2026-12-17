import 'package:flutter/material.dart';

import '../models/task_model.dart';
import '../theme/app_theme.dart';
import '../widgets/dashboard_card.dart';
import '../widgets/empty_state.dart';
import '../widgets/task_card.dart';

class HomeScreen extends StatefulWidget {
  final VoidCallback? onAddClick;

  const HomeScreen({super.key, this.onAddClick});

  @override
  State<HomeScreen> createState() => _HomeScreenState();
}

class _HomeScreenState extends State<HomeScreen> {
  final List<TaskModel> _tasks = [
    TaskModel(
      id: 1,
      title: 'Finish UI design project',
      description: 'Finalize screens and prepare presentation.',
      priority: 'High',
      category: 'University',
      dueDate: DateTime.now().add(const Duration(hours: 4)),
      isCompleted: false,
    ),
    TaskModel(
      id: 2,
      title: 'Study Android & Flutter basics',
      description: 'Review widgets, state and Room DB.',
      priority: 'Medium',
      category: 'Learning',
      dueDate: DateTime.now().add(const Duration(days: 1)),
      isCompleted: false,
    ),
    TaskModel(
      id: 3,
      title: 'Go for a morning walk',
      priority: 'Low',
      category: 'Wellness',
      isCompleted: true,
    ),
  ];

  String _selectedFilter = 'All';
  String _selectedSort = 'Default';

  List<TaskModel> get _filteredTasks {
    List<TaskModel> result;
    if (_selectedFilter == 'Pending') {
      result = _tasks.where((t) => !t.isCompleted).toList();
    } else if (_selectedFilter == 'Completed') {
      result = _tasks.where((t) => t.isCompleted).toList();
    } else {
      result = List.from(_tasks);
    }

    if (_selectedSort == 'Date') {
      result.sort((a, b) {
        if (a.dueDate == null) return 1;
        if (b.dueDate == null) return -1;
        return a.dueDate!.compareTo(b.dueDate!);
      });
    } else if (_selectedSort == 'Priority') {
      const order = {'High': 1, 'Medium': 2, 'Low': 3};
      result.sort((a, b) =>
          (order[a.priority] ?? 4).compareTo(order[b.priority] ?? 4));
    } else {
      result.sort((a, b) => b.id.compareTo(a.id));
    }

    return result;
  }

  void _onToggleCompletion(TaskModel task, bool isCompleted) {
    setState(() {
      final index = _tasks.indexWhere((t) => t.id == task.id);
      if (index >= 0) {
        _tasks[index] = task.copyWith(isCompleted: isCompleted);
      }
    });
  }

  void _onDeleteTask(TaskModel task) {
    showDialog(
      context: context,
      builder: (ctx) => AlertDialog(
        shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(28)),
        backgroundColor: AppTheme.surface,
        icon: Container(
          width: 48,
          height: 48,
          decoration: const BoxDecoration(
            color: AppTheme.errorContainer,
            shape: BoxShape.circle,
          ),
          child: const Icon(
            Icons.delete_outline,
            size: 24,
            color: AppTheme.error,
          ),
        ),
        title: const Text(
          'Delete task?',
          style: TextStyle(
            fontSize: 24,
            fontWeight: FontWeight.w500,
            color: AppTheme.onSurface,
          ),
        ),
        content: Text(
          'Are you sure you want to delete "${task.title}"? This can\'t be undone.',
          style: const TextStyle(
            fontSize: 14,
            color: AppTheme.onSurfaceVariant,
          ),
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.of(ctx).pop(),
            child: const Text('Cancel', style: TextStyle(color: AppTheme.primary)),
          ),
          ElevatedButton(
            onPressed: () {
              setState(() {
                _tasks.removeWhere((t) => t.id == task.id);
              });
              Navigator.of(ctx).pop();
            },
            style: ElevatedButton.styleFrom(
              backgroundColor: AppTheme.error,
              foregroundColor: Colors.white,
              shape: RoundedRectangleBorder(
                borderRadius: BorderRadius.circular(12),
              ),
            ),
            child: const Text('Delete'),
          ),
        ],
      ),
    );
  }

  void _onShareTask(TaskModel task) {
    showDialog(
      context: context,
      builder: (ctx) => AlertDialog(
        title: Text('Share "${task.title}"'),
        content: Text(
          'Task details:\n'
          'Title: ${task.title}\n'
          '${task.description.isNotEmpty ? "Description: ${task.description}\n" : ""}'
          'Priority: ${task.priority}\n'
          'Category: ${task.category}\n'
          'Status: ${task.isCompleted ? "Completed" : "Pending"}',
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.of(ctx).pop(),
            child: const Text('OK'),
          ),
        ],
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    final tasksToDisplay = _filteredTasks;

    return Scaffold(
      backgroundColor: AppTheme.background,
      body: SafeArea(
        child: Padding(
          padding: const EdgeInsets.symmetric(horizontal: 20, vertical: 16),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              // App Bar: Title + Add Task Button
              Row(
                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                children: [
                  const Text(
                    'TaskFlow',
                    style: TextStyle(
                      fontSize: 28,
                      fontWeight: FontWeight.bold,
                      color: AppTheme.onSurface,
                    ),
                  ),
                  ElevatedButton.icon(
                    onPressed: widget.onAddClick,
                    icon: const Icon(Icons.add, size: 18),
                    label: const Text('Add Task'),
                    style: ElevatedButton.styleFrom(
                      backgroundColor: AppTheme.primary,
                      foregroundColor: Colors.white,
                      shape: RoundedRectangleBorder(
                        borderRadius: BorderRadius.circular(12),
                      ),
                      padding: const EdgeInsets.symmetric(
                        horizontal: 16,
                        vertical: 10,
                      ),
                    ),
                  ),
                ],
              ),
              const Text(
                'Less on your mind. More in your day.',
                style: TextStyle(
                  fontSize: 14,
                  color: AppTheme.onSurfaceVariant,
                ),
              ),
              const SizedBox(height: 16),

              // Dashboard Card
              DashboardCard(tasks: _tasks),
              const SizedBox(height: 16),

              // Filter Buttons Row
              SingleChildScrollView(
                scrollDirection: Axis.horizontal,
                child: Row(
                  children: ['All', 'Pending', 'Completed'].map((filter) {
                    final isSelected = _selectedFilter == filter;
                    return Padding(
                      padding: const EdgeInsets.only(right: 8),
                      child: ElevatedButton(
                        onPressed: () => setState(() => _selectedFilter = filter),
                        style: ElevatedButton.styleFrom(
                          backgroundColor: isSelected
                              ? AppTheme.primaryContainer
                              : AppTheme.surfaceVariant,
                          foregroundColor: isSelected
                              ? AppTheme.onPrimaryContainer
                              : AppTheme.onSurfaceVariant,
                          elevation: 0,
                          shape: RoundedRectangleBorder(
                            borderRadius: BorderRadius.circular(8),
                          ),
                        ),
                        child: Text(
                          filter,
                          style: TextStyle(
                            fontSize: 14,
                            fontWeight: isSelected
                                ? FontWeight.w600
                                : FontWeight.w500,
                          ),
                        ),
                      ),
                    );
                  }).toList(),
                ),
              ),
              const SizedBox(height: 10),

              // Compact Sort Row
              Row(
                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                children: [
                  Row(
                    children: const [
                      Icon(Icons.sort, size: 14, color: AppTheme.onSurfaceVariant),
                      SizedBox(width: 4),
                      Text(
                        'Sort by:',
                        style: TextStyle(
                          fontSize: 12,
                          fontWeight: FontWeight.w500,
                          color: AppTheme.onSurfaceVariant,
                        ),
                      ),
                    ],
                  ),
                  SingleChildScrollView(
                    scrollDirection: Axis.horizontal,
                    child: Row(
                      children: ['Default', 'Date', 'Priority'].map((sort) {
                        final isSelected = _selectedSort == sort;
                        return Padding(
                          padding: const EdgeInsets.only(left: 4),
                          child: InkWell(
                            onTap: () => setState(() => _selectedSort = sort),
                            borderRadius: BorderRadius.circular(6),
                            child: Container(
                              padding: const EdgeInsets.symmetric(
                                  horizontal: 8, vertical: 4),
                              decoration: BoxDecoration(
                                color: isSelected
                                    ? AppTheme.primaryContainer
                                    : AppTheme.surfaceVariant,
                                borderRadius: BorderRadius.circular(6),
                              ),
                              child: Text(
                                sort,
                                style: TextStyle(
                                  fontSize: 11,
                                  fontWeight: isSelected
                                      ? FontWeight.w600
                                      : FontWeight.normal,
                                  color: isSelected
                                      ? AppTheme.onPrimaryContainer
                                      : AppTheme.onSurfaceVariant,
                                ),
                              ),
                            ),
                          ),
                        );
                      }).toList(),
                    ),
                  ),
                ],
              ),
              const SizedBox(height: 14),

              // Section Header: Your tasks
              Row(
                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                children: [
                  const Text(
                    'Your tasks',
                    style: TextStyle(
                      fontSize: 18,
                      fontWeight: FontWeight.w600,
                      color: AppTheme.onSurface,
                    ),
                  ),
                  Text(
                    '${tasksToDisplay.length} tasks',
                    style: const TextStyle(
                      fontSize: 14,
                      color: AppTheme.onSurfaceVariant,
                    ),
                  ),
                ],
              ),
              const SizedBox(height: 8),

              // Task List or Empty State
              Expanded(
                child: tasksToDisplay.isEmpty
                    ? EmptyState(
                        isFiltered: _selectedFilter != 'All',
                        onActionClick: () {
                          if (_selectedFilter != 'All') {
                            setState(() => _selectedFilter = 'All');
                          } else if (widget.onAddClick != null) {
                            widget.onAddClick!();
                          }
                        },
                      )
                    : ListView.builder(
                        itemCount: tasksToDisplay.length + 1,
                        itemBuilder: (ctx, index) {
                          if (index == tasksToDisplay.length) {
                            return const Padding(
                              padding: EdgeInsets.symmetric(vertical: 16),
                              child: Center(
                                child: Text(
                                  'One thing at a time. You\'ve got this.',
                                  style: TextStyle(
                                    fontSize: 14,
                                    color: AppTheme.onSurfaceVariant,
                                  ),
                                ),
                              ),
                            );
                          }
                          final task = tasksToDisplay[index];
                          return TaskCard(
                            task: task,
                            onTaskClick: (_) {},
                            onToggleCompletion: _onToggleCompletion,
                            onShareClick: _onShareTask,
                            onDeleteClick: _onDeleteTask,
                          );
                        },
                      ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}
