package engine

import model.CubeFace
import model.CubeMove
import model.CubeState
import model.Direction

// ==========================================
// КОНСТАНТЫ
// ==========================================

const val CELL_EMPTY: Int = 1
const val CELL_WALL: Int = 0

// ==========================================
// МЕХАНИКА КУБА
// ==========================================

fun rollFace(
    currentFace: CubeFace,
    direction: Direction
): CubeFace {
    return when (direction) {
        Direction.UP -> when (currentFace) {
            CubeFace.TOP    -> CubeFace.NORTH
            CubeFace.NORTH  -> CubeFace.BOTTOM
            CubeFace.BOTTOM -> CubeFace.SOUTH
            CubeFace.SOUTH  -> CubeFace.TOP
            else            -> currentFace
        }

        Direction.DOWN -> when (currentFace) {
            CubeFace.TOP    -> CubeFace.SOUTH
            CubeFace.SOUTH  -> CubeFace.BOTTOM
            CubeFace.BOTTOM -> CubeFace.NORTH
            CubeFace.NORTH  -> CubeFace.TOP
            else            -> currentFace
        }

        Direction.LEFT -> when (currentFace) {
            CubeFace.TOP    -> CubeFace.WEST
            CubeFace.WEST   -> CubeFace.BOTTOM
            CubeFace.BOTTOM -> CubeFace.EAST
            CubeFace.EAST   -> CubeFace.TOP
            else            -> currentFace
        }

        Direction.RIGHT -> when (currentFace) {
            CubeFace.TOP    -> CubeFace.EAST
            CubeFace.EAST   -> CubeFace.BOTTOM
            CubeFace.BOTTOM -> CubeFace.WEST
            CubeFace.WEST   -> CubeFace.TOP
            else            -> currentFace
        }
    }
}

// Раскрывает узел - возвращает новые возможные состояния куба
fun getNextPossibleStateList(
    state: CubeState,
    grid: List<List<Int>>
): List<CubeState> {
    val successors: MutableList<CubeState> = mutableListOf()
    val rows: Int = grid.size
    val cols: Int = grid[0].size

    val moves: List<CubeMove> = listOf(
        CubeMove(dx = 0,  dy = -1, action = Direction.UP),
        CubeMove(dx = 0,  dy = 1,  action = Direction.DOWN),
        CubeMove(dx = -1, dy = 0,  action = Direction.LEFT),
        CubeMove(dx = 1,  dy = 0,  action = Direction.RIGHT)
    )

    for (move in moves) {
        val nx: Int = state.x + move.dx
        val ny: Int = state.y + move.dy

        if (nx in 0..<cols && ny in 0..<rows && grid[ny][nx] != CELL_WALL) {
            val newFace: CubeFace = rollFace(
                currentFace = state.redFace,
                direction = move.action
            )
            successors.add(
                CubeState(
                    x = nx,
                    y = ny,
                    redFace = newFace,
                    parent = state,
                    action = move.action
                )
            )
        }
    }

    return successors
}
