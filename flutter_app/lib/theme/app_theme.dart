import 'package:flutter/material.dart';

class AppTheme {
  static const Color primary = Color(0xFF4F46E5);
  static const Color primaryContainer = Color(0xFFEEF2FF);
  static const Color onPrimaryContainer = Color(0xFF312E81);
  static const Color secondary = Color(0xFF6366F1);
  static const Color background = Color(0xFFF8FAFC);
  static const Color surface = Color(0xFFFFFFFF);
  static const Color surfaceVariant = Color(0xFFF1F5F9);
  static const Color onSurface = Color(0xFF0F172A);
  static const Color onSurfaceVariant = Color(0xFF64748B);
  static const Color outline = Color(0xFF94A3B8);
  static const Color outlineVariant = Color(0xFFE2E8F0);
  static const Color error = Color(0xFFEF4444);
  static const Color errorContainer = Color(0xFFFEE2E2);

  static ThemeData lightTheme = ThemeData(
    useMaterial3: true,
    colorScheme: const ColorScheme.light(
      primary: primary,
      onPrimary: Colors.white,
      primaryContainer: primaryContainer,
      onPrimaryContainer: onPrimaryContainer,
      secondary: secondary,
      surface: surface,
      onSurface: onSurface,
      surfaceContainerHighest: surfaceVariant,
      onSurfaceVariant: onSurfaceVariant,
      outline: outline,
      outlineVariant: outlineVariant,
      error: error,
      errorContainer: errorContainer,
    ),
    scaffoldBackgroundColor: background,
  );

  static Map<String, BadgeColor> badgeColors(String priority) {
    switch (priority) {
      case 'High':
        return {
          'colors': BadgeColor(
            bg: const Color(0xFFFEE2E2),
            text: const Color(0xFFDC2626),
          )
        };
      case 'Medium':
        return {
          'colors': BadgeColor(
            bg: const Color(0xFFFEF3C7),
            text: const Color(0xFFD97706),
          )
        };
      default:
        return {
          'colors': BadgeColor(
            bg: const Color(0xFFDCFCE7),
            text: const Color(0xFF16A34A),
          )
        };
    }
  }
}

class BadgeColor {
  final Color bg;
  final Color text;

  BadgeColor({required this.bg, required this.text});
}
