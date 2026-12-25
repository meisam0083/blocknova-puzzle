import 'dart:math';
import 'package:flutter_test/flutter_test.dart';
import 'package:blocknova/game_logic.dart';

void main() {
  test('places a piece and increases score', () {
    final game = PuzzleEngine(random: Random(4));
    game.start();
    final piece = game.pieces[0]!;
    expect(game.place(0, 0, 0), isTrue);
    expect(game.score, piece.cells.length);
    expect(game.board.expand((row) => row).where((v) => v != 0).length,
        piece.cells.length);
  });

  test('rejects occupied and out-of-bounds cells', () {
    final game = PuzzleEngine(random: Random(2));
    game.start();
    final single = Piece([Point<int>(0, 0)]);
    game.board[0][0] = 1;
    expect(game.canPlace(single, 0, 0), isFalse);
    expect(game.canPlace(single, 8, 0), isFalse);
    expect(game.canPlace(single, 0, 8), isFalse);
  });
}
