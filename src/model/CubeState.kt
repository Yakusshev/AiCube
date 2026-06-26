package model

import FACE_BOTTOM

data class CubeState(
    val x: Int,
    val y: Int,
    val redFace: String,
    val parent: CubeState?,
    val action: String?
) {
    fun getTuple(): Triple<Int, Int, String> {
        return Triple(
            first = this.x,
            second = this.y,
            third = this.redFace
        )
    }

    fun isGoal(
        targetX: Int,
        targetY: Int
    ): Boolean {
        return this.x == targetX && this.y == targetY && this.redFace == FACE_BOTTOM
    }
}