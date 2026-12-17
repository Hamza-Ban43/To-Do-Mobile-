import 'package:flutter/material.dart';

import '../theme/app_theme.dart';

class EmptyState extends StatelessWidget {
  final bool isFiltered;
  final VoidCallback onActionClick;

  const EmptyState({
    super.key,
    this.isFiltered = false,
    required this.onActionClick,
  });

  @override
  Widget build(BuildContext context) {
    final title = isFiltered ? 'No tasks here' : 'A fresh start awaits';
    final subtitle = isFiltered
        ? 'There are no tasks matching this filter.\nLet\'s look at the bigger picture.'
        : 'Clear mind, fresh possibilities.\nAdd your first task and take it from there.';
    final buttonText = isFiltered ? 'Show all tasks' : 'Add your first task';

    return Container(
      width: double.infinity,
      padding: const EdgeInsets.symmetric(vertical: 40, horizontal: 24),
      child: Column(
        mainAxisAlignment: MainAxisAlignment.center,
        crossAxisAlignment: CrossAxisAlignment.center,
        children: [
          Container(
            width: 64,
            height: 64,
            decoration: const BoxDecoration(
              color: AppTheme.primaryContainer,
              shape: BoxShape.circle,
            ),
            child: const Icon(
              Icons.check,
              size: 28,
              color: AppTheme.primary,
            ),
          ),
          const SizedBox(height: 16),
          Text(
            title,
            style: const TextStyle(
              fontSize: 18,
              fontWeight: FontWeight.w600,
              color: AppTheme.onSurface,
            ),
          ),
          const SizedBox(height: 8),
          Text(
            subtitle,
            textAlign: TextAlign.center,
            style: const TextStyle(
              fontSize: 14,
              color: AppTheme.onSurfaceVariant,
              height: 1.4,
            ),
          ),
          const SizedBox(height: 24),
          ElevatedButton.icon(
            onPressed: onActionClick,
            icon: Icon(isFiltered ? Icons.check : Icons.add, size: 18),
            label: Text(buttonText),
            style: ElevatedButton.styleFrom(
              backgroundColor: AppTheme.primary,
              foregroundColor: Colors.white,
              shape: RoundedRectangleBorder(
                borderRadius: BorderRadius.circular(12),
              ),
              padding: const EdgeInsets.symmetric(horizontal: 20, vertical: 12),
            ),
          ),
        ],
      ),
    );
  }
}
