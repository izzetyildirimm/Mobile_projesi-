package com.example.mobile_project.features.home.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

enum class NotificationType {
    INFO, WARNING, ERROR
}

data class Notification(
    val id: String = "",
    val title: String,
    val message: String,
    val type: NotificationType = NotificationType.INFO,
    val durationMillis: Long = 4000
)

/**
 * Bildirim kartı - Kullanıcıya önemli mesajları göstermek için
 */
@Composable
fun NotificationCard(
    notification: Notification,
    onDismiss: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val backgroundColor = when (notification.type) {
        NotificationType.INFO -> MaterialTheme.colorScheme.primaryContainer
        NotificationType.WARNING -> MaterialTheme.colorScheme.errorContainer
        NotificationType.ERROR -> MaterialTheme.colorScheme.errorContainer
    }
    
    val icon: ImageVector = when (notification.type) {
        NotificationType.INFO -> Icons.Default.Info
        NotificationType.WARNING -> Icons.Default.Warning
        NotificationType.ERROR -> Icons.Default.Warning
    }
    
    val animatedBackgroundColor by animateColorAsState(targetValue = backgroundColor)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = CardDefaults.shape,
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(animatedBackgroundColor)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = when (notification.type) {
                    NotificationType.INFO -> MaterialTheme.colorScheme.primary
                    NotificationType.WARNING -> MaterialTheme.colorScheme.error
                    NotificationType.ERROR -> MaterialTheme.colorScheme.error
                }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.Top)
            ) {
                Text(
                    text = notification.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = notification.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .size(24.dp)
                    .align(Alignment.Top)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Kapat",
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }

    // Otomatik kapatma
    LaunchedEffect(notification.id) {
        delay(notification.durationMillis)
        onDismiss()
    }
}

/**
 * Bildirim yöneticisi - Sırasıyla bildirimleri göstermek için
 */
@Composable
fun NotificationStack(
    notifications: List<Notification>,
    onDismissNotification: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        notifications.take(3).forEach { notification ->
            NotificationCard(
                notification = notification,
                onDismiss = { onDismissNotification(notification.id) }
            )
        }
    }
}
