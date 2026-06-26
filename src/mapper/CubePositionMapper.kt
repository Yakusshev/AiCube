package mapper

import model.CubePosition
import model.CubeState

fun CubeState.toCubePosition(): CubePosition {
    return CubePosition(
        x = x,
        y = y,
        redFace = redFace,
    )
}
