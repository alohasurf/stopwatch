package com.example.stopwatch

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@ExperimentalCoroutinesApi
class MainViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var viewModel: MainViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        viewModel = MainViewModel()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `test initial state`() {
        assertFalse(viewModel.isRunning.value)
        assertEquals(0L, viewModel.elapsedTime.value)
        assertEquals("00:00:00.00", viewModel.formattedTime.value)
        assertTrue(viewModel.splits.value.isEmpty())
        assertEquals(MainViewModel.ThemeMode.SYSTEM, viewModel.themeMode.value)
    }

    @Test
    fun `test updateFromService updates state correctly`() = runTest {
        // Simulate service update: timer is running and time has passed
        viewModel.updateFromService(isRunning = true, elapsedTime = 1234L)
        testDispatcher.scheduler.advanceUntilIdle() // Allow the flows to update

        assertTrue(viewModel.isRunning.value)
        assertEquals(1234L, viewModel.elapsedTime.value)
        assertEquals("00:00:01.23", viewModel.formattedTime.value)

        // Simulate service update: timer is paused
        viewModel.updateFromService(isRunning = false, elapsedTime = 5678L)
        testDispatcher.scheduler.advanceUntilIdle()

        assertFalse(viewModel.isRunning.value)
        assertEquals(5678L, viewModel.elapsedTime.value)
        assertEquals("00:00:05.67", viewModel.formattedTime.value)
    }

    @Test
    fun `test recordSplit adds split time correctly`() {
        // First, simulate the timer running
        viewModel.updateFromService(isRunning = true, elapsedTime = 1000L)

        // Record a split
        viewModel.recordSplit()
        assertEquals(1, viewModel.splits.value.size)
        assertEquals(1000L, viewModel.splits.value.first())

        // Simulate more time passing
        viewModel.updateFromService(isRunning = true, elapsedTime = 2500L)

        // Record another split
        viewModel.recordSplit()
        assertEquals(2, viewModel.splits.value.size)
        assertEquals(2500L, viewModel.splits.value.first()) // Newest is first
    }

    @Test
    fun `test resetSplits clears the splits list`() {
        // Add some splits
        viewModel.updateFromService(isRunning = true, elapsedTime = 1000L)
        viewModel.recordSplit()
        viewModel.updateFromService(isRunning = true, elapsedTime = 2000L)
        viewModel.recordSplit()
        assertFalse(viewModel.splits.value.isEmpty())

        // Reset
        viewModel.resetSplits()
        assertTrue(viewModel.splits.value.isEmpty())
    }

    @Test
    fun `test theme toggling cycles correctly`() {
        assertEquals(MainViewModel.ThemeMode.SYSTEM, viewModel.themeMode.value)
        viewModel.toggleTheme()
        assertEquals(MainViewModel.ThemeMode.LIGHT, viewModel.themeMode.value)
        viewModel.toggleTheme()
        assertEquals(MainViewModel.ThemeMode.DARK, viewModel.themeMode.value)
        viewModel.toggleTheme()
        assertEquals(MainViewModel.ThemeMode.SYSTEM, viewModel.themeMode.value)
    }
}