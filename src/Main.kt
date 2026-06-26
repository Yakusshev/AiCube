import engine.CELL_WALL
import model.CubeState
import model.CubeFace
import usecase.BreadthFirstSearchUseCase
import usecase.DepthFirstSearchUseCase
import usecase.HeuristicSearchUseCase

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

// ==========================================
// ТОЧКА ВХОДА
// ==========================================

fun main() {
    println(message = "╔══════════════════════════════╗")
    println(message = "║   Выберите алгоритм поиска   ║")
    println(message = "╠══════════════════════════════╣")
    println(message = "║  d - поиск в глубину  (DFS)  ║")
    println(message = "║  b - поиск в ширину   (BFS)  ║")
    println(message = "║  h - эвристика        (A*)   ║")
    println(message = "╚══════════════════════════════╝")
    print(message = "Ваш выбор [d/b/h]: ")

    val validChoices = setOf("d", "b", "h")
    var choice: String
    do {
        choice = readLine()?.trim()?.lowercase() ?: ""
        if (choice !in validChoices) {
            println(message = "Ошибка: неизвестная команда '$choice'. Введите d, b или h.")
            print(message = "Ваш выбор [d/b/h]: ")
        }
    } while (choice !in validChoices)

    val algorithmName: String
    val search: (CubeState, List<List<Int>>, Int, Int) -> CubeState?

    when (choice) {
        "b" -> {
            algorithmName = "BFS - поиск в ширину"
            val useCase = BreadthFirstSearchUseCase()
            search = { state, grid, tx, ty -> useCase(state, grid, tx, ty) }
        }
        "h" -> {
            algorithmName = "A* - эвристический поиск"
            val useCase = HeuristicSearchUseCase()
            search = { state, grid, tx, ty -> useCase(state, grid, tx, ty) }
        }
        "d" -> {
            algorithmName = "DFS - поиск в глубину"
            val useCase = DepthFirstSearchUseCase()
            search = { state, grid, tx, ty -> useCase(state, grid, tx, ty) }
        }
        else -> {
            println("")
            return
        }
    }

    val initialState = CubeState(
        x = START_X_COORD,
        y = START_Y_COORD,
        redFace = CubeFace.TOP,
        parent = null,
        action = null
    )

    println(message = "\nЗапущен алгоритм: $algorithmName")
    println(message = "Идёт поиск решения...")

    val finalState: CubeState? = search(
        initialState,
        GAME_GRID,
        TARGET_X_COORD,
        TARGET_Y_COORD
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