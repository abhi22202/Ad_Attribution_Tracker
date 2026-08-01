package com.example.eventtracker.ui.queue

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.eventtracker.data.model.EventStatus
import com.example.eventtracker.data.model.EventType
import com.example.eventtracker.ui.components.EventTypeAvatar
import com.example.eventtracker.ui.components.displayName
import com.example.eventtracker.ui.components.formatEventTime
import com.example.eventtracker.ui.theme.BrandPurple
import com.example.eventtracker.ui.theme.StatusProcessing
import com.example.eventtracker.ui.theme.StatusRetry
import com.example.eventtracker.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QueueScreen(
    viewModel: QueueViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showReportDialog by remember { mutableStateOf(false) }

    LaunchedEffect(state.snackbarMessage, showReportDialog) {
        val message = state.snackbarMessage ?: return@LaunchedEffect
        // Dialog draws above the Scaffold snackbar; wait until the card is closed.
        if (showReportDialog) return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.consumeSnackbar()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        // Parent shell already applied safeDrawing insets — avoid double padding.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = Color.Transparent,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showReportDialog = true },
                containerColor = BrandPurple,
                contentColor = Color.White,
            ) {
                Icon(Icons.Outlined.Add, contentDescription = "Report events")
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Event Queue",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = { /* Room Flow already live-updates */ }) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = "Refresh",
                        tint = TextSecondary,
                    )
                }
            }

            TabRow(
                selectedTabIndex = state.selectedTab.ordinal,
                containerColor = Color.Transparent,
                contentColor = BrandPurple,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[state.selectedTab.ordinal]),
                        color = BrandPurple,
                    )
                },
                divider = {},
            ) {
                Tab(
                    selected = state.selectedTab == QueueTab.IN_PROGRESS,
                    onClick = { viewModel.selectTab(QueueTab.IN_PROGRESS) },
                    text = {
                        Text(
                            "IN PROGRESS (${state.inProgress.size})",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                        )
                    },
                    selectedContentColor = BrandPurple,
                    unselectedContentColor = TextSecondary,
                )
                Tab(
                    selected = state.selectedTab == QueueTab.FAILED,
                    onClick = { viewModel.selectTab(QueueTab.FAILED) },
                    text = {
                        Text(
                            "FAILED / RETRYING (${state.failed.size})",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                        )
                    },
                    selectedContentColor = BrandPurple,
                    unselectedContentColor = TextSecondary,
                )
            }

            val items = when (state.selectedTab) {
                QueueTab.IN_PROGRESS -> state.inProgress
                QueueTab.FAILED -> state.failed
            }

            if (items.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 72.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (state.selectedTab == QueueTab.IN_PROGRESS) {
                            "Nothing in the queue yet.\nTap + to send a few events."
                        } else {
                            "No failed sends right now.\nEvents that fail the network mock show up here while they retry."
                        },
                        color = TextSecondary,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(top = 12.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    items(items, key = { it.id }) { event ->
                        QueueEventRow(event)
                    }
                }
            }
        }
    }

    if (showReportDialog) {
        ReportEventsDialog(
            isSubmitting = state.isSubmitting,
            onDismiss = { showReportDialog = false },
            onSubmitJson = {
                viewModel.submitJson(it)
                showReportDialog = false
            },
            onSubmitSample = {
                viewModel.submitSampleBatch()
                showReportDialog = false
            },
            onQuick = { type, onDone ->
                viewModel.submitQuick(type, onDone)
            },
        )
    }
}

@Composable
private fun QueueEventRow(event: QueueEventUi) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        EventTypeAvatar(type = event.type)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = event.type.displayName(),
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
            )
            Text(
                text = formatEventTime(event.timestamp),
                color = TextSecondary,
                fontSize = 12.sp,
            )
        }
        StatusChip(event)
    }
}

@Composable
private fun StatusChip(event: QueueEventUi) {
    val color = when (event.status) {
        EventStatus.PROCESSING, EventStatus.PENDING -> StatusProcessing
        EventStatus.FAILED -> StatusRetry
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = event.statusLabel,
            color = color,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
        )
        Spacer(Modifier.width(6.dp))
        when (event.status) {
            EventStatus.PROCESSING -> {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = color,
                )
            }
            EventStatus.PENDING -> {
                Icon(Icons.Outlined.Sync, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
            }
            EventStatus.FAILED -> {
                Icon(Icons.Outlined.Replay, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun ReportEventsDialog(
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmitJson: (String) -> Unit,
    onSubmitSample: () -> Unit,
    onQuick: (EventType, onDone: (String) -> Unit) -> Unit,
) {
    var json by remember { mutableStateOf(QueueViewModel.SAMPLE_JSON) }
    var feedback by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Report events") },
        text = {
            Column {
                Text(
                    text = "Add one or more events as JSON. We attach a timestamp and session id when they enter the queue.",
                    color = TextSecondary,
                    fontSize = 13.sp,
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = json,
                    onValueChange = { json = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    shape = RoundedCornerShape(12.dp),
                )
                Spacer(Modifier.height(12.dp))
                Text("Quick add", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        QuickAddButton(
                            label = "Install",
                            modifier = Modifier.weight(1f),
                            onClick = {
                                onQuick(EventType.INSTALL) { feedback = it }
                            },
                        )
                        QuickAddButton(
                            label = "Visit",
                            modifier = Modifier.weight(1f),
                            onClick = {
                                onQuick(EventType.VISIT) { feedback = it }
                            },
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        QuickAddButton(
                            label = "Add to cart",
                            modifier = Modifier.weight(1f),
                            onClick = {
                                onQuick(EventType.ADD_TO_CART) { feedback = it }
                            },
                        )
                        QuickAddButton(
                            label = "Purchase",
                            modifier = Modifier.weight(1f),
                            onClick = {
                                onQuick(EventType.PURCHASE) { feedback = it }
                            },
                        )
                    }
                }
                feedback?.let { message ->
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = message,
                        color = BrandPurple,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmitJson(json) },
                enabled = !isSubmitting,
            ) {
                Text("Submit JSON")
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onSubmitSample, enabled = !isSubmitting) {
                    Text("Sample batch")
                }
                TextButton(onClick = onDismiss) {
                    Text("Close")
                }
            }
        },
    )
}

@Composable
private fun QuickAddButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            maxLines = 1,
        )
    }
}
