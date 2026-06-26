package model

import model.CubeFace

data class CubeState(
    val x: Int,
    val y: Int,
    val redFace: CubeFace,
    val parent: CubeState?,
    val action: Direction?
) {

    fun isGoal(
        targetX: Int,
        targetY: Int
    ): Boolean {
        return this.x == targetX && this.y == targetY && this.redFace == CubeFace.BOTTOM
    }
}
