package com.myapp.streamingapp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AppLockScreen(onUnlock: () -> Unit) {
    val context = LocalContext.current
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    fun addDigit(digit: String) {
        if (pin.length >= 4) return
        val candidate = pin + digit
        if (candidate.length == 4) {
            if (SecureVault.verifyAppPin(context, candidate)) onUnlock()
            else { pin = ""; error = "Incorrect PIN or temporary lockout" }
        } else { pin = candidate; error = "" }
    }

    Column(
        Modifier.fillMaxSize().background(Color(0xFF050507)).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("SMflix", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Text("Enter your 4-digit app PIN", color = Color(0xFFB8B8C2), fontSize = 14.sp)
        Spacer(Modifier.height(24.dp))
        Text("● ".repeat(pin.length) + "○ ".repeat(4 - pin.length), color = Color.White, fontSize = 22.sp)
        Spacer(Modifier.height(10.dp))
        Text(error, color = Color(0xFFFF7373), fontSize = 12.sp)
        Spacer(Modifier.height(18.dp))
        listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9")).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { digit ->
                    OutlinedButton(
                        onClick = { addDigit(digit) },
                        modifier = Modifier.weight(1f).height(58.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                    ) { Text(digit, fontSize = 20.sp) }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = { pin = ""; error = "" }, modifier = Modifier.weight(1f).height(58.dp)) { Text("Clear") }
            Button(
                onClick = { addDigit("0") },
                modifier = Modifier.weight(1f).height(58.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) { Text("0", fontSize = 20.sp) }
            OutlinedButton(onClick = { pin = pin.dropLast(1); error = "" }, modifier = Modifier.weight(1f).height(58.dp)) { Text("⌫") }
        }
    }
}
