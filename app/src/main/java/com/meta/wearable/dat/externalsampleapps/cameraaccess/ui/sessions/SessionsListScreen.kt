package com.meta.wearable.dat.externalsampleapps.cameraaccess.ui.sessions

import com.meta.wearable.dat.externalsampleapps.cameraaccess.data.database.entities.SessionEntity
import com.meta.wearable.dat.externalsampleapps.cameraaccess.viewmodels.SessionsViewModel

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionsListScreen(
    navController: NavController,
    viewModel: SessionsViewModel = hiltViewModel()
) {
    val sessions by viewModel.sessions.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val filterStatus by viewModel.filterStatus.collectAsState()

    var showDeleteDialog by remember { mutableStateOf(false) }
    var selectedSessionForDelete by remember { mutableStateOf<SessionEntity?>(null) }

    val scope = rememberCoroutineScope()

    // Status filter options
    val statusOptions = listOf(
        "all" to "All Sessions",
        "created" to "Created",
        "uploading" to "Uploading",
        "uploaded" to "Uploaded",
        "processing" to "Processing",
        "ready" to "Ready",
        "published" to "Published",
        "failed" to "Failed"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Sessions",
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {


                    // Delete all button
                    if (sessions.isNotEmpty()) {
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Delete All"
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                isLoading && sessions.isEmpty() -> {
                    LoadingScreen()
                }
                sessions.isEmpty() -> {
                    EmptySessionsScreen()
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Filter indicator
                    /*    if (filterStatus != null) {
                            item {
                                FilterChip(
                                    onClick = { viewModel.setFilterStatus(null) },
                                    label = {
                                        Text("Filter: ${statusOptions.find { it.first == filterStatus }?.second ?: filterStatus}")
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }*/

                        // Session items
                        items(sessions, key = { it.sessionId }) { session ->
                            SessionCard(
                                session = session,
                                onClick = {
                                    navController.navigate("session_detail/${session.sessionId}")
                                },
                                onDelete = {
                                    selectedSessionForDelete = session
                                    showDeleteDialog = true
                                },
                                statusColor = viewModel.getStatusColor(session.status).toInt(),
                                statusIcon = viewModel.getStatusIcon(session.status),
                                viewModel = viewModel
                            )
                        }
                    }
                }
            }
        }
    }

    // Delete confirmation dialog
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
                selectedSessionForDelete = null
            },
            title = {
                Text(
                    if (selectedSessionForDelete != null) "Delete Session" else "Delete All Sessions",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    if (selectedSessionForDelete != null) {
                        "Are you sure you want to delete session ${selectedSessionForDelete?.sessionId}? This action cannot be undone."
                    } else {
                        "Are you sure you want to delete all sessions? This action cannot be undone."
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            if (selectedSessionForDelete != null) {
                                viewModel.deleteSession(selectedSessionForDelete!!.sessionId)
                            } else {
                                viewModel.deleteAllSessions()
                            }
                            showDeleteDialog = false
                            selectedSessionForDelete = null
                        }
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    selectedSessionForDelete = null
                }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun SessionCard(
    viewModel: SessionsViewModel,
    session: SessionEntity,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    statusColor: Int,
    statusIcon: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header row with session ID and status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Status icon
                    Text(
                        text = statusIcon,
                        fontSize = 24.sp
                    )

                    // Session ID
                    Text(
                        text = session.sessionId.take(16),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Status chip
                Surface(
                    shape = CircleShape,
                    color = Color(statusColor).copy(alpha = 0.2f),
                    modifier = Modifier
                ) {
                    Text(
                        text = session.status.uppercase(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(statusColor),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Details
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Source and label
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.PhoneAndroid,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = session.source.take(20),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    session.demoLabel?.let { label ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Label,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = label.take(20),
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Timestamp
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Schedule,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = viewModel.formatTimestamp(session.createdAt),
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Error message if failed
                if (session.status == "failed" && session.processingError != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)
                    ) {
                        Row(
                            modifier = Modifier.padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Error,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = session.processingError.take(50),
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.error,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Delete button
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        Icons.Default.DeleteOutline,
                        contentDescription = "Delete",
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
fun LoadingScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(48.dp),
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Loading sessions...",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun EmptySessionsScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                Icons.Default.PhotoLibrary,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
            )
            Text(
                text = "No Sessions Yet",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Capture and upload images to see them here",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
