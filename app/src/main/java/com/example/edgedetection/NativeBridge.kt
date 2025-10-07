package com.example.edgedetection

object NativeBridge {
    init {
        System.loadLibrary("edgelib")
    }

    external fun processEdges(inputRGBA: ByteArray, width: Int, height: Int, mode: Int): ByteArray
}

