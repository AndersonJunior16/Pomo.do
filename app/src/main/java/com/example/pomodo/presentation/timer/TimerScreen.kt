package com.example.pomodo.presentation.timer

import android.Manifest
import android.content.Intent
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun TimerScreen(
    viewModel: TimerViewModel = viewModel()
) {
    val context = LocalContext.current
    val timeLeft by viewModel.timeLeft.collectAsState()
    val isRunning by viewModel.isRunning.collectAsState()
    val isStrictModeEnabled by viewModel.isStrictModeEnabled.collectAsState()


    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = {
            isGranted -> if (isGranted){
                println("Permissão de notificação concedida.")
            } else{
                println("Permissão negada.")
            }
        }
    )

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = viewModel.formatTime(timeLeft),
            style = MaterialTheme.typography.displayLarge
        )

        Spacer(modifier = Modifier.height(32.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(
                onClick = {
                    if (isRunning) {
                        viewModel.pauseTimer()

                        val intent = Intent(context, TimerService::class.java).apply {
                            action = TimerAction.STOP.name
                        }
                        context.stopService(intent)

                    }  else {
                        viewModel.startTimer()

                        val intent = Intent(context, TimerService::class.java).apply {
                            action = TimerAction.START.name
                        }
                        context.startForegroundService(intent)
                    }
                }

            ) {
                Text(text = if (isRunning) "Pausar" else "Iniciar foco")
            }
            Button(
                onClick = {
                    viewModel.resetTimer()

                    val intent = Intent(context, TimerService::class.java).apply {
                        action = TimerAction.STOP.name
                    }
                    context.stopService(intent)
                }
            ) {
                Text(text = "Reiniciar")
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Switch(checked = isStrictModeEnabled, onCheckedChange = {newValue ->
                viewModel.toggleStrictMode(newValue)}
            )
            Text(text = "Modo 100% foco")

        }
    }
}