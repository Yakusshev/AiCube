import model.CubeState
import kotlin.collections.ArrayDeque

// ==========================================
// КОНСТАНТЫ
// ==========================================

const val FACE_TOP: String = "T"
const val FACE_BOTTOM: String = "B"
const val FACE_NORTH: String = "N"
const val FACE_SOUTH: String = "S"
const val FACE_EAST: String = "E"
const val FACE_WEST: String = "W"

const val DIR_UP: String = "UP"
const val DIR_DOWN: String = "DOWN"
const val DIR_LEFT: String = "LEFT"
const val DIR_RIGHT: String = "RIGHT"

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
    currentFace: String,
    direction: String
): String {
    return when (direction) {
        DIR_UP -> when (currentFace) {
            FACE_TOP -> FACE_NORTH
            FACE_NORTH -> FACE_BOTTOM
            FACE_BOTTOM -> FACE_SOUTH
            FACE_SOUTH -> FACE_TOP
            else -> currentFace
        }

        DIR_DOWN -> when (currentFace) {
            FACE_TOP -> FACE_SOUTH
            FACE_SOUTH -> FACE_BOTTOM
            FACE_BOTTOM -> FACE_NORTH
            FACE_NORTH -> FACE_TOP
            else -> currentFace
        }

        DIR_LEFT -> when (currentFace) {
            FACE_TOP -> FACE_WEST
            FACE_WEST -> FACE_BOTTOM
            FACE_BOTTOM -> FACE_EAST
            FACE_EAST -> FACE_TOP
            else -> currentFace
        }

        DIR_RIGHT -> when (currentFace) {
            FACE_TOP -> FACE_EAST
            FACE_EAST -> FACE_BOTTOM
            FACE_BOTTOM -> FACE_WEST
            FACE_WEST -> FACE_TOP
            else -> currentFace
        }

        else -> currentFace
    }
}

fun getSuccessors(
    state: CubeState,
    grid: List<List<Int>>
): List<CubeState> {
    val successors: MutableList<CubeState> = mutableListOf()
    val rows: Int = grid.size
    val cols: Int = grid[0].size

    val moves: List<Triple<Int, Int, String>> = listOf(
        Triple(
            first = 0,
            second = -1,
            third = DIR_UP
        ),
        Triple(
            first = 0,
            second = 1,
            third = DIR_DOWN
        ),
        Triple(
            first = -1,
            second = 0,
            third = DIR_LEFT
        ),
        Triple(
            first = 1,
            second = 0,
            third = DIR_RIGHT
        )
    )

    for (move in moves) {
        val dx: Int = move.first
        val dy: Int = move.second
        val action: String = move.third

        val nx: Int = state.x + dx
        val ny: Int = state.y + dy

        if (nx in 0..<cols && ny in 0..<rows && grid[ny][nx] != CELL_WALL) {
            val newFace: String = rollFace(
                currentFace = state.redFace,
                direction = action
            )

            val newState = CubeState(
                x = nx,
                y = ny,
                redFace = newFace,
                parent = state,
                action = action
            )

            successors.add(element = newState)
        }
    }

    return successors
}

fun depthFirstSearch(
    startState: CubeState,
    grid: List<List<Int>>,
    targetX: Int,
    targetY: Int
): CubeState? {
    val candidateList: ArrayDeque<CubeState> = ArrayDeque()
    candidateList.addLast(element = startState)

    val closedSet: MutableSet<Triple<Int, Int, String>> = mutableSetOf()

    while (candidateList.isNotEmpty()) {
        val currentState: CubeState =
            candidateList.removeLast()

        if (
            currentState.isGoal(
                targetX = targetX,
                targetY = targetY
            )
        ) {
            return currentState
        }

        closedSet.add(element = currentState.getTuple())

        val successors: List<CubeState> = getSuccessors(
            state = currentState,
            grid = grid
        )

        for (successor in successors) {
            if (!closedSet.contains(element = successor.getTuple())) {
                candidateList.addLast(element = successor)
            }
        }
    }

    return null
}


// ==========================================
// ОТОБРАЖЕНИЕ И АНИМАЦИЯ
// ==========================================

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

    val actionText: String = state.action ?: "СТАРТ"
    println(message = "Положение красной грани: ${state.redFace} | Действие: $actionText")
    println(message = "-".repeat(n = cols * 3))

    for (y in 0..<rows) {
        var rowStr = ""
        for (x in 0..<cols) {
            rowStr += if (x == state.x && y == state.y) {
                "[${state.redFace}]"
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
        redFace = FACE_TOP,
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