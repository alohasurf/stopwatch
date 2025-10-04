package com.example.stopwatch

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.IBinder
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.example.stopwatch.ui.StopwatchScreen
import com.example.stopwatch.ui.theme.StopwatchTheme
import kotlinx.coroutines.flow.combine

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()
    private var stopwatchService: StopwatchService? = null
    private var isBound by mutableStateOf(false)

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(className: ComponentName, service: IBinder) {
            val binder = service as StopwatchService.StopwatchBinder
            stopwatchService = binder.getService()
            isBound = true
        }

        override fun onServiceDisconnected(arg0: ComponentName) {
            stopwatchService = null
            isBound = false
        }
    }

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val themeMode by viewModel.themeMode.collectAsState()
            val darkTheme = when (themeMode) {
                MainViewModel.ThemeMode.LIGHT -> false
                MainViewModel.ThemeMode.DARK -> true
                MainViewModel.ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }

            StopwatchTheme(darkTheme = darkTheme) {
                // Correctly collect combined state from the service
                LaunchedEffect(isBound) {
                    if (isBound) {
                        stopwatchService?.let { service ->
                            service.isRunning.combine(service.elapsedTime) { isRunning, time ->
                                Pair(isRunning, time)
                            }.collect { (isRunning, time) ->
                                viewModel.updateFromService(isRunning, time)
                            }
                        }
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    StopwatchScreen(
                        viewModel = viewModel,
                        onStart = { sendCommandToService(StopwatchService.ACTION_START) },
                        onPause = { sendCommandToService(StopwatchService.ACTION_PAUSE) },
                        onReset = {
                            sendCommandToService(StopwatchService.ACTION_RESET)
                            viewModel.resetSplits()
                        },
                        onSplit = { viewModel.recordSplit() }
                    )
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Intent(this, StopwatchService::class.java).also { intent ->
            bindService(intent, connection, Context.BIND_AUTO_CREATE)
        }
    }

    override fun onStop() {
        super.onStop()
        if (isBound) {
            unbindService(connection)
            isBound = false
        }
    }

    private fun sendCommandToService(action: String) {
        if (action == StopwatchService.ACTION_START &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        Intent(this, StopwatchService::class.java).also {
            it.action = action
            startService(it)
        }
    }
}