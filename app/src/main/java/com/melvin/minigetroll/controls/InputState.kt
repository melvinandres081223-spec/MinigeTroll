package com.melvin.minigetroll.controls

/**
 * Combined real-time 3-button input state from multi-touch controls and Bluetooth/USB gamepads.
 */
data class InputSnapshot(
    val moveLeft: Boolean = false,
    val moveRight: Boolean = false,
    val jumpHeld: Boolean = false,
    val jumpJustPressed: Boolean = false,
    val jumpJustReleased: Boolean = false
)

class InputTracker {
    var touchLeft = false
    var touchRight = false
    var touchJump = false

    var padDpadLeft = false
    var padDpadRight = false
    var padAxisX = 0f
    var padHatX = 0f
    var padJump = false

    private var prevJumpHeld = false

    fun consumeFrameSnapshot(): InputSnapshot {
        val left = touchLeft || padDpadLeft || padAxisX < -STICK_DEADZONE || padHatX < -0.5f
        val right = touchRight || padDpadRight || padAxisX > STICK_DEADZONE || padHatX > 0.5f
        val jumpNow = touchJump || padJump

        val snapshot = InputSnapshot(
            moveLeft = left,
            moveRight = right,
            jumpHeld = jumpNow,
            jumpJustPressed = jumpNow && !prevJumpHeld,
            jumpJustReleased = !jumpNow && prevJumpHeld
        )
        prevJumpHeld = jumpNow
        return snapshot
    }

    fun clearAll() {
        touchLeft = false
        touchRight = false
        touchJump = false
        padDpadLeft = false
        padDpadRight = false
        padAxisX = 0f
        padHatX = 0f
        padJump = false
        prevJumpHeld = false
    }

    companion object {
        private const val STICK_DEADZONE = 0.25f
    }
}
