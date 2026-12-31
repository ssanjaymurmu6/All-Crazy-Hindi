package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.cloud.CloudPaymentRequestDoc
import com.example.data.cloud.CloudUserProfileDoc
import com.example.data.cloud.CloudWatchHistoryDoc
import com.example.data.model.AdminHistoryEntry
import com.example.data.model.BillingCycle
import com.example.data.model.MembershipTier
import com.example.data.model.PaymentRequestStatus
import com.example.data.model.formatMembershipExpiry
import com.example.data.model.membershipDaysRemaining
import com.example.ui.components.tierColor
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CinemaAmber
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.LockedRose
import com.example.ui.theme.MoonlightSilver
import com.example.ui.theme.OffWhite
import com.example.ui.theme.OnAmber
import com.example.ui.theme.RaisedGraphite
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class AdminHistoryFilter(val label: String) {
    ALL("All"),
    PAYMENTS("Payments"),
    USERS("Users"),
    CATALOG("Catalog"),
    LOGINS("Logins")
}

@Composable
fun AdminHistoryHeaderCard(
    entries: List<AdminHistoryEntry>,
    onClearLocal: () -> Unit,
    selectedFilter: AdminHistoryFilter,
    onSelectFilter: (AdminHistoryFilter) -> Unit
) {
    val cloudCount = remember(entries) { entries.count { it.syncedToCloud } }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(
            color = ElevatedSlate,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(0.75.dp, CardBorder),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_history_summary_card")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Surface(
                        color = CinemaAmber.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            tint = CinemaAmber,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Admin Activity History",
                            style = MaterialTheme.typography.titleMedium,
                            color = OffWhite,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${entries.size} total · $cloudCount synced live to cloud",
                            style = MaterialTheme.typography.bodySmall,
                            color = MoonlightSilver
                        )
                    }
                }
                if (entries.any { !it.syncedToCloud }) {
                    TextButton(
                        onClick = onClearLocal,
                        modifier = Modifier.testTag("admin_history_clear_local_btn")
                    ) {
                        Text("Clear Local", color = LockedRose)
                    }
                }
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(AdminHistoryFilter.entries, key = { it.name }) { filter ->
                FilterChip(
                    selected = selectedFilter == filter,
                    onClick = { onSelectFilter(filter) },
                    label = { Text(filter.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = ElevatedSlate,
                        labelColor = MoonlightSilver,
                        selectedContainerColor = CinemaAmber.copy(alpha = 0.22f),
                        selectedLabelColor = CinemaAmber
                    ),
                    modifier = Modifier.testTag("admin_history_filter_${filter.name.lowercase()}")
                )
            }
        }
    }
}

@Composable
fun AdminHistoryRowCard(entry: AdminHistoryEntry) {
    val (icon, tint) = when {
        entry.actionType.startsWith("PAYMENT") -> Icons.Rounded.AccountBalanceWallet to EmeraldSuccess
        entry.actionType.startsWith("VIDEO") || entry.actionType.startsWith("EPISODE") ||
            entry.actionType.startsWith("CATALOG") -> Icons.Rounded.Movie to CinemaAmber
        entry.actionType.startsWith("MEMBERSHIP") || entry.actionType.startsWith("USER") ->
            Icons.Rounded.Person to EmeraldSuccess
        else -> Icons.Rounded.AdminPanelSettings to CinemaAmber
    }
    val dateLabel = remember(entry.createdAt) {
        SimpleDateFormat("dd MMM · h:mm a", Locale.getDefault()).format(Date(entry.createdAt))
    }

    Surface(
        color = ElevatedSlate,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(0.75.dp, CardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            modifier = Modifier.padding(14.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.16f))
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = entry.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = OffWhite,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Surface(
                        color = if (entry.syncedToCloud) EmeraldSuccess.copy(alpha = 0.18f) else RaisedGraphite,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            if (entry.syncedToCloud) {
                                Icon(
                                    imageVector = Icons.Rounded.CloudDone,
                                    contentDescription = "Synced live",
                                    tint = EmeraldSuccess,
                                    modifier = Modifier.size(11.dp)
                                )
                            }
                            Text(
                                text = if (entry.syncedToCloud) "LIVE" else "LOCAL",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (entry.syncedToCloud) EmeraldSuccess else MoonlightSilver,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                if (entry.details.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = entry.details,
                        style = MaterialTheme.typography.bodySmall,
                        color = MoonlightSilver,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = buildString {
                        append(dateLabel)
                        if (entry.targetUserEmail.isNotBlank()) {
                            append(" · ")
                            append(entry.targetUserEmail)
                        }
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MoonlightSilver.copy(alpha = 0.8f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun CloudMemberCard(
    member: CloudUserProfileDoc,
    onEditMembership: () -> Unit,
    onViewHistory: () -> Unit
) {
    val tier = member.tier
    val daysLeft = remember(member.membershipExpiresAtMillis) {
        membershipDaysRemaining(member.membershipExpiresAtMillis)
    }
    val expiryLabel = remember(member.membershipExpiresAtMillis, tier) {
        when {
            tier == MembershipTier.FREE -> "Free plan (no expiry)"
            member.membershipExpiresAtMillis <= 0L -> "Active (no expiry set)"
            daysLeft <= 0 -> "EXPIRED on ${formatMembershipExpiry(member.membershipExpiresAtMillis)}"
            else -> "Expires ${formatMembershipExpiry(member.membershipExpiresAtMillis)} ($daysLeft d left)"
        }
    }
    val lastLoginLabel = remember(member.lastLoginAtMillis) {
        if (member.lastLoginAtMillis <= 0L) "Unknown"
        else SimpleDateFormat("dd MMM · h:mm a", Locale.getDefault()).format(Date(member.lastLoginAtMillis))
    }

    Surface(
        color = ElevatedSlate,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(0.75.dp, if (member.gmailVerified) EmeraldSuccess.copy(alpha = 0.45f) else CardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_cloud_member_${member.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(tierColor(tier).copy(alpha = 0.16f))
                ) {
                    Text(
                        text = member.displayName.take(2).uppercase().ifBlank { "MB" },
                        style = MaterialTheme.typography.labelLarge,
                        color = tierColor(tier),
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = member.displayName.ifBlank { "Member" },
                            style = MaterialTheme.typography.titleMedium,
                            color = OffWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (member.gmailVerified) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = "Verified Gmail",
                                tint = EmeraldSuccess,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Text(
                        text = member.email,
                        style = MaterialTheme.typography.bodySmall,
                        color = MoonlightSilver,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    color = tierColor(tier).copy(alpha = 0.18f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = tier.label.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = tierColor(tier),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            Surface(
                color = RaisedGraphite,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = if (member.isExpired) LockedRose else CinemaAmber,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = expiryLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (member.isExpired) LockedRose else OffWhite,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Text(
                        text = "Last login: $lastLoginLabel · ${if (member.gmailVerified) "Gmail Verified" else "Pending verify"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MoonlightSilver
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = onViewHistory,
                    border = BorderStroke(1.dp, CardBorder),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Rounded.History, contentDescription = null, tint = CinemaAmber, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("User History", color = OffWhite, maxLines = 1)
                }
                Button(
                    onClick = onEditMembership,
                    colors = ButtonDefaults.buttonColors(containerColor = CinemaAmber, contentColor = OnAmber),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Plan & Expiry", fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
        }
    }
}

@Composable
fun EditCloudMemberMembershipDialog(
    member: CloudUserProfileDoc,
    onSave: (tier: MembershipTier, cycle: BillingCycle, durationDays: Int) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTier by remember { mutableStateOf(member.tier) }
    var selectedCycle by remember { mutableStateOf(member.cycle) }
    var selectedDays by remember { mutableIntStateOf(if (member.cycle == BillingCycle.ANNUAL) 365 else 30) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ElevatedSlate,
        title = { Text("Membership & Expiry", color = OffWhite) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "${member.displayName} (${member.email})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MoonlightSilver
                )
                Text("Select Plan Tier", style = MaterialTheme.typography.labelMedium, color = MoonlightSilver)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MembershipTier.entries.forEach { tier ->
                        FilterChip(
                            selected = selectedTier == tier,
                            onClick = { selectedTier = tier },
                            label = { Text(tier.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = RaisedGraphite,
                                selectedContainerColor = tierColor(tier).copy(alpha = 0.22f),
                                selectedLabelColor = tierColor(tier)
                            )
                        )
                    }
                }
                if (selectedTier != MembershipTier.FREE) {
                    Text("Validity / Expiry Duration", style = MaterialTheme.typography.labelMedium, color = MoonlightSilver)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf(7 to "7 Days", 30 to "30 Days", 90 to "90 Days", 365 to "1 Year")) { (days, label) ->
                            FilterChip(
                                selected = selectedDays == days,
                                onClick = {
                                    selectedDays = days
                                    selectedCycle = if (days >= 180) BillingCycle.ANNUAL else BillingCycle.MONTHLY
                                },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = RaisedGraphite,
                                    selectedContainerColor = CinemaAmber.copy(alpha = 0.22f),
                                    selectedLabelColor = CinemaAmber
                                )
                            )
                        }
                    }
                    val previewExpiry = remember(selectedDays) {
                        formatMembershipExpiry(System.currentTimeMillis() + selectedDays.toLong() * 86_400_000L)
                    }
                    Text(
                        text = "New expiry date: $previewExpiry",
                        style = MaterialTheme.typography.bodySmall,
                        color = EmeraldSuccess,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(selectedTier, selectedCycle, selectedDays) }) {
                Text("Update Live", color = CinemaAmber, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MoonlightSilver)
            }
        }
    )
}

@Composable
fun UserWatchHistoryModal(
    member: CloudUserProfileDoc,
    loading: Boolean,
    history: List<CloudWatchHistoryDoc>,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ElevatedSlate,
        title = {
            Column {
                Text("${member.displayName}'s History", color = OffWhite)
                Text(member.email, style = MaterialTheme.typography.bodySmall, color = MoonlightSilver)
            }
        },
        text = {
            when {
                loading -> {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                    ) {
                        CircularProgressIndicator(color = CinemaAmber)
                    }
                }
                history.isEmpty() -> {
                    Text(
                        text = "No cloud watch history recorded for this member yet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MoonlightSilver
                    )
                }
                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 320.dp)
                    ) {
                        items(history, key = { it.id.ifBlank { it.videoId } }) { item ->
                            val pct = if (item.durationMs > 0L) {
                                ((item.positionMs.toFloat() / item.durationMs.toFloat()).coerceIn(0f, 1f))
                            } else 0f
                            val dateText = remember(item.lastWatchedAtMillis) {
                                if (item.lastWatchedAtMillis <= 0L) ""
                                else SimpleDateFormat("dd MMM · h:mm a", Locale.getDefault()).format(Date(item.lastWatchedAtMillis))
                            }
                            Surface(
                                color = RaisedGraphite,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(10.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.PlayCircleOutline,
                                            contentDescription = null,
                                            tint = if (item.completed) EmeraldSuccess else CinemaAmber,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = item.videoTitle.ifBlank { item.videoId },
                                            style = MaterialTheme.typography.labelLarge,
                                            color = OffWhite,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = if (item.completed) "Done" else "${(pct * 100).toInt()}%",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (item.completed) EmeraldSuccess else CinemaAmber,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { pct },
                                        color = if (item.completed) EmeraldSuccess else CinemaAmber,
                                        trackColor = CardBorder,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(4.dp)
                                            .clip(RoundedCornerShape(2.dp))
                                    )
                                    Text(
                                        text = listOfNotNull(
                                            item.genre.takeIf { it.isNotBlank() },
                                            dateText.takeIf { it.isNotBlank() }
                                        ).joinToString(" · "),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MoonlightSilver
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = CinemaAmber, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
fun CloudPaymentRequestCard(
    payment: CloudPaymentRequestDoc,
    onApprove: () -> Unit,
    onReject: () -> Unit,
    onDelete: () -> Unit
) {
    val status = PaymentRequestStatus.fromName(payment.status)
    val tier = MembershipTier.fromName(payment.requestedTier)
    val statusColor = when (status) {
        PaymentRequestStatus.PENDING -> CinemaAmber
        PaymentRequestStatus.APPROVED -> EmeraldSuccess
        PaymentRequestStatus.REJECTED -> LockedRose
    }
    val expiryText = remember(payment.membershipExpiresAtMillis, status) {
        if (status == PaymentRequestStatus.APPROVED && payment.membershipExpiresAtMillis > 0L) {
            "Expires ${formatMembershipExpiry(payment.membershipExpiresAtMillis)}"
        } else {
            null
        }
    }

    Surface(
        color = ElevatedSlate,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = if (status == PaymentRequestStatus.PENDING) 1.dp else 0.75.dp,
            color = if (status == PaymentRequestStatus.PENDING) CinemaAmber.copy(alpha = 0.75f) else EmeraldSuccess.copy(alpha = 0.35f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.CloudDone,
                            contentDescription = "Real-time cloud payment",
                            tint = EmeraldSuccess,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = payment.userName,
                            style = MaterialTheme.typography.titleMedium,
                            color = OffWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Surface(color = statusColor.copy(alpha = 0.18f), shape = RoundedCornerShape(6.dp)) {
                            Text(
                                text = status.label.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = statusColor,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = "${payment.userEmail} · Ref: ${payment.upiRefId}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MoonlightSilver,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete cloud payment", tint = MoonlightSilver)
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(
                        text = "${tier.label} · ${payment.billingCycle.lowercase().replaceFirstChar { it.uppercase() }}",
                        style = MaterialTheme.typography.labelLarge,
                        color = tierColor(tier)
                    )
                    if (expiryText != null) {
                        Text(text = expiryText, style = MaterialTheme.typography.labelSmall, color = EmeraldSuccess)
                    }
                }
                Text(
                    text = payment.amountDisplay,
                    style = MaterialTheme.typography.titleLarge,
                    color = OffWhite,
                    fontWeight = FontWeight.Bold
                )
            }
            if (status == PaymentRequestStatus.PENDING) {
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = onReject,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = null, tint = LockedRose, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Reject", color = LockedRose)
                    }
                    Button(
                        onClick = onApprove,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess, contentColor = OnAmber),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1.4f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Approve Live")
                    }
                }
            }
        }
    }
}
