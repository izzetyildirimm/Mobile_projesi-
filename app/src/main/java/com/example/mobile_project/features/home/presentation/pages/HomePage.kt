package com.example.mobile_project.features.home.presentation.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.mobile_project.core.permissions.RequestLocationPermission
import com.example.mobile_project.features.auth.domain.entities.UserRole
import com.example.mobile_project.features.auth.presentation.viewmodel.AuthViewModel
import com.example.mobile_project.features.home.presentation.components.NotificationStack
import com.example.mobile_project.features.home.presentation.components.NotificationType
import com.example.mobile_project.features.home.presentation.components.OsmMapCard
import com.example.mobile_project.features.reports.domain.entities.Report
import com.example.mobile_project.features.reports.presentation.viewmodel.ReportViewModel
import org.osmdroid.util.GeoPoint
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomePage(
    onNavigateToProfile: () -> Unit,
    onNavigateToUserManagement: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToCreateReport: () -> Unit,
    onNavigateToReportDetail: (String) -> Unit,
    onLogout: () -> Unit,
    authViewModel: AuthViewModel = hiltViewModel(),
    reportViewModel: ReportViewModel = hiltViewModel()
) {
    val authState by authViewModel.authState.collectAsState()
    val reportState by reportViewModel.reportState.collectAsState()
    val user = authState.currentUser

    var showMenu by remember { mutableStateOf(false) }
    var showLocationPermission by remember { mutableStateOf(true) }
    var selectedStatus by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("") }
    var showOnlyFollowing by remember { mutableStateOf(false) }

    LaunchedEffect(user) {
        user?.let {
            // Tüm kullanıcılar tüm ilanları görebilir
            reportViewModel.loadAllReports()

            reportViewModel.addNotification(
                "Hoş Geldiniz",
                "Kotlin uygulamasına geri hoş geldiniz!",
                NotificationType.INFO
            )
        }
    }

    if (showLocationPermission) {
        RequestLocationPermission(
            onPermissionGranted = { showLocationPermission = false },
            onPermissionDenied = { showLocationPermission = false }
        )
    }

    val gradient = Brush.verticalGradient(
        listOf(
            MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
            MaterialTheme.colorScheme.background
        )
    )

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Ana sayfa", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                        Text("${user?.displayName.orEmpty()}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToNotifications) { Icon(Icons.Default.Notifications, contentDescription = "Bildirimler") }
                    IconButton(onClick = { showMenu = true }) { Icon(Icons.Default.MoreVert, contentDescription = "Menü") }
                    DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                        DropdownMenuItem(
                            text = { Text("Profil") },
                            onClick = {
                                showMenu = false
                                onNavigateToProfile()
                            },
                            leadingIcon = { Icon(Icons.Default.Person, null) }
                        )
                        if (user?.role == UserRole.ADMIN) {
                            DropdownMenuItem(
                                text = { Text("Kullanıcı Yönetimi") },
                                onClick = {
                                    showMenu = false
                                    onNavigateToUserManagement()
                                },
                                leadingIcon = { Icon(Icons.Default.People, null) }
                            )
                        }
                        DropdownMenuItem(
                            text = { Text("Çıkış yap") },
                            onClick = {
                                showMenu = false
                                authViewModel.logout(onLogout)
                            },
                            leadingIcon = { Icon(Icons.Default.ExitToApp, null) }
                        )
                    }
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNavigateToCreateReport,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Yeni Rapor") }
            )
        },
        containerColor = Color.Transparent
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(gradient)
                .padding(padding),
            contentPadding = PaddingValues(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                NotificationStack(
                    notifications = reportState.notifications,
                    onDismissNotification = { reportViewModel.dismissNotification(it) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            item {
                HomeHeroCard(
                    userName = user?.displayName ?: "",
                    role = user?.role,
                    onNewReport = onNavigateToCreateReport,
                    onNotifications = onNavigateToNotifications,
                    onProfile = onNavigateToProfile,
                    onManageUsers = onNavigateToUserManagement.takeIf { user?.role == UserRole.ADMIN }
                )
            }

            item {
                StatRow(
                    total = reportState.reports.size,
                    open = reportState.reports.count { it.status == "open" },
                    resolved = reportState.reports.count { it.status == "resolved" }
                )
            }

            item {
                val reportLocations = reportState.reports
                    .filter { it.location != null }
                    .filter { report ->
                        (selectedStatus.isEmpty() || report.status == selectedStatus) &&
                        (selectedCategory.isEmpty() || report.type == selectedCategory) &&
                        (!showOnlyFollowing || (report.followers.isNotEmpty() && report.followers.contains(user?.id ?: "")))
                    }
                    .map { report ->
                        val geoPoint = GeoPoint(
                            report.location!!.latitude,
                            report.location!!.longitude
                        )
                        report.title to geoPoint
                    }

                OsmMapCard(
                    reportLocations = reportLocations,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                FilterSection(
                    selectedStatus = selectedStatus,
                    onStatusChanged = { selectedStatus = it },
                    selectedCategory = selectedCategory,
                    onCategoryChanged = { selectedCategory = it },
                    showOnlyFollowing = showOnlyFollowing,
                    onShowOnlyFollowingChanged = { showOnlyFollowing = it },
                    currentUserId = user?.id ?: ""
                )
            }

            item {
                SectionHeader(title = "Raporlar", subtitle = "Son hareketleri incele")
            }

            when {
                reportState.error != null -> {
                    item {
                        ErrorCard(
                            message = reportState.error ?: "Bilinmeyen hata",
                            onRetry = {
                                reportViewModel.loadAllReports()
                            }
                        )
                    }
                }

                reportState.isLoading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 200.dp),
                            contentAlignment = Alignment.Center
                        ) { CircularProgressIndicator() }
                    }
                }

                reportState.reports.isEmpty() -> {
                    item { EmptyStateCard() }
                }

                else -> {
                    val filteredReports = reportState.reports.filter { report ->
                        (selectedStatus.isEmpty() || report.status == selectedStatus) &&
                        (selectedCategory.isEmpty() || report.type == selectedCategory) &&
                        (!showOnlyFollowing || (report.followers.isNotEmpty() && report.followers.contains(user?.id ?: "")))
                    }

                    if (filteredReports.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "Seçili filtrelere uygun rapor bulunamadı",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        items(filteredReports, key = { it.id }) { report ->
                            ReportCard(
                                report = report,
                                onClick = { onNavigateToReportDetail(report.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeHeroCard(
    userName: String,
    role: UserRole?,
    onNewReport: () -> Unit,
    onNotifications: () -> Unit,
    onProfile: () -> Unit,
    onManageUsers: (() -> Unit)?
) {
    val gradient = Brush.horizontalGradient(
        listOf(
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.secondary
        )
    )

    Card(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
    ) {
        Column(
            modifier = Modifier
                .background(gradient)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Merhaba, $userName", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.SemiBold)
            Text(
                text = if (role == UserRole.ADMIN) "Yönetici paneline erişimin var" else "Raporlarını takip etmeye buradan devam et",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ElevatedButton(onClick = onNewReport) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Yeni rapor")
                }
                ElevatedButton(onClick = onNotifications) {
                    Icon(Icons.Default.Notifications, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Bildirimler")
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TextButton(onClick = onProfile) {
                    Icon(Icons.Default.Person, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("Profil")
                }
                if (onManageUsers != null) {
                    TextButton(onClick = onManageUsers) {
                        Icon(Icons.Default.People, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("Kullanıcılar")
                    }
                }
            }
        }
    }
}

@Composable
private fun StatRow(total: Int, open: Int, resolved: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StatCard(
            title = "Toplam",
            value = total.toString(),
            icon = Icons.Default.Description,
            accentColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f)
        )
        StatCard(
            title = "Bekleyen",
            value = open.toString(),
            icon = Icons.Default.HourglassEmpty,
            accentColor = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.weight(1f)
        )
        StatCard(
            title = "Çözülen",
            value = resolved.toString(),
            icon = Icons.Default.TaskAlt,
            accentColor = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(accentColor.copy(alpha = 0.15f), shape = CardDefaults.shape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accentColor)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportCard(
    report: Report,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = report.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = report.areaTag.ifEmpty { "Genel" },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusPill(status = report.status)
            }

            Text(
                text = report.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                            .format(report.createdAt.toDate()),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Sorumlu: ${report.userEmail.ifEmpty { "Belirtilmedi" }}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    Icons.Default.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StatusPill(status: String) {
    val (label, color) = when (status) {
        "open" -> "Açık" to MaterialTheme.colorScheme.primary
        "reviewing" -> "İncelemede" to MaterialTheme.colorScheme.secondary
        "resolved" -> "Çözüldü" to MaterialTheme.colorScheme.tertiary
        else -> status to MaterialTheme.colorScheme.onSurfaceVariant
    }

    AssistChip(
        onClick = {},
        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
        colors = AssistChipDefaults.assistChipColors(
            containerColor = color.copy(alpha = 0.12f),
            labelColor = color
        )
    )
}

@Composable
private fun SectionHeader(title: String, subtitle: String? = null) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
        Text(text = title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        if (!subtitle.isNullOrEmpty()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ErrorCard(message: String, onRetry: () -> Unit) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Error, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                Text(
                    text = "Hata oluştu",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            ElevatedButton(onClick = onRetry) {
                Text("Yeniden dene")
            }
        }
    }
}

@Composable
private fun EmptyStateCard() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 200.dp)
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Description,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Henüz rapor yok",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = "Yeni bir rapor oluşturup ilerleyişi takip edin.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilterSection(
    selectedStatus: String,
    onStatusChanged: (String) -> Unit,
    selectedCategory: String,
    onCategoryChanged: (String) -> Unit,
    showOnlyFollowing: Boolean,
    onShowOnlyFollowingChanged: (Boolean) -> Unit,
    currentUserId: String
) {
    var expanded by remember { mutableStateOf(false) }
    
    val statuses = listOf("", "open", "resolved", "in_progress")
    val statusLabels = mapOf(
        "" to "Tüm Durumlar",
        "open" to "Açık",
        "resolved" to "Çözümlü",
        "in_progress" to "Devam Ediyor"
    )
    
    val categories = listOf("", "security", "maintenance", "lost", "found")
    val categoryLabels = mapOf(
        "" to "Tüm Türler",
        "security" to "Güvenlik",
        "maintenance" to "Bakım",
        "lost" to "Kayıp",
        "found" to "Bulunmuş"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            // Header - always visible
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Filtreler",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                IconButton(
                    onClick = { expanded = !expanded },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        if (expanded) Icons.Default.ArrowForward else Icons.Default.ArrowForward,
                        contentDescription = if (expanded) "Kapat" else "Aç",
                        modifier = Modifier.rotate(if (expanded) 90f else 0f)
                    )
                }
            }

            // Content - shown when expanded
            if (expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Takip Ettiklerim
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Takip Ettiklerim",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Switch(
                            checked = showOnlyFollowing,
                            onCheckedChange = onShowOnlyFollowingChanged
                        )
                    }

                    // Status filters
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "Durum",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            statuses.forEach { status ->
                                FilterChip(
                                    onClick = { onStatusChanged(status) },
                                    label = { Text(statusLabels[status] ?: status) },
                                    selected = selectedStatus == status,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    // Category filters
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "Türü",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            categories.forEach { category ->
                                FilterChip(
                                    onClick = { onCategoryChanged(category) },
                                    label = { Text(categoryLabels[category] ?: category) },
                                    selected = selectedCategory == category,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                }
            }
        }
    }
}
