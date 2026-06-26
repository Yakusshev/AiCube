package usecase

import engine.getNextPossibleStateList
import mapper.toCubePosition
import model.CubePosition
import model.CubeState

// Поиск в глубину (DFS) - использует стек (LIFO)
class DepthFirstSearchUseCase : SearchUseCase {

    override operator fun invoke(
        startState: CubeState,
        grid: List<List<Int>>,
        targetX: Int,
        targetY: Int
    ): CubeState? {
        val stack: ArrayDeque<CubeState> = ArrayDeque()
        stack.addLast(element = startState)

        // Сет состояний, в которых куб уже был
        val closedSet: MutableSet<CubePosition> = mutableSetOf()

        while (stack.isNotEmpty()) {
            val current: CubeState = stack.removeLast()

            if (current.isGoal(targetX = targetX, targetY = targetY)) {
                return current
            }

            closedSet.add(element = current.toCubePosition())

            for (next in getNextPossibleStateList(state = current, grid = grid)) {
                if (!closedSet.contains(element = next.toCubePosition())) {
                    stack.addLast(element = next)
                }
            }
        }

        return null
    }
}
