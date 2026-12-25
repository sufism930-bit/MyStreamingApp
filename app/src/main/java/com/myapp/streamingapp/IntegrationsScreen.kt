package com.myapp.streamingapp

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun IntegrationsScreen(onOpenTmdb: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Text("Integrations", style = MaterialTheme.typography.headlineMedium)
                    Spacer(modifier = Modifier.height(20.dp))

                            Surface(
                                        shape = RoundedCornerShape(16.dp),
                                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                                                modifier = Modifier.fillMaxWidth()
                                                                        ) {
                                                                                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                                                                                                    IntegrationRow(
                                                                                                                        title = "TMDB Enrichment",
                                                                                                                                            subtitle = "Movie & show metadata, posters",
                                                                                                                                                                onClick = onOpenTmdb
                                                                                                                                                                                )
                                                                                                                                                                                                HorizontalDivider()
                                                                                                                                                                                                                IntegrationRow(
                                                                                                                                                                                                                                    title = "MDBList Ratings",
                                                                                                                                                                                                                                                        subtitle = "External ratings provider",
                                                                                                                                                                                                                                                                            onClick = { /* baad me add karenge */ }
                                                                                                                                                                                                                                                                                            )
                                                                                                                                                                                                                                                                                                        }
                                                                                                                                                                                                                                                                                                                }
                                                                                                                                                                                                                                                                                                                    }
                                                                                                                                                                                                                                                                                                                    }