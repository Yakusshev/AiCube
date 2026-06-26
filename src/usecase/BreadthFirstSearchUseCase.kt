package usecase

import engine.getNextPossibleStateList
import mapper.toCubePosition
import model.CubePosition
import model.CubeState

// Поиск в ширину (BFS) - использует очередь (FIFO)
// Гарантирует нахождение кратчайшего пути по количеству шагов
class BreadthFirstSearchUseCase : SearchUseCase {

    override operator fun invoke(
        startState: CubeState,
        grid: List<List<Int>>,
        targetX: Int,
        targetY: Int
    ): CubeState? {
        val queue: ArrayDeque<CubeState> = ArrayDeque()
        queue.addLast(element = startState)

        // Сет состояний, в которых куб уже был
        val closedSet: MutableSet<CubePosition> = mutableSetOf()

        while (queue.isNotEmpty()) {
            val current: CubeState = queue.removeFirst() // FIFO: берём из начала

            if (current.isGoal(targetX = targetX, targetY = targetY)) {
                return current
            }

            closedSet.add(element = current.toCubePosition())

            for (next in getNextPossibleStateList(state = current, grid = grid)) {
                if (!closedSet.contains(element = next.toCubePosition())) {
                    queue.addLast(element = next)
                }
            }
        }

        return null
    }
}
