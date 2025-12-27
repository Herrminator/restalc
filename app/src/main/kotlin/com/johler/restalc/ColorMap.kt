package com.johler.restalc

import android.graphics.Color

/**
 * TODO: Properly define these as resources
 */
class ColorMap(nightMode: Boolean) {

    @JvmField
    var LIGHT_RED = 0xffbf0000.toInt()

    @JvmField
    val DARK_RED = 0xff7f0000.toInt()

    @JvmField
    val DARK_YELLOW = 0xff7f7f00.toInt()

    @JvmField
    val LIGHT_GREEN = 0xff00bf00.toInt()

    @JvmField
    val TRANSPARENT_PALE_BLUE = 0x80dfdfff.toInt()

    @JvmField
    val DARK_BLUE = 0xff00007f.toInt()

    // first, hide some publics to find the usage ;(
    @JvmField
    var TEXT = Color.BLACK

    @JvmField
    var DIM = Color.LTGRAY

    init {
        if (nightMode) {
            TEXT = Color.WHITE
            DIM = Color.DKGRAY
        }
    }

}