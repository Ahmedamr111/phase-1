import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:flutter_recipe_app/main.dart';

void main() {
  testWidgets('Displays initial Egyptian recipes and navigates to details',
      (WidgetTester tester) async {
    await tester.pumpWidget(const RecipeFlutterApp());

    // Verify Home Screen title and sample recipes appear
    expect(find.text('RecipeApp Flutter'), findsOneWidget);
    expect(find.text('Egyptian Koshary'), findsOneWidget);

    // Tap recipe item to navigate via Navigator.push to RecipeDetailScreen
    await tester.tap(find.text('Egyptian Koshary'));
    await tester.pumpAndSettle();

    expect(find.text('Ingredients'), findsOneWidget);
    expect(find.text('Back to Recipes'), findsOneWidget);

    // Tap Back button (Navigator.pop)
    await tester.tap(find.text('Back to Recipes'));
    await tester.pumpAndSettle();

    expect(find.text('RecipeApp Flutter'), findsOneWidget);
  });

  testWidgets('Filters recipe list when typing in search box',
      (WidgetTester tester) async {
    await tester.pumpWidget(const RecipeFlutterApp());

    await tester.enterText(find.byType(TextField), 'Umm Ali');
    await tester.pump();

    expect(find.text('Umm Ali Dessert'), findsOneWidget);
    expect(find.text('Egyptian Koshary'), findsNothing);
  });
}
