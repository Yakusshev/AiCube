package model

import FACE_BOTTOM

data class CubeState(
    val x: Int,
    val y: Int,
    val redFace: String,
    val parent: CubeState?,
    val action: String?
) {

    fun isGoal(
        targetX: Int,
        targetY: Int
    ): Boolean {
        return this.x == targetX && this.y == targetY && this.redFace == FACE_BOTTOM
    }
}
