package com.example.eventtracker.ui.stats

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.eventtracker.data.model.EventType
import com.example.eventtracker.ui.components.EventTypeAvatar
import com.example.eventtracker.ui.components.color
import com.example.eventtracker.ui.components.displayName
import com.example.eventtracker.ui.theme.BrandPurple
import com.example.eventtracker.ui.theme.TextSecondary

@Composable
fun StatsScreen(
    viewModel: StatsViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Text(
            text = "Statistics",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SummaryCard(
                title = "Total Events Processed",
                value = state.totalProcessed.toString(),
                modifier = Modifier.weight(1f),
            )
            SummaryCard(
                title = "Total Visits (Unique Session)",
                value = state.uniqueVisits.toString(),
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            TypeCountCard(EventType.INSTALL, state.installCount, Modifier.weight(1f))
            TypeCountCard(EventType.VISIT, state.visitCount, Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            TypeCountCard(EventType.ADD_TO_CART, state.addToCartCount, Modifier.weight(1f))
            TypeCountCard(EventType.PURCHASE, state.purchaseCount, Modifier.weight(1f))
        }

        Spacer(Modifier.height(20.dp))
        Text(
            text = "Event Breakdown",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(12.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            Text("Event", Modifier.weight(1.4f), color = TextSecondary, fontSize = 12.sp)
            Text("Count", Modifier.weight(0.6f), color = TextSecondary, fontSize = 12.sp)
            Text("Percentage", Modifier.weight(0.8f), color = TextSecondary, fontSize = 12.sp)
        }
        Spacer(Modifier.height(8.dp))

        state.breakdown.forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1.4f),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(row.type.color(), CircleShape),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(row.type.displayName(), fontWeight = FontWeight.Medium, fontSize = 13.sp)
                }
                Text(
                    text = row.count.toString(),
                    modifier = Modifier.weight(0.6f),
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = String.format("%.2f%%", row.percentage),
                    modifier = Modifier.weight(0.8f),
                    color = TextSecondary,
                )
            }
        }

        Spacer(Modifier.height(24.dp))
        Text(
            text = "Successfully processed",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(8.dp))

        if (state.recentEvents.isEmpty()) {
            Text("No processed events yet.", color = TextSecondary)
        } else {
            state.recentEvents.take(30).forEach { event ->
                val type = EventType.fromRaw(event.type) ?: EventType.VISIT
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    EventTypeAvatar(type = type, size = 36.dp, iconSize = 18.dp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(type.displayName(), fontWeight = FontWeight.SemiBold)
                        Text(
                            text = "Session ${event.sessionId.take(8)}…",
                            color = TextSecondary,
                            fontSize = 11.sp,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(88.dp))
    }
}

@Composable
private fun SummaryCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, color = TextSecondary, fontSize = 12.sp, lineHeight = 16.sp)
            Spacer(Modifier.height(10.dp))
            Text(
                text = value,
                color = BrandPurple,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun TypeCountCard(
    type: EventType,
    count: Int,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            EventTypeAvatar(type = type, size = 36.dp, iconSize = 18.dp)
            Spacer(Modifier.height(10.dp))
            Text(type.displayName(), color = TextSecondary, fontSize = 12.sp)
            Text(
                text = count.toString(),
                color = type.color(),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
