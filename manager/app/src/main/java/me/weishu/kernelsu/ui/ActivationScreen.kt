package me.weishu.kernelsu.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import me.weishu.kernelsu.util.DeviceId
import me.weishu.kernelsu.util.LicenseManager

@Composable
fun ActivationGate(content: @Composable () -> Unit) {
    val context = LocalContext.current
    var activated by remember { mutableStateOf(LicenseManager.isActivated(context)) }
    var input by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    if (activated) {
        content()
        return
    }

    val deviceId = remember { DeviceId.get(context) }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Activation Required", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(24.dp))

        Text("Device ID", style = MaterialTheme.typography.labelMedium)
        Spacer(Modifier.height(4.dp))
        SelectionContainer {
            Text(deviceId, style = MaterialTheme.typography.bodyMedium)
        }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = {
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText("Device ID", deviceId))
                Toast.makeText(context, "Device ID copied", Toast.LENGTH_SHORT).show()
            }
        ) { Text("Copy Device ID") }

        Spacer(Modifier.height(24.dp))

        OutlinedTextField(
            value = input,
            onValueChange = { input = it; error = null },
            label = { Text("Activation Key") },
            modifier = Modifier.fillMaxWidth()
        )
        error?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = {
                when (val r = LicenseManager.verify(context, input)) {
                    is LicenseManager.Result.Valid -> activated = true
                    is LicenseManager.Result.Invalid -> error = r.reason
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = input.isNotBlank()
        ) { Text("Activate") }
    }
}
