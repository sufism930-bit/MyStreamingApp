package com.myapp.streamingapp

import androidx.compose.ui.Alignment
import androidx.compose.foundation.background 
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun IntegrationRow(
    title: String,
        subtitle: String,
            onClick: () -> Unit
            ) {
                Row(
                        modifier = Modifier
                                    .fillMaxWidth()
                                                .clickable { onClick() }
                                                            .padding(vertical = 14.dp, horizontal = 4.dp),
                                                                    verticalAlignment = Alignment.CenterVertically
                                                                        ) {
                                                                                Box(
                                                                                            modifier = Modifier
                                                                                                            .size(44.dp)
                                                                                                                            .clip(RoundedCornerShape(12.dp))
                                                                                                                                            .background(MaterialTheme.colorScheme.secondaryContainer),
                                                                                                                                                        contentAlignment = Alignment.Center
                                                                                                                                                                ) {
                                                                                                                                                                            Text(title.take(1), fontWeight = FontWeight.Bold)
                                                                                                                                                                                    }
                                                                                                                                                                                            Spacer(modifier = Modifier.width(14.dp))
                                                                                                                                                                                                    Column {
                                                                                                                                                                                                                Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                                                                                                                                                                                                                            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                                                                                                                                                                                                    }
                                                                                                                                                                                                                                        }
                                                                                                                                                                                                                                        }