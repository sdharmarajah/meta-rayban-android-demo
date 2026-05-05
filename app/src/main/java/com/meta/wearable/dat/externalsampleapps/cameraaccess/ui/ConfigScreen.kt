package com.meta.wearable.dat.externalsampleapps.cameraaccess.ui


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardOptions.Companion
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.meta.wearable.dat.externalsampleapps.cameraaccess.data.datastore.DemoSettings
import com.meta.wearable.dat.externalsampleapps.cameraaccess.viewmodels.ConfigViewModel
import com.meta.wearable.dat.externalsampleapps.cameraaccess.viewmodels.HealthTestResult
import com.meta.wearable.dat.externalsampleapps.cameraaccess.viewmodels.SaveResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfigScreen(
    navController: NavController,
    viewModel: ConfigViewModel = hiltViewModel()
) {
    val settings by viewModel.settings.collectAsState()
    val tempSettings by viewModel.settings.collectAsState()
    val testHealthResult by viewModel.testHealthResult.collectAsState()

    var showResetDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.clearHealthTestResult()
    }

    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Configuration",
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    // Reset to defaults button
                    IconButton(onClick = { showResetDialog = true }) {
                        Icon(Icons.Default.Restore, contentDescription = "Reset to Defaults")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        if (tempSettings == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Backend Configuration Section
                item {
                    ConfigSectionHeader(
                        title = "Backend Configuration",
                        icon = Icons.Default.Settings,
                        description = "Configure the backend server endpoints"
                    )
                }

                item {
                    ConfigTextField(
                        label = "Backend Base URL",
                        value = tempSettings!!.baseUrl,
                        onValueChange = { updated -> viewModel.updateSetting { it.copy(baseUrl = updated) } },
                        placeholder = "https://your-backend.com",
                        helperText = "The base URL of your backend server",
                        isUrl = true
                    )
                }
                /*
                                item {
                                    ConfigTextField(
                                        label = "Upload URL Path",
                                        value = tempSettings!!.uploadUrlPath,
                                        onValueChange = { updated ->
                                            viewModel.updateTempSetting {
                                                it.copy(
                                                    uploadUrlPath = updated
                                                )
                                            }
                                        },
                                        placeholder = "/api/mobile/upload-url",
                                        helperText = "Endpoint to request signed upload URL"
                                    )
                                }

                                item {
                                    ConfigTextField(
                                        label = "Capture Complete Path",
                                        value = tempSettings!!.captureCompletePath,
                                        onValueChange = { updated ->
                                            viewModel.updateTempSetting {
                                                it.copy(
                                                    captureCompletePath = updated
                                                )
                                            }
                                        },
                                        placeholder = "/api/mobile/capture-complete",
                                        helperText = "Endpoint to notify backend after upload"
                                    )
                                }

                                item {
                                    ConfigTextField(
                                        label = "Health Check Path",
                                        value = tempSettings!!.healthCheckPath,
                                        onValueChange = { updated ->
                                            viewModel.updateTempSetting {
                                                it.copy(
                                                    healthCheckPath = updated
                                                )
                                            }
                                        },
                                        placeholder = "/api/health",
                                        helperText = "Endpoint for health checks"
                                    )
                                }

                                item {
                                    ConfigTextField(
                                        label = "Status Path Template",
                                        value = tempSettings!!.statusPathTemplate,
                                        onValueChange = { newValue ->
                                            viewModel.updateTempSetting {
                                                it.copy(
                                                    statusPathTemplate = newValue
                                                )
                                            }
                                        },
                                        placeholder = "/api/demo/session/{sessionId}/status",
                                        helperText = "Template with {sessionId} placeholder",
                                        isMonospace = true
                                    )
                                }*/

                // Health Check Button
                item {
                    HealthCheckCard(
                        onTestHealth = { viewModel.testHealth() },
                        testResult = testHealthResult
                    )
                }

                // Demo Configuration Section
                item {
                    ConfigSectionHeader(
                        title = "Demo Configuration",
                        icon = Icons.Default.Settings,
                        description = "Configure demo-specific settings",
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                item {
                    ConfigTextField(
                        label = "Source Label",
                        value = tempSettings!!.sourceLabel,
                        onValueChange = { newValue ->
                            viewModel.updateSetting{
                                it.copy(
                                    sourceLabel = newValue
                                )
                            }
                        },
                        placeholder = "meta_rayban_wayfarer",
                        helperText = "Source identifier for the capture",
                        maxLines = 1
                    )
                }

                item {
                    ConfigTextField(
                        label = "Demo Label",
                        value = tempSettings!!.demoLabel,
                        onValueChange = { newValue ->
                            viewModel.updateSetting {
                                it.copy(
                                    demoLabel = newValue
                                )
                            }
                        },
                        placeholder = "RayBan Shopify Demo",
                        helperText = "Human-readable label shown in UI",
                        maxLines = 1
                    )
                }

                item {
                    ConfigTextField(
                        label = "Image Quality",
                        value = tempSettings!!.imageQuality.toString(),
                        onValueChange = { newValue ->
                            val imageQuality = newValue.toIntOrNull() ?: 0
                            viewModel.updateSetting {
                                it.copy(
                                    imageQuality = imageQuality.coerceIn(0,100)
                                )
                            }
                        },
                        placeholder = "80",
                        helperText = "Image Quality. e.g 0 to 100",
                        maxLines = 1,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }

                // Current Configuration Summary
                item {
                    ConfigSectionHeader(
                        title = "Current Configuration",
                        icon = Icons.Default.Info,
                        description = "Summary of active settings",
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                item {
                    ConfigSummaryCard(settings = settings)
                }

                // URL Preview
                item {
                    UrlPreviewCard(tempSettings = tempSettings!!)
                }

            }
        }
    }

    // Reset dialog
    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = {
                Text("Reset to Defaults", fontWeight = FontWeight.Bold)
            },
            text = {
                Text("Are you sure you want to reset all settings to their default values? This action cannot be undone.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.resetToDefaults()
                        showResetDialog = false
                    }
                ) {
                    Text("Reset", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

}

@Composable
fun ConfigSectionHeader(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text = title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Text(
            text = description,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 32.dp)
        )
        Divider(modifier = Modifier.padding(top = 8.dp))
    }
}

@Composable
fun ConfigTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    helperText: String,
    isUrl: Boolean = false,
    isMonospace: Boolean = false,
    maxLines: Int = 2,
    isSecret: Boolean = false,
    keyboardOptions: KeyboardOptions =  KeyboardOptions.Default
) {
    var isPasswordVisible by remember { mutableStateOf(!isSecret) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )

            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                keyboardOptions = keyboardOptions,
                placeholder = { Text(placeholder, fontSize = 13.sp) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                singleLine = maxLines == 1,
                maxLines = maxLines,
                textStyle = LocalTextStyle.current.copy(
                    fontFamily = if (isMonospace) androidx.compose.ui.text.font.FontFamily.Monospace else null,
                    fontSize = 13.sp
                ),
                visualTransformation = if (isSecret && !isPasswordVisible) PasswordVisualTransformation() else VisualTransformation.None,
                trailingIcon = {
                    if (isSecret) {
                        IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                            Icon(
                                if (isPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (isPasswordVisible) "Hide" else "Show"
                            )
                        }
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )

            Text(
                text = helperText,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (isUrl && value.isNotEmpty()) {
                val isValid = value.startsWith("http://") || value.startsWith("https://")
                if (!isValid) {
                    Text(
                        text = "⚠️ URL should start with http:// or https://",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
fun HealthCheckCard(
    onTestHealth: () -> Unit,
    testResult: HealthTestResult?
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Default.HealthAndSafety,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        text = "Backend Connection Test",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }

                Button(
                    onClick = onTestHealth,
                    modifier = Modifier.height(36.dp)
                ) {
                    Icon(
                        Icons.Default.PlayArrow,
                        contentDescription = "Test",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Test Health", fontSize = 12.sp)
                }
            }

            when (testResult) {
                is HealthTestResult.Testing -> {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    Text(
                        text = "Testing connection...",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }

                is HealthTestResult.Success -> {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF4CAF50),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = testResult.message,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                is HealthTestResult.Error -> {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.errorContainer
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Error,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = testResult.message,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }

                null -> {
                    Text(
                        text = "Click 'Test Health' to verify backend connectivity",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}

@Composable
fun ConfigSummaryCard(settings: DemoSettings?) {
    if (settings == null) return

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Active Configuration",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            SummaryRow(
                label = "Base URL",
                value = settings.baseUrl,
                maxLength = 40
            )
            SummaryRow(
                label = "Upload URL",
                value = settings.uploadUrlPath,
                maxLength = 30
            )
            SummaryRow(
                label = "Capture Complete",
                value = settings.captureCompletePath,
                maxLength = 30
            )
            SummaryRow(
                label = "Source",
                value = settings.sourceLabel,
                maxLength = 20
            )
            SummaryRow(
                label = "Demo Label",
                value = settings.demoLabel,
                maxLength = 25
            )
        }
    }
}

@Composable
fun SummaryRow(label: String, value: String, maxLength: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "$label:",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = if (value.length > maxLength) "${value.take(maxLength)}..." else value,
            fontSize = 12.sp,
            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun UrlPreviewCard(tempSettings: DemoSettings) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    Icons.Default.Link,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Text(
                    text = "Endpoint Preview",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }

            Divider()

            PreviewUrlRow(
                label = "Health Check:",
                url = tempSettings.getFullHealthCheckUrl(),
                tempSettings
            )
            PreviewUrlRow(
                label = "Upload URL:",
                url = tempSettings.getFullUploadUrl(),
                tempSettings
            )
            PreviewUrlRow(
                label = "Capture Complete:",
                url = tempSettings.getFullCaptureCompleteUrl(),
                tempSettings
            )
            PreviewUrlRow(
                label = "Session Status:",
                url = tempSettings.getSessionStatusUrl("demo_session_123"),
                tempSettings
            )
        }
    }
}

@Composable
fun PreviewUrlRow(label: String, url: String, tempSettings: DemoSettings) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.7f)
        )
        Text(
            text = url,
            fontSize = 10.sp,
            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
            color = MaterialTheme.colorScheme.onTertiaryContainer,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun TroubleshootingItem(issue: String, solution: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "•",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onErrorContainer
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = issue,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
            Text(
                text = solution,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.7f)
            )
        }
    }
}