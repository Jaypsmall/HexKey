package com.jaylizapp.hexkey.engine

import android.graphics.Bitmap

object HexKeyEngine {
    init {
        System.loadLibrary("hexkey")
    }

    external fun setTargetHex(hexStr: String): Boolean
    external fun setShaderParams(
        tolerance: Float,
        goldBrightness: Float,
        outputMode: Int,
        effectMode: Int,
        effectEnabled: Boolean
    )
    external fun onTapSampleRgb(tapX: Int, tapY: Int, r: Int, g: Int, b: Int): String
    external fun processBitmapNative(bitmap: Bitmap)
}
