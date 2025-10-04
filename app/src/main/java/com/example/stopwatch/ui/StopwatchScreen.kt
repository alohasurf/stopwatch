package com.example.stopwatch.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.stopwatch.MainViewModel
import com.example.stopwatch.ui.theme.StopwatchTheme
import com.example.stopwatch.utils.formatTime

@Composable
fun StopwatchScreen(
    viewModel: MainViewModel,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onReset: () -> Unit,
    onSplit: () -> Unit
) {
    val isRunning by viewModel.isRunning.collectAsState()
    val formattedTime by viewModel.formattedTime.collectAsState()
    val splits by viewModel.splits.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Theme Toggle Button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            IconButton(
                onClick = { viewModel.toggleTheme() },
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                Icon(Icons.Default.Brightness4, contentDescription = "Toggle Theme")
            }
        }

        // 2. Timer Display
        Text(
            text = formattedTime,
            style = MaterialTheme.typography.displayLarge,
            modifier = Modifier.padding(vertical = 50.dp)
        )

        // 3. Control Buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Start/Pause Button (Left)
            FilledIconButton(
                onClick = { if (isRunning) onPause() else onStart() },
                modifier = Modifier.size(80.dp)
            ) {
                Icon(
                    imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (isRunning) "Pause" else "Start",
                    modifier = Modifier.size(40.dp)
                )
            }

            // Split/Reset Button (Right)
            FilledIconButton(
                onClick = { if (isRunning) onSplit() else onReset() },
                enabled = isRunning || splits.isNotEmpty(),
                modifier = Modifier.size(80.dp)
            ) {
                Icon(
                    imageVector = if (isRunning) Icons.Default.Flag else Icons.Default.Refresh,
                    contentDescription = if (isRunning) "Split" else "Reset",
                    modifier = Modifier.size(40.dp)
                )
            }
        }

        // 4. Splits List
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 32.dp),
            contentPadding = PaddingValues(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            itemsIndexed(splits) { index, splitTime ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "🏁 ${splits.size - index}")
                    Text(text = formatTime(splitTime))
                }
            }
        }
    }
}

// Preview needs a dummy ViewModel and lambdas
@Preview(showBackground = true)
@Composable
fun StopwatchScreenPreview() {
    StopwatchTheme {
        StopwatchScreen(
            viewModel = MainViewModel(),
            onStart = {},
            onPause = {},
            onReset = {},
            onSplit = {}
        )
    }
}