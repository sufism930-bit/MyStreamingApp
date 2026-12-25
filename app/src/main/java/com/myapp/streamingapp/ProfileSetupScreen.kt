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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.FilterChip
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ProfileSetupScreen(
    onSave: (language: String, name: String, avatar: String) -> Unit
) {
    var language by remember { mutableStateOf("English") }
    var profileName by remember { mutableStateOf("My Profile") }
    var avatar by remember { mutableStateOf("🎬") }
    val avatars = listOf("🎬", "🍿", "🚀", "🌟")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF090A0F))
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Set up your SMflix",
            color = Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Choose your app language and create your profile.",
            color = Color(0xFFB8BAC4),
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(28.dp))
        Text("APP LANGUAGE", color = Color(0xFFE50914), fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf("English", "Hindi").forEach { option ->
                FilterChip(
                    selected = language == option,
                    onClick = { language = option },
                    label = { Text(if (option == "Hindi") "हिन्दी" else "English") }
                )
            }
        }
        Spacer(Modifier.height(24.dp))
        Text("PROFILE NAME", color = Color(0xFFE50914), fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = profileName,
            onValueChange = { profileName = it.take(24) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("Your profile name") },
            shape = RoundedCornerShape(12.dp)
        )
        Spacer(Modifier.height(24.dp))
        Text("CHOOSE AN AVATAR", color = Color(0xFFE50914), fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            avatars.forEach { option ->
                FilterChip(
                    selected = avatar == option,
                    onClick = { avatar = option },
                    label = { Text(option, fontSize = 22.sp) }
                )
            }
        }
        Spacer(Modifier.height(32.dp))
        Button(
            onClick = {
                val safeName = profileName.trim().ifBlank { "My Profile" }
                onSave(language, safeName, avatar)
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE50914))
        ) {
            Text("Save & Continue", color = Color.White, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = "Your choices are saved on this device. More languages and profile options will be added later.",
            color = Color(0xFF858894),
            style = MaterialTheme.typography.bodySmall
        )
    }
}
