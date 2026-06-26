package usecase

import model.CubeState

interface SearchUseCase {

    fun invoke(
        startState: CubeState,
        grid: List<List<Int>>,
        targetX: Int,
        targetY: Int
    ): CubeState?
}