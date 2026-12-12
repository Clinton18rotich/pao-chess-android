package com.example.paochess.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import com.example.paochess.data.*
import com.example.paochess.ui.theme.*

@Composable
fun LocalMultiplayerScreen() {
    var board by remember { mutableStateOf(getInitialBoard()) }
    var selectedSquare by remember { mutableStateOf<Square?>(null) }
    var legalMoves by remember { mutableStateOf<List<Square>>(emptyList()) }
    var turn by remember { mutableStateOf(PieceColor.WHITE) }
    var gameStatus by remember { mutableStateOf("White's Turn") }
    var gameOver by remember { mutableStateOf(false) }
    
    // ═══ CHESS CLOCK STATE ═══
    var whiteTime by remember { mutableStateOf(300) } // 5 minutes in seconds
    var blackTime by remember { mutableStateOf(300) }
    var timerRunning by remember { mutableStateOf(false) }

    fun resetGame() {
        board = getInitialBoard()
        selectedSquare = null
        legalMoves = emptyList()
        turn = PieceColor.WHITE
        gameStatus = "White's Turn"
        gameOver = false
        whiteTime = 300
        blackTime = 300
        timerRunning = false
    }

    fun checkGameEnd() {
        timerRunning = true // Start the clock once the first move is made
        val whiteMoves = mutableListOf<Pair<Square, Square>>()
        val blackMoves = mutableListOf<Pair<Square, Square>>()
        
        for ((f, p) in board) {
            val moves = getLegalMoves(f, p, board)
            if (p.color == PieceColor.WHITE) {
                for (t in moves) whiteMoves.add(f to t)
            } else {
                for (t in moves) blackMoves.add(f to t)
            }
        }

        val whiteInCheck = isInCheck(PieceColor.WHITE, board)
        val blackInCheck = isInCheck(PieceColor.BLACK, board)

        if (blackMoves.isEmpty() && blackInCheck) {
            gameStatus = "🏆 Checkmate! White Wins!"
            gameOver = true
        } else if (whiteMoves.isEmpty() && whiteInCheck) {
            gameStatus = "🏆 Checkmate! Black Wins!"
            gameOver = true
        } else if (whiteMoves.isEmpty() || blackMoves.isEmpty()) {
            gameStatus = "🤝 Stalemate! It's a Draw."
            gameOver = true
        } else {
            turn = if (turn == PieceColor.WHITE) PieceColor.BLACK else PieceColor.WHITE
            gameStatus = if (turn == PieceColor.WHITE) "White's Turn" else "Black's Turn"
        }
    }

    // ═══ TIMER LOGIC ═══
    LaunchedEffect(turn, gameOver, timerRunning) {
        if (!gameOver && timerRunning) {
            while (true) {
                delay(1000L)
                if (turn == PieceColor.WHITE) {
                    if (whiteTime > 0) whiteTime-- else { gameStatus = "⏰ Time out! Black Wins!"; gameOver = true }
                } else {
                    if (blackTime > 0) blackTime-- else { gameStatus = "⏰ Time out! White Wins!"; gameOver = true }
                }
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(DarkBg).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("👥 Pass & Play", color = Orange, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Text("Hand the phone to your friend after each move!", color = LightGrey, fontSize = 12.sp)
        Spacer(Modifier.height(12.dp))
        
        Text(
            gameStatus, 
            color = if (gameOver) Green else if (turn == PieceColor.WHITE) White else Color(0xFFAAAAAA), 
            fontSize = 20.sp, 
            fontWeight = FontWeight.Bold
        )
        
        Spacer(Modifier.height(16.dp))

        // ═══ CLOCK UI ═══
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Black Clock
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(
                    containerColor = if (turn == PieceColor.BLACK && !gameOver) Orange else DarkSurface
                )
            ) {
                Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Black", color = if (turn == PieceColor.BLACK) Color.Black else LightGrey, fontSize = 12.sp)
                    val mins = blackTime / 60
                    val secs = blackTime % 60
                    Text(
                        text = String.format("%02d:%02d", mins, secs),
                        color = if (turn == PieceColor.BLACK) Color.Black else White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // White Clock
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(
                    containerColor = if (turn == PieceColor.WHITE && !gameOver) Orange else DarkSurface
                )
            ) {
                Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("White", color = if (turn == PieceColor.WHITE) Color.Black else LightGrey, fontSize = 12.sp)
                    val mins = whiteTime / 60
                    val secs = whiteTime % 60
                    Text(
                        text = String.format("%02d:%02d", mins, secs),
                        color = if (turn == PieceColor.WHITE) Color.Black else White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Box(modifier = Modifier.fillMaxWidth().aspectRatio(1f).background(Color(0xFF2B1A10)).padding(4.dp)) {
            Column(modifier = Modifier.fillMaxSize()) {
                for (rank in 7 downTo 0) {
                    Row(modifier = Modifier.fillMaxWidth().weight(1f)) {
                        for (file in 0..7) {
                            val sq = Square(file, rank)
                            val piece = board[sq]
                            val isDark = (file + rank) % 2 == 1
                            val sqColor = if (isDark) Color(0xFF8D6E63) else Color(0xFFF5F5F5)
                            val isSelected = selectedSquare == sq
                            val isLegal = legalMoves.contains(sq)

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .background(sqColor)
                                    .border(if (isSelected) 3.dp else 0.dp, if (isSelected) Orange else Color.Transparent)
                                    .clickable {
                                        if (gameOver) return@clickable

                                        if (isLegal) {
                                            board = applyMove(board, selectedSquare!!, sq)
                                            selectedSquare = null
                                            legalMoves = emptyList()
                                            checkGameEnd()
                                        } else if (piece != null && piece.color == turn) {
                                            selectedSquare = sq
                                            legalMoves = getLegalMoves(sq, piece, board)
                                        } else {
                                            selectedSquare = null
                                            legalMoves = emptyList()
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isLegal) Box(modifier = Modifier.size(12.dp).background(Color(0x8000FF00), CircleShape))
                                if (piece != null) {
                                    val symbol = when (piece.type) {
                                        PieceType.PAWN -> "♟"; PieceType.KNIGHT -> "♞"; PieceType.BISHOP -> "♝"
                                        PieceType.ROOK -> "♜"; PieceType.QUEEN -> "♛"; PieceType.KING -> "♚"
                                    }
                                    val text = if (piece.color == PieceColor.WHITE) {
                                        symbol.replace("♟","♙").replace("♞","♘").replace("♝","♗")
                                            .replace("♜","♖").replace("♛","♕").replace("♚","♔")
                                    } else symbol

                                    val pieceColor = if (piece.color == PieceColor.WHITE) Color.White else Color.Black
                                    val shadowColor = if (piece.color == PieceColor.WHITE) Color.Black else Color.White
                                    Text(
                                        text = text, 
                                        color = pieceColor, 
                                        fontSize = 28.sp, 
                                        fontWeight = FontWeight.Bold,
                                        style = androidx.compose.ui.text.TextStyle(
                                            shadow = androidx.compose.ui.graphics.Shadow(
                                                color = shadowColor, 
                                                offset = androidx.compose.ui.geometry.Offset(1f, 1f), 
                                                blurRadius = 2f
                                            )
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        Button(
            onClick = { resetGame() },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF555555)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("🔄 Restart Game")
        }
    }
}
