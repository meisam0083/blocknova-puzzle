package com.blocknova.game

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.consume
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Night = Color(0xFF0B1020)
private val PanelDark = Color(0xFF151D33)
private val Cyan = Color(0xFF50E3F2)
private val Purple = Color(0xFF9875FF)
private val Tile = Color(0xFF202B45)
private val PieceColors = listOf(Cyan, Color(0xFFFFB85C), Color(0xFF9B83FF))

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("blocknova", Context.MODE_PRIVATE)
        val engine = GameEngine().apply { start(prefs.getInt("best", 0), prefs.getInt("coins", 0)) }
        setContent {
            BlockNovaScreen(engine, prefs.getBoolean("sound", true), prefs.getBoolean("vibration", true),
                prefs.getBoolean("dark", true),
                { best, coins, sound, vibration, dark ->
                    prefs.edit().putInt("best", best).putInt("coins", coins).putBoolean("sound", sound)
                        .putBoolean("vibration", vibration).putBoolean("dark", dark).apply()
                }, { sound, vibration -> feedback(sound, vibration) })
        }
    }
    @Suppress("DEPRECATION")
    private fun feedback(sound: Boolean, vibration: Boolean) {
        if (sound) runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 35).startTone(ToneGenerator.TONE_PROP_BEEP, 65) }
        if (vibration) {
            val v = if (android.os.Build.VERSION.SDK_INT >= 31) getSystemService(VibratorManager::class.java).defaultVibrator
                else getSystemService(VIBRATOR_SERVICE) as Vibrator
            if (v.hasVibrator()) {
                if (android.os.Build.VERSION.SDK_INT >= 26) {
                    v.vibrate(VibrationEffect.createOneShot(24, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    v.vibrate(24)
                }
            }
        }
    }
}

@Composable
private fun BlockNovaScreen(
    engine: GameEngine, initialSound: Boolean, initialVibration: Boolean, initialDark: Boolean,
    save: (Int, Int, Boolean, Boolean, Boolean) -> Unit, feedback: (Boolean, Boolean) -> Unit
) {
    var refresh by remember { mutableIntStateOf(0) }
    var selected by remember { mutableIntStateOf(-1) }
    var sound by remember { mutableStateOf(initialSound) }
    var vibration by remember { mutableStateOf(initialVibration) }
    var dark by remember { mutableStateOf(initialDark) }
    var settings by remember { mutableStateOf(false) }
    var gameOver by remember { mutableStateOf(false) }
    var boardOrigin by remember { mutableStateOf(Offset.Zero) }
    var boardWidthPx by remember { mutableFloatStateOf(0f) }
    var boardHeightPx by remember { mutableFloatStateOf(0f) }
    val pieceOrigins = remember { mutableStateListOf(Offset.Zero, Offset.Zero, Offset.Zero) }
    val density = androidx.compose.ui.platform.LocalDensity.current
    fun dropPiece(index: Int, fingerInRoot: Offset) {
        if (boardWidthPx <= 0f || boardHeightPx <= 0f) return
        val localX = fingerInRoot.x - boardOrigin.x
        val localY = fingerInRoot.y - boardOrigin.y
        val pad = with(density) { 7.dp.toPx() }
        val gap = with(density) { 4.dp.toPx() }
        val cell = (boardWidthPx - 2f * pad - 7f * gap) / GameEngine.SIZE
        val col = ((localX - pad) / (cell + gap)).toInt()
        val row = ((localY - pad) / (cell + gap)).toInt()
        if (row in 0 until GameEngine.SIZE && col in 0 until GameEngine.SIZE &&
            engine.place(index, row, col)) {
            selected = -1
            feedback(sound, vibration)
            persist()
            refresh++
            gameOver = engine.gameOver
        }
    }
    val bg = if (dark) Night else Color(0xFFF0F3FA)
    val panel = if (dark) PanelDark else Color.White
    val fg = if (dark) Color.White else Color(0xFF172033)
    val muted = if (dark) Color(0xFF9AA7C0) else Color(0xFF65718A)
    fun persist() = save(engine.best, engine.coins, sound, vibration, dark)
    fun restart() {
        engine.start(engine.best, engine.coins); selected = -1; gameOver = false
        refresh++; persist()
    }
    MaterialTheme(colorScheme = if (dark) darkColorScheme(primary = Cyan, secondary = Purple, background = bg, surface = panel)
        else lightColorScheme(primary = Color(0xFF168B9A), secondary = Purple, background = bg, surface = panel)) {
        Surface(Modifier.fillMaxSize(), color = bg) {
            Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(Brush.linearGradient(listOf(Cyan, Purple))), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.GridView, null, tint = Night, modifier = Modifier.size(25.dp))
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("BLOCKNOVA", color = fg, fontSize = 18.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                        Text("BLOCK PUZZLE  •  BRAIN CHALLENGE", color = muted, fontSize = 9.sp, letterSpacing = 1.sp)
                    }
                    IconButton(onClick = { settings = true }) { Icon(Icons.Default.Settings, "Settings", tint = fg) }
                    IconButton(onClick = { restart() }) { Icon(Icons.Default.Refresh, "New game", tint = fg) }
                }
                Spacer(Modifier.height(14.dp))
                Card(colors = CardDefaults.cardColors(containerColor = panel), shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth().padding(vertical = 13.dp, horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        ScoreItem("SCORE", engine.score.toString(), Cyan, Modifier.weight(1f))
                        VerticalDivider(color = muted.copy(alpha = .25f), modifier = Modifier.height(36.dp))
                        ScoreItem("BEST", engine.best.toString(), Purple, Modifier.weight(1f))
                        VerticalDivider(color = muted.copy(alpha = .25f), modifier = Modifier.height(36.dp))
                        ScoreItem("COINS", engine.coins.toString(), Color(0xFFFFC45C), Modifier.weight(1f), true)
                    }
                }
                Spacer(Modifier.height(14.dp))
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(Modifier.fillMaxWidth().aspectRatio(1f).onGloballyPositioned {
                        boardOrigin = it.positionInRoot()
                        boardWidthPx = it.size.width.toFloat()
                        boardHeightPx = it.size.height.toFloat()
                    }.clip(RoundedCornerShape(18.dp)).background(panel).padding(7.dp)) {
                        repeat(GameEngine.SIZE) { r ->
                            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                repeat(GameEngine.SIZE) { c ->
                                    val filled = engine.board[r][c] != 0
                                    Box(Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(5.dp))
                                        .background(if (filled) Cyan else Tile.copy(alpha = if (dark) 1f else .18f))
                                        .border(1.dp, if (filled) Cyan.copy(alpha = .55f) else muted.copy(alpha = .08f), RoundedCornerShape(5.dp))
                                        .clickable {
                                            if (selected >= 0 && engine.place(selected, r, c)) {
                                                selected = -1; feedback(sound, vibration); persist(); refresh++
                                                gameOver = engine.gameOver
                                            }
                                        })
                                }
                            }
                            if (r != GameEngine.SIZE - 1) Spacer(Modifier.height(4.dp))
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("YOUR BLOCKS", color = fg, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                    Spacer(Modifier.weight(1f))
                    Text(if (selected < 0) "Select a piece" else "Tap the board to place", color = Cyan, fontSize = 10.sp)
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth().height(88.dp), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    engine.pieces.forEachIndexed { index, piece ->
                        Card(Modifier.weight(1f).fillMaxHeight()
                            .onGloballyPositioned { pieceOrigins[index] = it.positionInRoot() }
                            .pointerInput(index, refresh, piece) {
                                var dragStart = Offset.Zero
                                var dragTotal = Offset.Zero
                                detectDragGestures(
                                    onDragStart = { dragStart = it; dragTotal = Offset.Zero },
                                    onDrag = { change, amount -> dragTotal += amount; change.consume() },
                                    onDragEnd = {
                                        if (piece != null) dropPiece(index, pieceOrigins[index] + dragStart + dragTotal)
                                    }
                                )
                            }
                            .clickable(enabled = piece != null) {
                                selected = if (selected == index) -1 else index
                            }.border(if (selected == index) 1.5.dp else 1.dp, if (selected == index) Cyan else muted.copy(alpha = .18f), RoundedCornerShape(15.dp)),
                            colors = CardDefaults.cardColors(containerColor = if (selected == index) Cyan.copy(alpha = .12f) else panel),
                            shape = RoundedCornerShape(15.dp)) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                if (piece == null) Text("✓", color = muted, fontSize = 22.sp) else PiecePreview(piece, PieceColors[index])
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                val progress = (engine.clearedLines / 10f).coerceIn(0f, 1f)
                Card(colors = CardDefaults.cardColors(containerColor = panel), shape = RoundedCornerShape(15.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Stars, null, tint = Purple, modifier = Modifier.size(25.dp))
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text("DAILY CHALLENGE", color = muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                            Text("Clear 10 lines  •  ${engine.clearedLines.coerceAtMost(10)}/10", color = fg, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(5.dp))
                            LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(4.dp)), color = Purple, trackColor = muted.copy(alpha = .15f))
                        }
                        Spacer(Modifier.width(10.dp))
                        Icon(Icons.Rounded.AutoAwesome, null, tint = if (progress >= 1f) Cyan else Color(0xFFFFC45C))
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
    if (settings) AlertDialog(onDismissRequest = { settings = false }, title = { Text("Settings") }, text = {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) { Text("Sound effects", Modifier.weight(1f)); Switch(sound, { sound = it; persist() }) }
            Row(verticalAlignment = Alignment.CenterVertically) { Text("Vibration", Modifier.weight(1f)); Switch(vibration, { vibration = it; persist() }) }
            Row(verticalAlignment = Alignment.CenterVertically) { Text("Dark theme", Modifier.weight(1f)); Switch(dark, { dark = it; persist() }) }
            Text("BlockNova • Version 1.0.0", color = Color.Gray, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
        }
    }, confirmButton = { TextButton(onClick = { settings = false }) { Text("Done") } })
    if (gameOver) AlertDialog(onDismissRequest = {}, title = { Text("No more moves", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
        text = { Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Rounded.AutoAwesome, null, tint = Cyan, modifier = Modifier.size(42.dp))
            Text("Your score: ${engine.score}")
            Text("Best score: ${engine.best}", color = Color.Gray)
        } }, confirmButton = { Button(onClick = { restart() }) { Text("Play again") } })
    refresh.hashCode()
}

@Composable
private fun ScoreItem(label: String, value: String, color: Color, modifier: Modifier = Modifier, coin: Boolean = false) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 9.sp, color = Color.Gray, letterSpacing = 1.2.sp, fontWeight = FontWeight.Bold)
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (coin) Icon(Icons.Rounded.MonetizationOn, null, tint = color, modifier = Modifier.size(15.dp))
            Text(value, color = color, fontSize = 20.sp, fontWeight = FontWeight.Black)
        }
    }
}

@Composable
private fun PiecePreview(piece: Piece, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        repeat(piece.height) { y ->
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                repeat(piece.width) { x ->
                    Box(Modifier.size(12.dp).clip(RoundedCornerShape(3.dp)).background(if (piece.cells.contains(Cell(x,y))) color else Color.Transparent))
                }
            }
        }
    }
}
