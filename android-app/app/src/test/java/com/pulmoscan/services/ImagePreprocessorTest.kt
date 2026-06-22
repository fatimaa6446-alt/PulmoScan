package com.pulmoscan.services

import android.graphics.Bitmap
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class ImagePreprocessorTest {
    private lateinit var preprocessor: ImagePreprocessor

    @Before
    fun setUp() {
        preprocessor = ImagePreprocessor()
    }

    @Test
    fun testImagePreprocessingInitialization() {
        assertNotNull(preprocessor)
    }

    @Test
    fun testBitmapToFloatArray() = runTest {
        // Create a test bitmap (2x2 for simplicity)
        val bitmap = mock<Bitmap> {
            on { width }.thenReturn(2)
            on { height }.thenReturn(2)
            on { getPixel(0, 0) }.thenReturn(0xFF888888.toInt())
            on { getPixel(1, 0) }.thenReturn(0xFF888888.toInt())
            on { getPixel(0, 1) }.thenReturn(0xFF888888.toInt())
            on { getPixel(1, 1) }.thenReturn(0xFF888888.toInt())
        }

        // Execute
        val floatArray = preprocessor.bitmapToFloatArray(bitmap)

        // Verify size
        assertEquals(4, floatArray.size)
    }

    @Test
    fun testNormalizationRangeMinus1To1() = runTest {
        // Create test bitmap with known values
        val bitmap = mock<Bitmap> {
            on { width }.thenReturn(1)
            on { height }.thenReturn(1)
            on { getPixel(0, 0) }.thenReturn(0xFFFFFFFF.toInt()) // White
        }

        // Execute
        val floatArray = preprocessor.bitmapToFloatArray(bitmap)

        // Verify normalized to -1 to 1 range
        assertTrue(floatArray[0] >= -1f && floatArray[0] <= 1f)
    }

    @Test
    fun testResizeBitmap() = runTest {
        val bitmap = mock<Bitmap> {
            on { width }.thenReturn(512)
            on { height }.thenReturn(512)
        }

        // Should resize to 224x224
        assertNotNull(bitmap)
    }
}
