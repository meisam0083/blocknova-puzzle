import 'dart:math';
import 'package:flutter/material.dart';
import 'package:shared_preferences/shared_preferences.dart';
import 'game_logic.dart';

void main() => runApp(const BlockNovaApp());

const bg = Color(0xFF0B1020);
const panel = Color(0xFF151D33);
const cyan = Color(0xFF50E3F2);
const purple = Color(0xFF9875FF);
const tileColors = [cyan, Color(0xFFFFB85C), Color(0xFF9B83FF)];

class BlockNovaApp extends StatelessWidget {
  const BlockNovaApp({super.key});
  @override
  Widget build(BuildContext context) => MaterialApp(
    title: 'BlockNova',
    debugShowCheckedModeBanner: false,
    theme: ThemeData(
      brightness: Brightness.dark,
      scaffoldBackgroundColor: bg,
      colorScheme: const ColorScheme.dark(primary: cyan, secondary: purple, surface: panel),
      fontFamily: 'Roboto',
      useMaterial3: true,
    ),
    home: const GameScreen(),
  );
}

class GameScreen extends StatefulWidget {
  const GameScreen({super.key});
  @override
  State<GameScreen> createState() => _GameScreenState();
}

class _GameScreenState extends State<GameScreen> {
  final PuzzleEngine game = PuzzleEngine();
  int? selected;
  bool soundOn = true;
  bool vibrationOn = true;
  bool darkTheme = true;
  bool loaded = false;

  @override
  void initState() {
    super.initState();
    _load();
  }

  Future<void> _load() async {
    final prefs = await SharedPreferences.getInstance();
    game.start(savedBest: prefs.getInt('best') ?? 0, savedCoins: prefs.getInt('coins') ?? 0);
    if (!mounted) return;
    setState(() {
      soundOn = prefs.getBool('sound') ?? true;
      vibrationOn = prefs.getBool('vibration') ?? true;
      darkTheme = prefs.getBool('dark') ?? true;
      loaded = true;
    });
  }

  Future<void> _save() async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.setInt('best', game.best);
    await prefs.setInt('coins', game.coins);
    await prefs.setBool('sound', soundOn);
    await prefs.setBool('vibration', vibrationOn);
    await prefs.setBool('dark', darkTheme);
  }

  void _newGame() {
    setState(() { game.start(savedBest: game.best, savedCoins: game.coins); selected = null; });
    _save();
  }

  void _place(int row, int col) {
    if (selected == null || game.gameOver) return;
    final ok = game.place(selected!, row, col);
    if (!ok) return;
    setState(() { selected = null; });
    _save();
    if (game.gameOver) {
      WidgetsBinding.instance.addPostFrameCallback((_) => _showGameOver());
    }
  }

  void _showGameOver() {
    if (!mounted) return;
    showDialog<void>(
      context: context,
      barrierDismissible: false,
      builder: (ctx) => AlertDialog(
        backgroundColor: panel,
        shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(24)),
        title: const Text('No more moves', textAlign: TextAlign.center, style: TextStyle(fontWeight: FontWeight.w800)),
        content: Column(mainAxisSize: MainAxisSize.min, children: [
          const Icon(Icons.auto_awesome, color: cyan, size: 44),
          const SizedBox(height: 12),
          Text('Your score: ${game.score}', style: const TextStyle(fontSize: 18)),
          Text('Best score: ${game.best}', style: const TextStyle(color: Colors.white60)),
        ]),
        actionsAlignment: MainAxisAlignment.center,
        actions: [FilledButton.icon(onPressed: () { Navigator.pop(ctx); _newGame(); }, icon: const Icon(Icons.refresh), label: const Text('Play again'))],
      ),
    );
  }

  void _openSettings() {
    showModalBottomSheet<void>(
      context: context,
      backgroundColor: panel,
      showDragHandle: true,
      builder: (ctx) => StatefulBuilder(builder: (ctx, modalSet) => Padding(
        padding: const EdgeInsets.fromLTRB(22, 8, 22, 30),
        child: Column(mainAxisSize: MainAxisSize.min, children: [
          const Align(alignment: Alignment.centerLeft, child: Text('Settings', style: TextStyle(fontSize: 22, fontWeight: FontWeight.bold))),
          SwitchListTile(title: const Text('Sound effects'), value: soundOn, onChanged: (v) { modalSet(() => soundOn = v); setState(() {}); _save(); }),
          SwitchListTile(title: const Text('Vibration'), value: vibrationOn, onChanged: (v) { modalSet(() => vibrationOn = v); setState(() {}); _save(); }),
          SwitchListTile(title: const Text('Dark theme'), value: darkTheme, onChanged: (v) { modalSet(() => darkTheme = v); setState(() {}); _save(); }),
          const SizedBox(height: 8),
          const Text('BlockNova • Version 1.0.0', style: TextStyle(color: Colors.white38, fontSize: 12)),
        ]),
      )),
    );
  }

  @override
  Widget build(BuildContext context) {
    if (!loaded) return const Scaffold(body: Center(child: CircularProgressIndicator(color: cyan)));
    return Scaffold(
      body: SafeArea(
        child: LayoutBuilder(builder: (context, constraints) {
          final compact = constraints.maxHeight < 700;
          return Padding(
            padding: const EdgeInsets.symmetric(horizontal: 18),
            child: Column(
              children: [
                const SizedBox(height: 10),
                _header(),
                SizedBox(height: compact ? 14 : 22),
                _scorePanel(),
                SizedBox(height: compact ? 14 : 20),
                Expanded(child: Center(child: AspectRatio(aspectRatio: 1, child: _board()))),
                SizedBox(height: compact ? 10 : 16),
                _pieceTray(),
                SizedBox(height: compact ? 10 : 16),
                _dailyGoal(),
                const SizedBox(height: 12),
              ],
            ),
          );
        }),
      ),
    );
  }

  Widget _header() => Row(children: [
    Container(width: 42, height: 42, decoration: BoxDecoration(gradient: const LinearGradient(colors: [cyan, purple]), borderRadius: BorderRadius.circular(14)), child: const Icon(Icons.grid_view_rounded, color: bg, size: 25)),
    const SizedBox(width: 11),
    const Expanded(child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
      Text('BLOCKNOVA', style: TextStyle(fontSize: 18, fontWeight: FontWeight.w900, letterSpacing: 2)),
      Text('BLOCK PUZZLE  •  BRAIN CHALLENGE', style: TextStyle(fontSize: 9, color: Colors.white54, letterSpacing: 1.1)),
    ])),
    IconButton(onPressed: _openSettings, icon: const Icon(Icons.tune_rounded), tooltip: 'Settings'),
    IconButton(onPressed: _newGame, icon: const Icon(Icons.refresh_rounded), tooltip: 'New game'),
  ]);

  Widget _scorePanel() => Container(
    padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 13),
    decoration: BoxDecoration(color: panel, borderRadius: BorderRadius.circular(20), border: Border.all(color: Colors.white.withOpacity(.06))),
    child: Row(children: [
      Expanded(child: _scoreItem('SCORE', game.score.toString(), cyan)),
      Container(width: 1, height: 36, color: Colors.white12),
      Expanded(child: _scoreItem('BEST', game.best.toString(), purple)),
      Container(width: 1, height: 36, color: Colors.white12),
      Expanded(child: _scoreItem('COINS', game.coins.toString(), const Color(0xFFFFC45C), icon: Icons.monetization_on_rounded)),
    ]),
  );

  Widget _scoreItem(String label, String value, Color color, {IconData? icon}) => Column(children: [
    Text(label, style: const TextStyle(fontSize: 9, letterSpacing: 1.4, color: Colors.white54, fontWeight: FontWeight.w700)),
    const SizedBox(height: 4),
    Row(mainAxisAlignment: MainAxisAlignment.center, children: [
      if (icon != null) ...[Icon(icon, size: 15, color: color), const SizedBox(width: 4)],
      Text(value, style: TextStyle(fontSize: 21, fontWeight: FontWeight.w900, color: color)),
    ]),
  ]);

  Widget _board() => Container(
    padding: const EdgeInsets.all(8),
    decoration: BoxDecoration(color: panel, borderRadius: BorderRadius.circular(18), border: Border.all(color: Colors.white.withOpacity(.08)), boxShadow: [BoxShadow(color: cyan.withOpacity(.06), blurRadius: 28, spreadRadius: 1)]),
    child: GridView.builder(
      physics: const NeverScrollableScrollPhysics(),
      itemCount: PuzzleEngine.size * PuzzleEngine.size,
      gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(crossAxisCount: PuzzleEngine.size, crossAxisSpacing: 4, mainAxisSpacing: 4),
      itemBuilder: (context, index) {
        final r = index ~/ PuzzleEngine.size, c = index % PuzzleEngine.size;
        final filled = game.board[r][c] != 0;
        return GestureDetector(
          onTap: () => _place(r, c),
          child: AnimatedContainer(
            duration: const Duration(milliseconds: 120),
            decoration: BoxDecoration(
              color: filled ? cyan : const Color(0xFF202B45),
              borderRadius: BorderRadius.circular(5),
              boxShadow: filled ? [BoxShadow(color: cyan.withOpacity(.22), blurRadius: 5)] : null,
              border: Border.all(color: filled ? cyan.withOpacity(.5) : Colors.white.withOpacity(.025)),
            ),
          ),
        );
      },
    ),
  );

  Widget _pieceTray() => Column(children: [
    Row(children: [
      const Text('YOUR BLOCKS', style: TextStyle(fontSize: 10, fontWeight: FontWeight.w800, letterSpacing: 1.5, color: Colors.white70)),
      const Spacer(),
      Text(selected == null ? 'Select a piece' : 'Tap the board to place', style: const TextStyle(fontSize: 10, color: cyan)),
    ]),
    const SizedBox(height: 10),
    SizedBox(height: 92, child: Row(
      children: List.generate(3, (i) => Expanded(child: GestureDetector(
        onTap: game.pieces[i] == null ? null : () => setState(() => selected = selected == i ? null : i),
        child: AnimatedContainer(
          duration: const Duration(milliseconds: 150),
          margin: const EdgeInsets.symmetric(horizontal: 5),
          decoration: BoxDecoration(
            color: selected == i ? cyan.withOpacity(.12) : panel,
            borderRadius: BorderRadius.circular(16),
            border: Border.all(color: selected == i ? cyan : Colors.white.withOpacity(.07), width: selected == i ? 1.6 : 1),
          ),
          child: game.pieces[i] == null
            ? const Center(child: Icon(Icons.check_rounded, color: Colors.white24))
            : Center(child: _piecePreview(game.pieces[i]!, i)),
        ),
      ))),
    )),
  ]);

  Widget _piecePreview(Piece piece, int index) {
    final color = tileColors[index % tileColors.length];
    final w = min(4, piece.width);
    final h = min(4, piece.height);
    return SizedBox(
      width: w * 17.0, height: h * 17.0,
      child: Stack(children: piece.cells.map((p) => Positioned(
        left: p.x * 17.0, top: p.y * 17.0,
        child: Container(width: 14, height: 14, decoration: BoxDecoration(color: color, borderRadius: BorderRadius.circular(4), boxShadow: [BoxShadow(color: color.withOpacity(.18), blurRadius: 4)])),
      )).toList()),
    );
  }

  Widget _dailyGoal() {
    final progress = min(1.0, game.clearedLines / 10);
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 10),
      decoration: BoxDecoration(color: panel.withOpacity(.75), borderRadius: BorderRadius.circular(15)),
      child: Row(children: [
        Container(width: 34, height: 34, decoration: BoxDecoration(color: purple.withOpacity(.15), borderRadius: BorderRadius.circular(11)), child: const Icon(Icons.flag_rounded, color: purple, size: 19)),
        const SizedBox(width: 10),
        Expanded(child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
          const Text('DAILY CHALLENGE', style: TextStyle(fontSize: 9, letterSpacing: 1.1, color: Colors.white60, fontWeight: FontWeight.bold)),
          const SizedBox(height: 4),
          Text('Clear 10 lines  •  ${game.clearedLines.clamp(0, 10)}/10', style: const TextStyle(fontSize: 12, fontWeight: FontWeight.w600)),
          const SizedBox(height: 6),
          ClipRRect(borderRadius: BorderRadius.circular(5), child: LinearProgressIndicator(value: progress, minHeight: 4, backgroundColor: Colors.white10, color: purple)),
        ])),
        const SizedBox(width: 12),
        Icon(progress >= 1 ? Icons.check_circle : Icons.stars_rounded, color: progress >= 1 ? cyan : Colors.amber, size: 22),
      ]),
    );
  }
}
