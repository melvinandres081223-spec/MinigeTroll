package com.melvin.minigetroll.controls

/**
 * Combined real-time input state from multi-touch buttons and physical Bluetooth/USB gamepads.
 */
data class InputSnapshot(
    val moveLeft: Boolean = false,
    val moveRight: Boolean = false,
    val jumpHeld: Boolean = false,
    val jumpJustPressed: Boolean = false,
    val jumpJustReleased: Boolean = false,
    val shootHeld: Boolean = false,
    val shootJustPressed: Boolean = false
)

class InputTracker {
    var touchLeft = false
    var touchRight = false
    var touchJump = false
    var touchShoot = false

    var padDpadLeft = false
    var padDpadRight = false
    var padAxisX = 0f
    var padHatX = 0f
    var padJump = false
    var padShoot = false

    private var prevJumpHeld = false
    private var prevShootHeld = false

    fun consumeFrameSnapshot(): InputSnapshot {
        val left = touchLeft || padDpadLeft || padAxisX < -STICK_DEADZONE || padHatX < -0.5f
        val right = touchRight || padDpadRight || padAxisX > STICK_DEADZONE || padHatX > 0.5f
        val jumpNow = touchJump || padJump
        val shootNow = touchShoot || padShoot

        val snapshot = InputSnapshot(
            moveLeft = left,
            moveRight = right,
            jumpHeld = jumpNow,
            jumpJustPressed = jumpNow && !prevJumpHeld,
            jumpJustReleased = !jumpNow && prevJumpHeld,
            shootHeld = shootNow,
            shootJustPressed = shootNow && !prevShootHeld
        )
        prevJumpHeld = jumpNow
        prevShootHeld = shootNow
        return snapshot
    }

    fun clearAll() {
        touchLeft = false
        touchRight = false
        touchJump = false
        touchShoot = false
        padDpadLeft = false
        padDpadRight = false
        padAxisX = 0f
        padHatX = 0f
        padJump = false
        padShoot = false
        prevJumpHeld = false
        prevShootHeld = false
    }

    companion object {
        private const val STICK_DEADZONE = 0.25f
    }
}
