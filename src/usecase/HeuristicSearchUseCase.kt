package usecase

import engine.getNextPossibleStateList
import mapper.toCubePosition
import model.CubePosition
import model.CubeState
import java.util.PriorityQueue
import kotlin.math.abs

// Эвристический поиск A* (f = g + h)
// g(n) — количество шагов от старта
// h(n) — Манхэттенское расстояние до цели
// Гарантирует оптимальный путь при допустимой эвристике
class HeuristicSearchUseCase {

    // Манхэттенское расстояние от текущей позиции до цели
    private fun heuristic(
        state: CubeState,
        targetX: Int,
        targetY: Int
    ): Int = abs(state.x - targetX) + abs(state.y - targetY)

    // Глубина узла = количество шагов от старта
    private fun depth(state: CubeState): Int {
        var count = 0
        var node: CubeState? = state.parent
        while (node != null) {
            count++
            node = node.parent
        }
        return count
    }

    operator fun invoke(
        startState: CubeState,
        grid: List<List<Int>>,
        targetX: Int,
        targetY: Int
    ): CubeState? {
        // Приоритетная очередь: меньший f-score — выше приоритет
        val openSet: PriorityQueue<Pair<Int, CubeState>> =
            PriorityQueue(compareBy { it.first })

        openSet.add(Pair(0, startState))

        // Сет состояний, в которых куб уже был
        val closedSet: MutableSet<CubePosition> = mutableSetOf()

        while (openSet.isNotEmpty()) {
            val (_, current) = openSet.poll()

            if (current.isGoal(targetX = targetX, targetY = targetY)) {
                return current
            }

            // Пропускаем уже обработанные состояния
            if (closedSet.contains(element = current.toCubePosition())) continue
            closedSet.add(element = current.toCubePosition())

            for (next in getNextPossibleStateList(state = current, grid = grid)) {
                if (!closedSet.contains(element = next.toCubePosition())) {
                    val g: Int = depth(state = next)
                    val h: Int =
                        heuristic(state = next, targetX = targetX, targetY = targetY)
                    openSet.add(Pair(g + h, next))
                }
            }
        }

        return null
    }
}
