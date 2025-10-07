package com.example.edgedetection.gl

import android.content.Context
import android.graphics.Bitmap
import android.opengl.GLES20
import android.opengl.GLUtils
import android.opengl.GLSurfaceView
import android.util.AttributeSet
import com.example.edgedetection.NativeBridge
import java.nio.ByteBuffer
import java.util.concurrent.atomic.AtomicBoolean
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

class GLRendererView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : GLSurfaceView(context, attrs) {

    private val rendererImpl = TextureRenderer()

    init {
        setEGLContextClientVersion(2)
        setRenderer(rendererImpl)
        renderMode = RENDERMODE_WHEN_DIRTY
    }

    fun submitFrame(bitmap: Bitmap) {
        rendererImpl.updateFrame(bitmap)
        requestRender()
    }

    fun setShowEdges(show: Boolean) {
        rendererImpl.showEdges.set(show)
        requestRender()
    }

    private class TextureRenderer : Renderer {
        private var textureId: Int = 0
        private var width: Int = 0
        private var height: Int = 0
        private var pendingBitmap: Bitmap? = null
        val showEdges = AtomicBoolean(true)

        override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
            GLES20.glClearColor(0f, 0f, 0f, 1f)
            val tex = IntArray(1)
            GLES20.glGenTextures(1, tex, 0)
            textureId = tex[0]
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId)
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR)
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR)
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE)
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE)
        }

        override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
            GLES20.glViewport(0, 0, width, height)
        }

        override fun onDrawFrame(gl: GL10?) {
            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT)

            val bmp = synchronized(this) { pendingBitmap } ?: return
            if (bmp.width != width || bmp.height != height) {
                width = bmp.width
                height = bmp.height
                GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId)
                GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bmp, 0)
            } else {
                val pixels = IntArray(bmp.width * bmp.height)
                bmp.getPixels(pixels, 0, bmp.width, 0, 0, bmp.width, bmp.height)
                val inputBytes = ByteBuffer.allocate(pixels.size * 4)
                for (p in pixels) {
                    inputBytes.put(((p shr 16) and 0xFF).toByte()) // R
                    inputBytes.put(((p shr 8) and 0xFF).toByte())  // G
                    inputBytes.put((p and 0xFF).toByte())          // B
                    inputBytes.put(((p ushr 24) and 0xFF).toByte()) // A
                }
                val mode = if (showEdges.get()) 1 else 0
                val output = NativeBridge.processEdges(inputBytes.array(), bmp.width, bmp.height, mode)
                val buf = ByteBuffer.wrap(output)
                GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId)
                GLES20.glTexImage2D(
                    GLES20.GL_TEXTURE_2D, 0, GLES20.GL_RGBA,
                    bmp.width, bmp.height, 0,
                    GLES20.GL_RGBA, GLES20.GL_UNSIGNED_BYTE, buf
                )
            }

            SimpleQuadRenderer.draw(textureId)
        }

        fun updateFrame(bitmap: Bitmap) {
            synchronized(this) {
                pendingBitmap?.recycle()
                pendingBitmap = bitmap.copy(Bitmap.Config.ARGB_8888, false)
            }
        }
    }
}

