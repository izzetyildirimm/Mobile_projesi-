package com.example.mobile_project.features.auth.presentation.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import android.util.Log
import com.example.mobile_project.features.auth.domain.entities.User
import com.example.mobile_project.features.auth.domain.entities.UserRole
import com.example.mobile_project.features.auth.presentation.viewmodel.AuthViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminManagementPage(
    onNavigateBack: () -> Unit,
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val authState by authViewModel.authState.collectAsState()
    val scope = rememberCoroutineScope()
    var users by remember { mutableStateOf<List<User>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var selectedUser by remember { mutableStateOf<User?>(null) }
    var showUserDialog by remember { mutableStateOf(false) }
    var dialogAction by remember { mutableStateOf<AdminAction?>(null) }

    val gradient = Brush.verticalGradient(
        listOf(
            MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
            MaterialTheme.colorScheme.background
        )
    )

    LaunchedEffect(Unit) {
        // Firestore'dan tüm kullanıcıları yükle
        scope.launch {
            try {
                val allUsers = authViewModel.getAllUsers()
                users = allUsers
                isLoading = false
                Log.d("AdminManagement", "Users loaded: ${users.size}")
            } catch (e: Exception) {
                Log.e("AdminManagement", "Error loading users", e)
                isLoading = false
            }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Admin Yönetimi", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Geri")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = Color.Transparent
    ) { padding ->
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(gradient)
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(gradient)
                    .padding(padding)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(users) { user ->
                        UserManagementCard(
                            user = user,
                            currentUserId = authState.currentUser?.id,
                            onBanClick = {
                                selectedUser = user
                                dialogAction = AdminAction.BAN
                                showUserDialog = true
                            },
                            onMakeAdminClick = {
                                selectedUser = user
                                dialogAction = AdminAction.MAKE_ADMIN
                                showUserDialog = true
                            },
                            onRemoveAdminClick = {
                                selectedUser = user
                                dialogAction = AdminAction.REMOVE_ADMIN
                                showUserDialog = true
                            },
                            onConfirmAction = { action ->
                                scope.launch {
                                    try {
                                        when (action) {
                                            AdminAction.BAN -> {
                                                authViewModel.banUser(user.id)
                                                users = users.map {
                                                    if (it.id == user.id) it.copy(isBanned = true) else it
                                                }
                                            }
                                            AdminAction.MAKE_ADMIN -> {
                                                authViewModel.setUserRole(user.id, UserRole.ADMIN)
                                                users = users.map {
                                                    if (it.id == user.id) it.copy(role = UserRole.ADMIN) else it
                                                }
                                            }
                                            AdminAction.REMOVE_ADMIN -> {
                                                authViewModel.setUserRole(user.id, UserRole.USER)
                                                users = users.map {
                                                    if (it.id == user.id) it.copy(role = UserRole.USER) else it
                                                }
                                            }
                                        }
                                        showUserDialog = false
                                    } catch (e: Exception) {
                                        // Error handling
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }

        // Confirmation Dialog
        if (showUserDialog && selectedUser != null) {
            AlertDialog(
                onDismissRequest = { showUserDialog = false },
                title = {
                    Text(
                        when (dialogAction) {
                            AdminAction.BAN -> "Kullanıcıyı Yasakla"
                            AdminAction.MAKE_ADMIN -> "Admin Yap"
                            AdminAction.REMOVE_ADMIN -> "Admin Olmaktan Çıkar"
                            else -> ""
                        }
                    )
                },
                text = {
                    Text(
                        when (dialogAction) {
                            AdminAction.BAN -> "${selectedUser!!.email} kullanıcısını yasaklamak istediğinizden emin misiniz?"
                            AdminAction.MAKE_ADMIN -> "${selectedUser!!.email} kullanıcısını admin yapacak mısınız?"
                            AdminAction.REMOVE_ADMIN -> "${selectedUser!!.email} kullanıcısının admin haklarını kaldıracak mısınız?"
                            else -> ""
                        }
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (selectedUser != null && dialogAction != null) {
                                scope.launch {
                                    try {
                                        when (dialogAction) {
                                            AdminAction.BAN -> {
                                                authViewModel.banUser(selectedUser!!.id)
                                                users = users.map {
                                                    if (it.id == selectedUser!!.id) it.copy(isBanned = true) else it
                                                }
                                            }
                                            AdminAction.MAKE_ADMIN -> {
                                                authViewModel.setUserRole(selectedUser!!.id, UserRole.ADMIN)
                                                users = users.map {
                                                    if (it.id == selectedUser!!.id) it.copy(role = UserRole.ADMIN) else it
                                                }
                                            }
                                            AdminAction.REMOVE_ADMIN -> {
                                                authViewModel.setUserRole(selectedUser!!.id, UserRole.USER)
                                                users = users.map {
                                                    if (it.id == selectedUser!!.id) it.copy(role = UserRole.USER) else it
                                                }
                                            }
                                            null -> {} // Should not happen
                                        }
                                        showUserDialog = false
                                    } catch (e: Exception) {
                                        Log.e("AdminManagement", "Action failed", e)
                                    }
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (dialogAction == AdminAction.BAN) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text(
                            when (dialogAction) {
                                AdminAction.BAN -> "Yasakla"
                                AdminAction.MAKE_ADMIN -> "Admin Yap"
                                AdminAction.REMOVE_ADMIN -> "Çıkar"
                                else -> "Onayla"
                            }
                        )
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showUserDialog = false }) {
                        Text("İptal")
                    }
                }
            )
        }
    }
}

@Composable
private fun UserManagementCard(
    user: User,
    currentUserId: String?,
    onBanClick: () -> Unit,
    onMakeAdminClick: () -> Unit,
    onRemoveAdminClick: () -> Unit,
    onConfirmAction: (AdminAction) -> Unit
) {
    val isCurrentUser = user.id == currentUserId

    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (user.isBanned) {
                MaterialTheme.colorScheme.errorContainer
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Başlık ve Durum
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        user.displayName.ifEmpty { "Adsız Kullanıcı" },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        user.email,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (isCurrentUser) {
                    AssistChip(
                        onClick = {},
                        label = { Text("Siz") },
                        leadingIcon = { Icon(Icons.Default.VerifiedUser, null) }
                    )
                }
            }

            // Roller ve Durum Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (user.role == UserRole.ADMIN) {
                    AssistChip(
                        onClick = {},
                        label = { Text("Admin") },
                        leadingIcon = { Icon(Icons.Default.Shield, null) }
                    )
                }
                if (user.isBanned) {
                    AssistChip(
                        onClick = {},
                        label = { Text("Yasaklı") },
                        leadingIcon = { Icon(Icons.Default.Block, null) },
                        colors = androidx.compose.material3.AssistChipDefaults.assistChipColors(
                            containerColor = MaterialTheme.colorScheme.error
                        )
                    )
                }
            }

            // İşlem Düğmeleri
            if (!isCurrentUser) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (!user.isBanned) {
                        OutlinedButton(
                            onClick = onBanClick,
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Icon(Icons.Default.Block, null, modifier = Modifier.width(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Yasakla", fontSize = MaterialTheme.typography.labelSmall.fontSize)
                        }
                    }

                    if (user.role == UserRole.USER) {
                        Button(
                            onClick = onMakeAdminClick,
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                        ) {
                            Icon(Icons.Default.Shield, null, modifier = Modifier.width(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Admin Yap", fontSize = MaterialTheme.typography.labelSmall.fontSize)
                        }
                    } else {
                        Button(
                            onClick = onRemoveAdminClick,
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer
                            )
                        ) {
                            Icon(Icons.Default.VerifiedUser, null, modifier = Modifier.width(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Admin Çıkar", fontSize = MaterialTheme.typography.labelSmall.fontSize)
                        }
                    }
                }
            }
        }
    }
}

enum class AdminAction {
    BAN,
    MAKE_ADMIN,
    REMOVE_ADMIN
}
