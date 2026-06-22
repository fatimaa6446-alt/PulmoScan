package com.pulmoscan.ui.viewmodels

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.*
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.mockito.kotlin.verify
import org.mockito.kotlin.times
import android.graphics.Bitmap

@ExperimentalCoroutinesApi
class ScanViewModelTest {
    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var viewModel: ScanViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        viewModel = ScanViewModel()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun testInitialScanState() {
        val uiState = viewModel.uiState.value

        assertNull(uiState.selectedImage)
        assertNull(uiState.scanResult)
        assertFalse(uiState.isProcessing)
        assertFalse(uiState.isModelInitialized)
    }

    @Test
    fun testSetSelectedImage() = runTest {
        // Create mock bitmap
        val mockBitmap = mock<Bitmap>()

        // Execute
        viewModel.setSelectedImage(mockBitmap)

        // Verify
        assertEquals(mockBitmap, viewModel.uiState.value.selectedImage)
    }

    @Test
    fun testResetScan() = runTest {
        // First set an image
        val mockBitmap = mock<Bitmap>()
        viewModel.setSelectedImage(mockBitmap)
        assertEquals(mockBitmap, viewModel.uiState.value.selectedImage)

        // Execute reset
        viewModel.resetScan()

        // Verify reset
        assertNull(viewModel.uiState.value.selectedImage)
        assertNull(viewModel.uiState.value.scanResult)
    }

    @Test
    fun testGetRiskLevel() {
        // Test different confidence levels
        val riskLevel = viewModel.getRiskLevel()
        assertTrue(riskLevel in listOf("Low", "Medium", "High"))
    }

    @Test
    fun testGetClinicalNotes() {
        val notes = viewModel.getClinicalNotes()
        assertTrue(notes.isNotEmpty())
    }

    @Test
    fun testScanStateTransitions() = runTest {
        val uiState = viewModel.uiState.value

        // Initial state
        assertFalse(uiState.isProcessing)

        // After setting image
        val mockBitmap = mock<Bitmap>()
        viewModel.setSelectedImage(mockBitmap)
        
        // State should show image is selected
        assertNotNull(viewModel.uiState.value.selectedImage)
    }

    @Test
    fun testErrorHandling() = runTest {
        val initialError = viewModel.uiState.value.error
        assertNull(initialError)
    }
}
