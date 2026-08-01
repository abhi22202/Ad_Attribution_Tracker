package com.example.eventtracker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.eventtracker.data.model.EventType
import com.example.eventtracker.ui.theme.AddToCartPurple
import com.example.eventtracker.ui.theme.InstallGreen
import com.example.eventtracker.ui.theme.PurchaseOrange
import com.example.eventtracker.ui.theme.VisitBlue
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun EventType.color(): Color = when (this) {
    EventType.INSTALL -> InstallGreen
    EventType.VISIT -> VisitBlue
    EventType.ADD_TO_CART -> AddToCartPurple
    EventType.PURCHASE -> PurchaseOrange
}

fun EventType.icon(): ImageVector = when (this) {
    EventType.INSTALL -> Icons.Outlined.Download
    EventType.VISIT -> Icons.Outlined.Visibility
    EventType.ADD_TO_CART -> Icons.Outlined.ShoppingCart
    EventType.PURCHASE -> Icons.Outlined.Payments
}

fun EventType.displayName(): String = when (this) {
    EventType.INSTALL -> "INSTALL"
    EventType.VISIT -> "VISIT"
    EventType.ADD_TO_CART -> "ADD_TO_CART"
    EventType.PURCHASE -> "PURCHASE"
}

fun formatEventTime(timestamp: Long): String {
    val formatter = SimpleDateFormat("hh:mm:ss a", Locale.getDefault())
    return formatter.format(Date(timestamp))
}

@Composable
fun EventTypeAvatar(
    type: EventType,
    size: Dp = 44.dp,
    iconSize: Dp = 22.dp,
) {
    Box(
        modifier = Modifier
            .size(size)
            .background(type.color().copy(alpha = 0.15f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = type.icon(),
            contentDescription = type.displayName(),
            tint = type.color(),
            modifier = Modifier.size(iconSize),
        )
    }
}
