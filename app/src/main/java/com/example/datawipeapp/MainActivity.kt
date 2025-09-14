package com.example.datawipeapp

import android.app.Activity
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.*

class MainActivity : ComponentActivity() {

    private lateinit var logManager: LogManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        logManager = LogManager(this)

        setContent {
            DataWipeAppUI(logManager)
        }
    }
}

@Composable
fun DataWipeAppUI(logManager: LogManager) {
    val context = LocalContext.current
    val devicePolicyManager = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
    val compName = ComponentName(context, MyDeviceAdminReceiver::class.java)

    var logs by remember { mutableStateOf(logManager.loadLogs().toMutableStateList()) }
    var wiping by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf(0) }

    var showQuickDialog by remember { mutableStateOf(false) }
    var showMultiDialog by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {

        // Enable Admin
        Button(onClick = {
            val isAdminCurrent = devicePolicyManager.isAdminActive(compName)
            if (!isAdminCurrent) {
                val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN)
                intent.putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, compName)
                intent.putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, "Enable to allow data wipe.")
                (context as Activity).startActivityForResult(intent, 1)
            } else {
                Toast.makeText(context, "Admin already enabled", Toast.LENGTH_SHORT).show()
            }
        }) { Text("Enable Admin") }

        Spacer(modifier = Modifier.height(10.dp))

        // Disable Admin
        Button(onClick = {
            val isAdminCurrent = devicePolicyManager.isAdminActive(compName)
            if (isAdminCurrent) {
                devicePolicyManager.removeActiveAdmin(compName)
                logs.add("Admin disabled")
                logManager.saveLogs(logs)
                Toast.makeText(context, "Admin Disabled", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Admin is not enabled!", Toast.LENGTH_SHORT).show()
            }
        }) { Text("Disable Admin") }

        Spacer(modifier = Modifier.height(20.dp))

        // Quick Wipe
        Button(onClick = {
            if (devicePolicyManager.isAdminActive(compName)) showQuickDialog = true
            else Toast.makeText(context, "Enable Admin first!", Toast.LENGTH_SHORT).show()
        }, enabled = !wiping) { Text("Quick Wipe") }

        Spacer(modifier = Modifier.height(10.dp))

        // Multi-pass Wipe
        Button(onClick = {
            if (devicePolicyManager.isAdminActive(compName)) showMultiDialog = true
            else Toast.makeText(context, "Enable Admin first!", Toast.LENGTH_SHORT).show()
        }, enabled = !wiping) { Text("Multi-pass Wipe") }

        Spacer(modifier = Modifier.height(20.dp))

        // Progress Bar
        if (wiping) LinearProgressIndicator(progress = progress / 100f, modifier = Modifier.fillMaxWidth())

        Spacer(modifier = Modifier.height(20.dp))

        // Logs
        Text("Logs:")
        logs.forEach { Text(it) }

        // Quick Wipe Dialog
        if (showQuickDialog) {
            AlertDialog(
                onDismissRequest = { showQuickDialog = false },
                title = { Text("Confirm Quick Wipe") },
                text = { Text("Are you sure? This is simulation.") },
                confirmButton = {
                    Button(onClick = {
                        showQuickDialog = false
                        startWipe("Quick Wipe", logs, logManager, scope) { progress = it }
                    }) { Text("Confirm") }
                },
                dismissButton = {
                    Button(onClick = { showQuickDialog = false }) { Text("Cancel") }
                }
            )
        }

        // Multi-pass Wipe Dialog
        if (showMultiDialog) {
            AlertDialog(
                onDismissRequest = { showMultiDialog = false },
                title = { Text("Confirm Multi-pass Wipe") },
                text = { Text("Are you sure? This is simulation.") },
                confirmButton = {
                    Button(onClick = {
                        showMultiDialog = false
                        startWipe("Multi-pass Wipe", logs, logManager, scope, passes = 3) { progress = it }
                    }) { Text("Confirm") }
                },
                dismissButton = {
                    Button(onClick = { showMultiDialog = false }) { Text("Cancel") }
                }
            )
        }
    }
}

fun startWipe(
    name: String,
    logs: MutableList<String>,
    logManager: LogManager,
    scope: CoroutineScope,
    passes: Int = 1,
    onProgressUpdate: (Int) -> Unit
) {
    scope.launch {
        logs.clear()
        logManager.saveLogs(logs)
        Toast.makeText(logManager.context, "$name initiated (simulation)", Toast.LENGTH_LONG).show()

        for (pass in 1..passes) {
            logs.add("$name - Pass $pass started")
            logManager.saveLogs(logs)
            val steps = listOf(0, 25, 50, 75, 100)
            for (step in steps) {
                delay(500)
                onProgressUpdate(step)
                logs.add("$name - Pass $pass: $step% completed")
                logManager.saveLogs(logs)
            }
            logs.add("$name - Pass $pass completed")
            logManager.saveLogs(logs)
        }
        logs.add("$name simulation completed")
        logManager.saveLogs(logs)
    }
}
