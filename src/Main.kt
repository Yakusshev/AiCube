import mapper.toCubePosition
import model.CubeState
import model.CubeMove
import model.CubePosition
import model.CubeFace
import model.Direction
import kotlin.collections.ArrayDeque

// ==========================================
// КОНСТАНТЫ
// ==========================================

const val CELL_EMPTY: Int = 1
const val CELL_WALL: Int = 0

val GAME_GRID: List<List<Int>> = listOf(
    listOf(1, 1, 1, 1, 1, 0),
    listOf(1, 0, 0, 1, 1, 1),
    listOf(1, 1, 1, 1, 0, 1),
    listOf(0, 0, 1, 1, 1, 1),
    listOf(1, 1, 1, 0, 0, 1)
)

const val START_X_COORD: Int = 0
const val START_Y_COORD: Int = 0
const val TARGET_X_COORD: Int = 5
const val TARGET_Y_COORD: Int = 4

const val ANIMATION_DELAY_MS: Long = 600L

fun rollFace(
    currentFace: CubeFace,
    direction: Direction
): CubeFace {
    return when (direction) {
        Direction.UP -> when (currentFace) {
            CubeFace.TOP -> CubeFace.NORTH
            CubeFace.NORTH -> CubeFace.BOTTOM
            CubeFace.BOTTOM -> CubeFace.SOUTH
            CubeFace.SOUTH -> CubeFace.TOP
            else -> currentFace
        }

        Direction.DOWN -> when (currentFace) {
            CubeFace.TOP -> CubeFace.SOUTH
            CubeFace.SOUTH -> CubeFace.BOTTOM
            CubeFace.BOTTOM -> CubeFace.NORTH
            CubeFace.NORTH -> CubeFace.TOP
            else -> currentFace
        }

        Direction.LEFT -> when (currentFace) {
            CubeFace.TOP -> CubeFace.WEST
            CubeFace.WEST -> CubeFace.BOTTOM
            CubeFace.BOTTOM -> CubeFace.EAST
            CubeFace.EAST -> CubeFace.TOP
            else -> currentFace
        }

        Direction.RIGHT -> when (currentFace) {
            CubeFace.TOP -> CubeFace.EAST
            CubeFace.EAST -> CubeFace.BOTTOM
            CubeFace.BOTTOM -> CubeFace.WEST
            CubeFace.WEST -> CubeFace.TOP
            else -> currentFace
        }
    }
}

//Раскрывает узел - возвращает новые возможные состояния куба
fun getNextPossibleStateList(
    state: CubeState,
    grid: List<List<Int>>
): List<CubeState> {
    val successors: MutableList<CubeState> = mutableListOf()
    val rows: Int = grid.size
    val cols: Int = grid[0].size

    // Используем нашу собственную модель вместо Triple
    val moves: List<CubeMove> = listOf(
        CubeMove(
            dx = 0,
            dy = -1,
            action = Direction.UP
        ),
        CubeMove(
            dx = 0,
            dy = 1,
            action = Direction.DOWN
        ),
        CubeMove(
            dx = -1,
            dy = 0,
            action = Direction.LEFT
        ),
        CubeMove(
            dx = 1,
            dy = 0,
            action = Direction.RIGHT
        )
    )

    for (move in moves) {
        val nx: Int = state.x + move.dx
        val ny: Int = state.y + move.dy

        if (
            nx in 0..<cols
            && ny in 0..<rows
            && grid[ny][nx] != CELL_WALL
        ) {
            val newFace: CubeFace = rollFace(
                currentFace = state.redFace,
                direction = move.action
            )

            val newState = CubeState(
                x = nx,
                y = ny,
                redFace = newFace,
                parent = state,
                action = move.action
            )

            successors.add(element = newState)
        }
    }

    return successors
}

//возвращает состояние в котором куб находится в искомой позиции
//за счет поля parent возможно восстановить полный путь куба
fun depthFirstSearch(
    startState: CubeState,
    grid: List<List<Int>>,
    targetX: Int,
    targetY: Int
): CubeState? {
    val candidateList: ArrayDeque<CubeState> = ArrayDeque()
    candidateList.addLast(element = startState)

    //сет состояний, в которых куб уже был
    val closedSet: MutableSet<CubePosition> = mutableSetOf()

    while (candidateList.isNotEmpty()) {
        val currentState: CubeState = candidateList.removeLast()

        val currentStateIsGoal = currentState.isGoal(
            targetX = targetX,
            targetY = targetY,
        )
        if (currentStateIsGoal) {
            return currentState
        }

        closedSet.add(element = currentState.toCubePosition())

        val nextPossibleCubeStateList: List<CubeState> = getNextPossibleStateList(
            state = currentState,
            grid = grid
        )

        for (cubeState in nextPossibleCubeStateList) {
            if (!closedSet.contains(element = cubeState.toCubePosition())) {
                candidateList.addLast(element = cubeState)
            }
        }
    }

    return null
}

/**
 * Отображение и анимация
 */

fun clearScreen() {
    print(message = "\u001b[H\u001b[2J")
    System.out.flush()
}

fun printGrid(
    grid: List<List<Int>>,
    state: CubeState,
    targetX: Int,
    targetY: Int
) {
    val rows: Int = grid.size
    val cols: Int = grid[0].size

    val actionText: String = state.action?.name ?: "СТАРТ"
    println(message = "Положение красной грани: ${state.redFace.code} | Действие: $actionText")
    println(message = "-".repeat(n = cols * 3))

    for (y in 0..<rows) {
        var rowStr = ""
        for (x in 0..<cols) {
            rowStr += if (x == state.x && y == state.y) {
                "[${state.redFace.code}]"
            } else if (x == targetX && y == targetY) {
                " Х "
            } else if (grid[y][x] == CELL_WALL) {
                "███"
            } else {
                " . "
            }
        }
        println(message = rowStr)
    }
    println(message = "-".repeat(n = cols * 3))
}

fun animateSolution(
    path: List<CubeState>,
    grid: List<List<Int>>,
    targetX: Int,
    targetY: Int
) {
    for ((step, state) in path.withIndex()) {
        clearScreen()
        println(message = "Шаг $step из ${path.size - 1}")

        printGrid(
            grid = grid,
            state = state,
            targetX = targetX,
            targetY = targetY
        )
    }
}

fun main() {
    val initialState = CubeState(
        x = START_X_COORD,
        y = START_Y_COORD,
        redFace = CubeFace.TOP,
        parent = null,
        action = null
    )

    println(message = "Идет поиск решения (DFS)...")

    val finalState: CubeState? = depthFirstSearch(
        startState = initialState,
        grid = GAME_GRID,
        targetX = TARGET_X_COORD,
        targetY = TARGET_Y_COORD
    )

    if (finalState != null) {
        val solutionPath: MutableList<CubeState> = mutableListOf()
        var currentNode: CubeState? = finalState

        while (currentNode != null) {
            solutionPath.add(element = currentNode)
            currentNode = currentNode.parent
        }

        solutionPath.reverse()

        println(message = "Решение найдено! Количество шагов: ${solutionPath.size - 1}")

        animateSolution(
            path = solutionPath,
            grid = GAME_GRID,
            targetX = TARGET_X_COORD,
            targetY = TARGET_Y_COORD
        )
        println(message = "\nЦелевое состояние достигнуто! (Красная грань внизу [B] на целевой метке)")
    } else {
        println(message = "\nРешение не найдено. Путь заблокирован или цель недостижима.")
    }
}