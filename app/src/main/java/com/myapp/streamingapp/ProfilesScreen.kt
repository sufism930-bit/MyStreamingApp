package com.myapp.streamingapp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Avatars = listOf("🎬", "🍿", "🚀", "🌟", "🎮", "🐼", "🦊", "🐱")

@Composable
fun ProfilesScreen(
    profiles: List<SmflixProfile>,
    activeProfileId: String,
    onAdd: (SmflixProfile) -> Unit,
    onUpdate: (SmflixProfile) -> Unit,
    onDelete: (String) -> Unit,
    onSelect: (String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var avatar by remember { mutableStateOf("🎬") }
    var kids by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<SmflixProfile?>(null) }
    var deleting by remember { mutableStateOf<SmflixProfile?>(null) }

    Column(Modifier.fillMaxSize().background(Color(0xFF090A0F)).padding(16.dp)) {
        Text("Manage Profiles", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text("Profiles are saved on this device.", color = Color(0xFFB8BAC4))
        Spacer(Modifier.height(14.dp))
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(profiles, key = { it.id }) { profile ->
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF171922))) {
                    Column(Modifier.fillMaxWidth().padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(profile.avatar, fontSize = 30.sp)
                            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                                Text(profile.name, color = Color.White, fontWeight = FontWeight.Bold)
                                Text(if (profile.isKids) "Kids profile" else "Standard profile", color = Color.LightGray, fontSize = 12.sp)
                            }
                            if (profile.id == activeProfileId) Text("ACTIVE", color = Color(0xFFE50914), fontWeight = FontWeight.Bold)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(onClick = { onSelect(profile.id) }, enabled = profile.id != activeProfileId) { Text("Switch") }
                            OutlinedButton(onClick = { editing = profile }) { Text("Edit") }
                            OutlinedButton(onClick = { deleting = profile }, enabled = profiles.size > 1) { Text("Delete") }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Text("CREATE PROFILE", color = Color(0xFFE50914), fontWeight = FontWeight.Bold)
        OutlinedTextField(value = name, onValueChange = { name = it.take(24) }, modifier = Modifier.fillMaxWidth(), label = { Text("Profile name") }, singleLine = true)
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            Avatars.forEach { item -> FilterChip(selected = avatar == item, onClick = { avatar = item }, label = { Text(item) }) }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Kids profile", color = Color.White)
                Text("Marks this profile for a child audience.", color = Color.LightGray, fontSize = 11.sp)
            }
            Switch(checked = kids, onCheckedChange = { kids = it })
        }
        Button(
            onClick = {
                onAdd(SmflixProfile(name = name.trim(), avatar = avatar, isKids = kids))
                name = ""; avatar = "🎬"; kids = false
            },
            enabled = name.isNotBlank() && profiles.size < 6,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE50914))
        ) { Text(if (profiles.size < 6) "Add profile" else "Limit reached (6)") }
    }

    editing?.let { profile ->
        var editName by remember(profile.id) { mutableStateOf(profile.name) }
        var editAvatar by remember(profile.id) { mutableStateOf(profile.avatar) }
        var editKids by remember(profile.id) { mutableStateOf(profile.isKids) }
        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text("Edit profile") },
            text = {
                Column {
                    OutlinedTextField(value = editName, onValueChange = { editName = it.take(24) }, label = { Text("Name") })
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        Avatars.forEach { item -> FilterChip(selected = editAvatar == item, onClick = { editAvatar = item }, label = { Text(item) }) }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Kids profile", Modifier.weight(1f))
                        Switch(checked = editKids, onCheckedChange = { editKids = it })
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (editName.isNotBlank()) onUpdate(profile.copy(name = editName.trim(), avatar = editAvatar, isKids = editKids))
                    editing = null
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { editing = null }) { Text("Cancel") } }
        )
    }

    deleting?.let { profile ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("Delete " + profile.name + "?") },
            text = { Text("This profile will be removed. At least one profile must remain.") },
            confirmButton = { TextButton(onClick = { onDelete(profile.id); deleting = null }) { Text("Delete") } },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Cancel") } }
        )
    }
}
