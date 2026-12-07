package com.example.paochess.data

import kotlin.math.min

data class AIMove(val from: Square, val to: Square, val score: Int, val taunt: String)

object ChessAI {
    private const val PAWN_VALUE = 100
    private const val KNIGHT_VALUE = 320
    private const val BISHOP_VALUE = 330
    private const val ROOK_VALUE = 500
    private const val QUEEN_VALUE = 900
    private const val KING_VALUE = 20000

    private val blunderTaunts = listOf(
        "Did you even look at the board before moving?",
        "I didn't know we were playing with a handicap.",
        "Are you trying to lose on purpose?",
        "My grandmother calculates faster than that.",
        "That was a beautiful move... if you were trying to help me.",
        "Free real estate! Thank you.",
        "You left that piece undefended. Amateur mistake."
    )

    private val queenTaunts = listOf(
        "Your Queen is mine! Do you even know how to protect your pieces?",
        "The Queen is off the board. You might as well resign.",
        "Take your Queen back to the toy box."
    )

    private val checkmateTaunts = listOf(
        "Checkmate. Go back to the tutorials.",
        "You lost. Maybe try Tic-Tac-Toe next time?",
        "Game over. That was embarrassing to watch."
    )

    fun getBestMove(board: Map<Square, Piece>, aiColor: PieceColor = PieceColor.BLACK, difficulty: String = "medium"): AIMove? {
        val aiMoves = getAllLegalMoves(aiColor, board)
        if (aiMoves.isEmpty()) return null

        var bestMove: AIMove? = null
        val playerColor = if (aiColor == PieceColor.WHITE) PieceColor.BLACK else PieceColor.WHITE

        if (difficulty == "easy") {
            // EASY: 3-ply Minimax with random opening (the "recent" one)
            if (board.size >= 31 && Math.random() < 0.8) {
                val randomMove = aiMoves.random()
                return AIMove(randomMove.first, randomMove.second, 0, "")
            }
            
            var bestScore = Int.MIN_VALUE
            val depth = 3
            for (move in aiMoves) {
                val boardAfterAI = applyMove(board, move.first, move.second)
                if (isCheckmate(playerColor, boardAfterAI)) {
                    return AIMove(move.first, move.second, Int.MAX_VALUE, checkmateTaunts.random())
                }
                val score = -minimax(boardAfterAI, depth - 1, Int.MIN_VALUE + 1, Int.MAX_VALUE, playerColor, aiColor)
                if (score > bestScore) {
                    bestScore = score
                    bestMove = AIMove(move.first, move.second, bestScore, "")
                }
            }
        } 
        else {
            // ═══ RANDOM OPENING BOOK ═══
            // If it's the very first move for Black, play a random classic opening
            if (board.size == 32) {
                val classicOpenings = listOf(
                    Square(4, 6) to Square(4, 4), // e5 (King's Pawn)
                    Square(3, 6) to Square(3, 4), // d5 (Queen's Pawn)
                    Square(2, 7) to Square(5, 4), // Nf6 (Alekhine)
                    Square(6, 7) to Square(5, 5), // Nf6 (King's Knight)
                    Square(2, 6) to Square(2, 4), // c5 (Sicilian)
                    Square(5, 6) to Square(5, 4)  // f5 (Dutch)
                )
                val opening = classicOpenings.random()
                val validMove = aiMoves.find { it.first == opening.first && it.second == opening.second }
                if (validMove != null) {
                    return AIMove(validMove.first, validMove.second, 0, "")
                }
            }

            // HARD: Smart AI with Center Control and slight randomness
            var bestScore = Int.MIN_VALUE
            val scoredMoves = mutableListOf<AIMove>()

            for (move in aiMoves) {
                val boardAfterAI = applyMove(board, move.first, move.second)
                if (isCheckmate(playerColor, boardAfterAI)) {
                    return AIMove(move.first, move.second, Int.MAX_VALUE, checkmateTaunts.random())
                }
                val playerMoves = getAllLegalMoves(playerColor, boardAfterAI)
                var worstPlayerScore = Int.MAX_VALUE
                if (playerMoves.isEmpty()) {
                    worstPlayerScore = evaluateBoard(boardAfterAI, aiColor)
                } else {
                    for (pMove in playerMoves) {
                        val boardAfterPlayer = applyMove(boardAfterAI, pMove.first, pMove.second)
                        val score = evaluateBoard(boardAfterPlayer, aiColor)
                        worstPlayerScore = minOf(worstPlayerScore, score)
                    }
                }
                
                scoredMoves.add(AIMove(move.first, move.second, worstPlayerScore, ""))
                if (worstPlayerScore > bestScore) {
                    bestScore = worstPlayerScore
                }
            }
            
            // Pick randomly among the top moves (to stop it from playing the exact same game)
            val topMoves = scoredMoves.filter { it.score >= bestScore - 10 }
            if (topMoves.isNotEmpty()) {
                bestMove = topMoves.random()
            } else {
                bestMove = scoredMoves.maxByOrNull { it.score }
            }
        }

        // Generate taunt based on what was captured
        if (bestMove != null) {
            val capturedPiece = board[bestMove.to]
            var taunt = ""
            if (capturedPiece != null) {
                val squareName = "${'a' + bestMove.to.file}${bestMove.to.rank + 1}"
                val pieceName = capturedPiece.type.name.lowercase()
                taunt = when (capturedPiece.type) {
                    PieceType.QUEEN -> "You left your Queen on $squareName undefended. ${queenTaunts.random()}"
                    PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT -> 
                        "Your $pieceName on $squareName was completely undefended. ${blunderTaunts.random()}"
                    PieceType.PAWN -> "Free pawn on $squareName. ${blunderTaunts.random()}"
                    else -> blunderTaunts.random()
                }
            }
            bestMove = bestMove.copy(taunt = taunt)
        }

        return bestMove
    }

    fun evaluateBoard(board: Map<Square, Piece>, forColor: PieceColor): Int {
        var score = 0
        for ((sq, piece) in board) {
            val value = when (piece.type) {
                PieceType.PAWN -> PAWN_VALUE
                PieceType.KNIGHT -> KNIGHT_VALUE
                PieceType.BISHOP -> BISHOP_VALUE
                PieceType.ROOK -> ROOK_VALUE
                PieceType.QUEEN -> QUEEN_VALUE
                PieceType.KING -> KING_VALUE
            }
            
            // ═══ CENTER CONTROL BONUS ═══
            var centerBonus = 0
            if (sq.file in 3..4 && sq.rank in 3..4) {
                centerBonus = 30 // Huge bonus for central control
            } else if (sq.file in 2..5 && sq.rank in 2..5) {
                centerBonus = 10 // Smaller bonus for the extended center
            }
            
            // ═══ KNIGHT DEVELOPMENT BONUS ═══
            // Knights are strongest in the center (c3, f3, c6, f6)
            if (piece.type == PieceType.KNIGHT) {
                if (sq.file in 2..5 && sq.rank in 2..5) {
                    centerBonus += 20 // Extra reward for active knights
                } else if (sq.rank == 0 || sq.rank == 7) {
                    centerBonus -= 15 // Penalty for leaving knights on the back rank
                }
            }
            
            if (piece.color == forColor) {
                score += value + centerBonus
            } else {
                score -= (value + centerBonus)
            }
        }
        return score
    }

    private fun getAllLegalMoves(color: PieceColor, board: Map<Square, Piece>): List<Pair<Square, Square>> {
        val moves = mutableListOf<Pair<Square, Square>>()
        for ((from, piece) in board) {
            if (piece.color == color) {
                for (to in getLegalMoves(from, piece, board)) {
                    moves.add(Pair(from, to))
                }
            }
        }
        return moves
    }

    // ═══ MINIMAX WITH ALPHA-BETA PRUNING ═══
    private fun minimax(
        board: Map<Square, Piece>,
        depth: Int,
        alpha: Int,
        beta: Int,
        currentTurn: PieceColor,
        aiColor: PieceColor
    ): Int {
        var alphaVar = alpha
        if (depth == 0) {
            return evaluateBoard(board, aiColor)
        }

        val moves = getAllLegalMoves(currentTurn, board)
        if (moves.isEmpty()) {
            if (isInCheck(currentTurn, board)) {
                // If currentTurn is mated, return bad score for them
                return if (currentTurn == aiColor) -99999 else 99999
            }
            return 0 // Stalemate
        }

        var bestScore = if (currentTurn == aiColor) Int.MIN_VALUE else Int.MAX_VALUE

        for (move in moves) {
            val nextBoard = applyMove(board, move.first, move.second)
            val nextTurn = if (currentTurn == PieceColor.WHITE) PieceColor.BLACK else PieceColor.WHITE
            
            val score = minimax(nextBoard, depth - 1, alphaVar, beta, nextTurn, aiColor)

            if (currentTurn == aiColor) {
                bestScore = maxOf(bestScore, score)
                alphaVar = maxOf(alphaVar, bestScore)
            } else {
                bestScore = minOf(bestScore, score)
                beta
            }

            if (beta <= alphaVar) {
                break // Alpha-Beta prune
            }
        }
        return bestScore
    }

}


