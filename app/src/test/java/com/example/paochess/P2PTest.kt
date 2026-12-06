package com.example.paochess

import com.example.paochess.data.*
import org.junit.Assert.*
import org.junit.Test

class P2PTest {

    @Test
    fun testBoardSerializationRoundTrip() {
        val board = getInitialBoard()
        // Simulate a move (e2 to e4)
        val movedBoard = applyMove(board, Square(4, 1), Square(4, 3))
        
        // Serialize the board as a string (what gets sent over Wi-Fi)
        val serialized = serializeBoardForTest(movedBoard)
        
        // Deserialize back (what the other phone receives)
        val deserialized = deserializeBoardForTest(serialized)
        
        assertEquals("Boards must match after round trip", movedBoard, deserialized)
    }
}

fun serializeBoardForTest(board: Map<Square, Piece>): String {
    return board.entries.joinToString("|") { "${it.key.file},${it.key.rank},${it.value.type.name},${it.value.color.name}" }
}

fun deserializeBoardForTest(str: String): Map<Square, Piece> {
    if (str.isEmpty()) return getInitialBoard()
    val map = mutableMapOf<Square, Piece>()
    str.split("|").forEach { entry ->
        val parts = entry.split(",")
        if (parts.size == 4) {
            map[Square(parts[0].toInt(), parts[1].toInt())] = Piece(PieceType.valueOf(parts[2]), PieceColor.valueOf(parts[3]))
        }
    }
    return map
}
