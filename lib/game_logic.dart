import 'dart:math';

class Piece {
  const Piece(this.cells);
  final List<Point<int>> cells;
  int get width => cells.map((p) => p.x).reduce(max) + 1;
  int get height => cells.map((p) => p.y).reduce(max) + 1;
}

class PuzzleEngine {
  PuzzleEngine({Random? random}) : _random = random ?? Random();
  static const int size = 8;
  final Random _random;
  List<List<int>> board = List.generate(size, (_) => List.filled(size, 0));
  int score = 0, best = 0, coins = 0, clearedLines = 0;
  bool gameOver = false;
  List<Piece?> pieces = [];

  static const List<List<Point<int>>> shapes = [
    [Point(0, 0)],
    [Point(0, 0), Point(1, 0)],
    [Point(0, 0), Point(0, 1)],
    [Point(0, 0), Point(1, 0), Point(2, 0)],
    [Point(0, 0), Point(0, 1), Point(0, 2)],
    [Point(0, 0), Point(1, 0), Point(0, 1), Point(1, 1)],
    [Point(0, 0), Point(1, 0), Point(2, 0), Point(1, 1)],
    [Point(1, 0), Point(0, 1), Point(1, 1), Point(2, 1)],
    [Point(0, 0), Point(0, 1), Point(1, 1), Point(2, 1)],
    [Point(0, 0), Point(1, 0), Point(1, 1), Point(2, 1)],
    [Point(1, 0), Point(2, 0), Point(0, 1), Point(1, 1)],
    [Point(0, 0), Point(1, 0), Point(2, 0), Point(3, 0)],
    [Point(0, 0), Point(0, 1), Point(0, 2), Point(0, 3)],
    [Point(0, 0), Point(1, 0), Point(2, 0), Point(0, 1), Point(1, 1), Point(2, 1)],
    [Point(0, 0), Point(1, 0), Point(2, 0), Point(1, 1), Point(1, 2)],
  ];

  void start({int savedBest = 0, int savedCoins = 0}) {
    board = List.generate(size, (_) => List.filled(size, 0));
    score = 0; best = savedBest; coins = savedCoins;
    clearedLines = 0; gameOver = false; _deal();
  }

  void _deal() {
    pieces = List.generate(3, (_) {
      final shape = shapes[_random.nextInt(shapes.length)];
      return Piece(List<Point<int>>.unmodifiable(shape));
    });
    _checkGameOver();
  }

  bool canPlace(Piece piece, int row, int col) {
    for (final p in piece.cells) {
      final r = row + p.y, c = col + p.x;
      if (r < 0 || c < 0 || r >= size || c >= size || board[r][c] != 0) return false;
    }
    return true;
  }

  bool place(int pieceIndex, int row, int col) {
    if (gameOver || pieceIndex < 0 || pieceIndex >= pieces.length) return false;
    final piece = pieces[pieceIndex];
    if (piece == null || !canPlace(piece, row, col)) return false;
    for (final p in piece.cells) { board[row + p.y][col + p.x] = 1; }
    score += piece.cells.length;
    pieces[pieceIndex] = null;

    final rows = <int>[], cols = <int>[];
    for (var r = 0; r < size; r++) {
      if (board[r].every((v) => v != 0)) rows.add(r);
    }
    for (var c = 0; c < size; c++) {
      if (List.generate(size, (r) => board[r][c]).every((v) => v != 0)) cols.add(c);
    }
    for (final r in rows) { for (var c = 0; c < size; c++) { board[r][c] = 0; } }
    for (final c in cols) { for (var r = 0; r < size; r++) { board[r][c] = 0; } }
    final lines = rows.length + cols.length;
    if (lines > 0) { score += lines * 10 + (lines > 1 ? lines * 5 : 0); clearedLines += lines; coins += lines; }
    if (score > best) best = score;
    if (pieces.every((p) => p == null)) { _deal(); } else { _checkGameOver(); }
    return true;
  }

  void _checkGameOver() {
    final available = pieces.whereType<Piece>();
    gameOver = available.isNotEmpty && !available.any(hasAnyMove);
  }

  bool hasAnyMove(Piece piece) {
    for (var r = 0; r < size; r++) {
      for (var c = 0; c < size; c++) {
        if (canPlace(piece, r, c)) return true;
      }
    }
    return false;
  }
}
