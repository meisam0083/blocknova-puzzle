import 'package:flutter_test/flutter_test.dart';
import 'package:blocknova/main.dart';

void main() {
  testWidgets('BlockNova launches and shows its title', (tester) async {
    await tester.pumpWidget(const BlockNovaApp());
    expect(find.text('BLOCKNOVA'), findsOneWidget);
    expect(find.text('YOUR BLOCKS'), findsOneWidget);
  });
}
