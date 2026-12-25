package com.myapp.streamingapp

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun IntegrationsScreen(
    onOpenTmdb: () -> Unit,
    onManageProfiles: () -> Unit,
    activeProfileName: String
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(20.dp))
        Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(horizontal = 16.dp)) {
                IntegrationRow("Profiles", "Active: $activeProfileName · Manage profiles", onManageProfiles)
                HorizontalDivider()
                IntegrationRow("TMDB Enrichment", "Movie & show metadata, posters", onOpenTmdb)
                HorizontalDivider()
                IntegrationRow("MDBList Ratings", "External ratings provider", { })
            }
        }
    }
}
