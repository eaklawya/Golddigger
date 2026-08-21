package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.*
import com.example.ui.theme.*

@Composable
fun FreeFireTournamentScreen(
    tournaments: List<FreeFireTournament>,
    userProfile: UserProfile,
    selectedModeFilter: FFTournamentMode,
    selectedStatusFilter: FFTournamentStatus?,
    onModeFilterSelected: (FFTournamentMode) -> Unit,
    onStatusFilterSelected: (FFTournamentStatus?) -> Unit,
    onRegisterClick: (String) -> Unit,
    onViewRoomCredentials: (String) -> Unit,
    onViewLeaderboard: (String) -> Unit,
    onHostTournamentClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val filteredTournaments = tournaments.filter { tourney ->
        val modeMatches = selectedModeFilter == FFTournamentMode.ALL || tourney.mode == selectedModeFilter
        val statusMatches = selectedStatusFilter == null || tourney.status == selectedStatusFilter
        modeMatches && statusMatches
    }

    var showRulesDialogForTourney by remember { mutableStateOf<FreeFireTournament?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("free_fire_tournament_screen"),
        contentPadding = PaddingValues(bottom = 90.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Header Banner
        item {
            FreeFireHeroBanner(
                totalPrizePool = tournaments.sumOf { it.prizePool },
                activeCount = tournaments.count { it.status == FFTournamentStatus.LIVE || it.status == FFTournamentStatus.REGISTERING },
                onHostClick = onHostTournamentClick
            )
        }

        // Mode Filter Chips
        item {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "TOURNAMENT MODES",
                    color = HighDensityTextMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(FFTournamentMode.values()) { mode ->
                        val isSelected = selectedModeFilter == mode
                        Surface(
                            color = if (isSelected) HighDensityPrimaryContainer else HighDensitySurfaceElevated,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) HighDensityPrimary else HighDensityBorder
                            ),
                            modifier = Modifier
                                .clickable { onModeFilterSelected(mode) }
                                .testTag("ff_filter_mode_${mode.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(text = mode.icon, fontSize = 14.sp)
                                Text(
                                    text = mode.displayName,
                                    color = if (isSelected) HighDensityOnPrimaryContainer else HighDensityTextPrimary,
                                    fontWeight = if (isSelected) FontWeight.Black else FontWeight.SemiBold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // Status Tabs Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val statusTabs = listOf(
                    null to "All (${tournaments.size})",
                    FFTournamentStatus.REGISTERING to "Open Entry",
                    FFTournamentStatus.LIVE to "Live 🔴",
                    FFTournamentStatus.UPCOMING to "Upcoming",
                    FFTournamentStatus.COMPLETED to "Results"
                )

                statusTabs.forEach { (status, label) ->
                    val isSelected = selectedStatusFilter == status
                    Surface(
                        color = if (isSelected) HighDensityTextPrimary else HighDensitySurface,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, if (isSelected) HighDensityTextPrimary else HighDensityBorder),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onStatusFilterSelected(status) }
                    ) {
                        Text(
                            text = label,
                            color = if (isSelected) Color.White else HighDensityTextSecondary,
                            fontSize = 10.sp,
                            fontWeight = if (isSelected) FontWeight.Black else FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(vertical = 7.dp)
                        )
                    }
                }
            }
        }

        // Tournaments List
        if (filteredTournaments.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 20.dp),
                    colors = CardDefaults.cardColors(containerColor = HighDensitySurface),
                    border = BorderStroke(1.dp, HighDensityBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SportsEsports,
                            contentDescription = null,
                            tint = HighDensityTextMuted,
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = "No Tournaments Found",
                            color = HighDensityTextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = "Try switching the tournament mode or status filter above.",
                            color = HighDensityTextSecondary,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(
                items = filteredTournaments,
                key = { it.id }
            ) { tourney ->
                FreeFireTournamentCard(
                    tournament = tourney,
                    onRegisterClick = { onRegisterClick(tourney.id) },
                    onViewRoomCredentials = { onViewRoomCredentials(tourney.id) },
                    onViewLeaderboard = { onViewLeaderboard(tourney.id) },
                    onViewRules = { showRulesDialogForTourney = tourney },
                    modifier = Modifier.padding(horizontal = 14.dp)
                )
            }
        }
    }

    // Rules Dialog
    showRulesDialogForTourney?.let { tourney ->
        FFRulesAndScoringDialog(
            tournament = tourney,
            onDismiss = { showRulesDialogForTourney = null }
        )
    }
}

/**
 * Striking Free Fire Esports Hero Header Banner
 */
@Composable
private fun FreeFireHeroBanner(
    totalPrizePool: Long,
    activeCount: Int,
    onHostClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, HighDensityPrimary.copy(alpha = 0.3f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(0xFF2C0B0E),
                            Color(0xFF4A151C),
                            Color(0xFF1E0A24)
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = LivePulseRed,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "🔥 ESPORTS ARENA",
                                color = Color.White,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Surface(
                            color = Color(0xFFFFB800).copy(alpha = 0.25f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "FREE FIRE MAX",
                                color = Color(0xFFFFD54F),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Surface(
                        color = Color.White.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "$activeCount Active Matches",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "FREE FIRE TOURNAMENTS",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = "Daily Solo, Duo, Squad & Clash Squad • Instant ₹ Wallet Payouts",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 11.sp
                    )
                }

                // Metric Strip + Host Scrim Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "TOTAL DAILY POOL",
                            color = Color.White.copy(alpha = 0.6f),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "₹${"%,d".format(totalPrizePool)}",
                            color = Color(0xFFFFD54F),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black
                        )
                    }

                    Button(
                        onClick = onHostClick,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFB800)),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("host_tournament_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Host Custom Scrim",
                            color = Color.Black,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }
    }
}

/**
 * Individual Free Fire Tournament Card with live slots, prizes, and responsive actions
 */
@Composable
fun FreeFireTournamentCard(
    tournament: FreeFireTournament,
    onRegisterClick: () -> Unit,
    onViewRoomCredentials: () -> Unit,
    onViewLeaderboard: () -> Unit,
    onViewRules: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isLive = tournament.status == FFTournamentStatus.LIVE
    val isFull = tournament.slotsFilled >= tournament.slotsTotal

    val infiniteTransition = rememberInfiniteTransition(label = "live_pulse")
    val liveAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = HighDensitySurface),
        border = BorderStroke(
            1.dp,
            if (tournament.isUserRegistered) HighDensityPrimary else HighDensityBorder
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("ff_tournament_card_${tournament.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Card Header: Map, Mode, Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = HighDensityPrimaryContainer,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "${tournament.mode.icon} ${tournament.mode.displayName}",
                            color = HighDensityOnPrimaryContainer,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }

                    Surface(
                        color = HighDensitySurfaceElevated,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, HighDensityBorder)
                    ) {
                        Text(
                            text = "🗺️ ${tournament.mapName}",
                            color = HighDensityTextSecondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }

                // Status Badge
                Surface(
                    color = when (tournament.status) {
                        FFTournamentStatus.LIVE -> LivePulseRed.copy(alpha = 0.15f)
                        FFTournamentStatus.REGISTERING -> ProfitGreen.copy(alpha = 0.15f)
                        FFTournamentStatus.UPCOMING -> HighDensityPrimaryContainer
                        FFTournamentStatus.COMPLETED -> HighDensitySurfaceElevated
                    },
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (isLive) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(LivePulseRed.copy(alpha = liveAlpha))
                            )
                        }
                        Text(
                            text = tournament.status.label,
                            color = when (tournament.status) {
                                FFTournamentStatus.LIVE -> LivePulseRed
                                FFTournamentStatus.REGISTERING -> ProfitGreen
                                FFTournamentStatus.UPCOMING -> HighDensityPrimary
                                FFTournamentStatus.COMPLETED -> HighDensityTextMuted
                            },
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }

            // Tournament Title & Subtitle
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = tournament.title,
                    color = HighDensityTextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = tournament.subtitle,
                    color = HighDensityTextSecondary,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Registered User Banner if registered
            if (tournament.isUserRegistered) {
                Surface(
                    color = ProfitGreen.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, ProfitGreen.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = ProfitGreen,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Registered: ${tournament.registeredPlayerName ?: "Player"} (UID: ${tournament.registeredPlayerUid ?: ""})",
                                color = ProfitGreen,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (tournament.roomId != null) {
                            Text(
                                text = "🔑 Room Ready",
                                color = HighDensityPrimary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }

            // Metric Matrix: Prize Pool, Entry Fee, Per Kill, Timing
            Surface(
                color = HighDensitySurfaceElevated,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, HighDensityBorder.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(horizontalAlignment = Alignment.Start) {
                        Text(
                            text = "PRIZE POOL",
                            color = HighDensityTextMuted,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "₹${"%,d".format(tournament.prizePool)}",
                            color = HighDensityPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "ENTRY FEE",
                            color = HighDensityTextMuted,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (tournament.entryFee == 0L) "FREE" else "₹${tournament.entryFee}",
                            color = if (tournament.entryFee == 0L) ProfitGreen else HighDensityTextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "PER KILL",
                            color = HighDensityTextMuted,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "₹${tournament.perKillBonus}",
                            color = Color(0xFFD97706),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "1ST PRIZE",
                            color = HighDensityTextMuted,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "₹${"%,d".format(tournament.firstPrize)}",
                            color = HighDensityTextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Slots Progress Bar
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Slots: ${tournament.slotsFilled}/${tournament.slotsTotal}",
                        color = HighDensityTextSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = tournament.startTimeText,
                        color = if (isLive) LivePulseRed else HighDensityTextMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                val progress = (tournament.slotsFilled.toFloat() / tournament.slotsTotal.toFloat()).coerceIn(0f, 1f)
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = if (isFull) LivePulseRed else HighDensityPrimary,
                    trackColor = HighDensityBorder
                )
            }

            HorizontalDivider(color = HighDensityBorder.copy(alpha = 0.5f))

            // Action Buttons Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Rules & Scoring Icon Button
                OutlinedButton(
                    onClick = onViewRules,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    border = BorderStroke(1.dp, HighDensityBorder)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = "Rules",
                        tint = HighDensityTextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                // If user is registered -> Room ID button
                if (tournament.isUserRegistered && tournament.roomId != null) {
                    Button(
                        onClick = onViewRoomCredentials,
                        colors = ButtonDefaults.buttonColors(containerColor = HighDensityPrimary),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("view_room_creds_${tournament.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Key,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "ROOM ID & PASSWORD",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                } else if (tournament.status == FFTournamentStatus.REGISTERING) {
                    // Registration Open
                    Button(
                        onClick = onRegisterClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (tournament.entryFee == 0L) ProfitGreen else HighDensityPrimary
                        ),
                        shape = RoundedCornerShape(8.dp),
                        enabled = !isFull,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("join_tournament_btn_${tournament.id}")
                    ) {
                        Text(
                            text = when {
                                isFull -> "SLOTS FULL"
                                tournament.entryFee == 0L -> "JOIN FREE (₹0)"
                                else -> "JOIN NOW (₹${tournament.entryFee})"
                            },
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }

                // Leaderboard / Results Button
                if (tournament.status == FFTournamentStatus.LIVE || tournament.status == FFTournamentStatus.COMPLETED || tournament.leaderboard.isNotEmpty()) {
                    OutlinedButton(
                        onClick = onViewLeaderboard,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        border = BorderStroke(1.dp, HighDensityPrimary.copy(alpha = 0.5f)),
                        modifier = Modifier.testTag("view_leaderboard_btn_${tournament.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = HighDensityPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (tournament.status == FFTournamentStatus.COMPLETED) "Winners" else "Standings",
                            color = HighDensityPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

/**
 * Free Fire Tournament Registration Dialog
 */
@Composable
fun FFRegisterDialog(
    tournament: FreeFireTournament,
    userBalance: Long,
    onDismiss: () -> Unit,
    onConfirm: (ign: String, uid: String, teamName: String?) -> Unit
) {
    var ignText by remember { mutableStateOf("") }
    var uidText by remember { mutableStateOf("") }
    var teamNameText by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = HighDensitySurface,
            border = BorderStroke(1.dp, HighDensityBorder),
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "TOURNAMENT ENTRY",
                            color = HighDensityPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = tournament.title,
                            color = HighDensityTextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(onClick = onDismiss, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = HighDensityTextSecondary)
                    }
                }

                // Fee Summary Card
                Surface(
                    color = HighDensitySurfaceElevated,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, HighDensityBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = "ENTRY FEE", color = HighDensityTextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = if (tournament.entryFee == 0L) "FREE (₹0)" else "₹${tournament.entryFee}",
                                color = if (tournament.entryFee == 0L) ProfitGreen else HighDensityTextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(text = "WALLET BALANCE", color = HighDensityTextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = "₹${"%,d".format(userBalance)}",
                                color = HighDensityPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }

                // Input: In-Game Name (IGN)
                OutlinedTextField(
                    value = ignText,
                    onValueChange = { ignText = it },
                    label = { Text("Free Fire In-Game Name (IGN)") },
                    placeholder = { Text("e.g. RB_Sniper99") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = HighDensityPrimary,
                        unfocusedBorderColor = HighDensityBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ff_input_ign")
                )

                // Input: In-Game UID
                OutlinedTextField(
                    value = uidText,
                    onValueChange = { if (it.all { char -> char.isDigit() }) uidText = it },
                    label = { Text("Free Fire UID (8-10 Digits)") },
                    placeholder = { Text("e.g. 784910283") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = HighDensityPrimary,
                        unfocusedBorderColor = HighDensityBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ff_input_uid")
                )

                // Input: Team Name (if Squad or Duo)
                if (tournament.mode == FFTournamentMode.SQUAD || tournament.mode == FFTournamentMode.DUO || tournament.mode == FFTournamentMode.CLASH_SQUAD) {
                    OutlinedTextField(
                        value = teamNameText,
                        onValueChange = { teamNameText = it },
                        label = { Text("Team / Squad Name") },
                        placeholder = { Text("e.g. Total Vipers Esports") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = HighDensityPrimary,
                            unfocusedBorderColor = HighDensityBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ff_input_team")
                    )
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage ?: "",
                        color = LivePulseRed,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Submit Button
                Button(
                    onClick = {
                        if (ignText.isBlank()) {
                            errorMessage = "Please enter your Free Fire In-Game Name."
                        } else if (uidText.length < 6) {
                            errorMessage = "Please enter a valid Free Fire numeric UID."
                        } else if (tournament.entryFee > 0 && userBalance < tournament.entryFee) {
                            errorMessage = "Insufficient wallet balance. Please deposit ₹${tournament.entryFee}."
                        } else {
                            onConfirm(ignText.trim(), uidText.trim(), teamNameText.trim().ifEmpty { null })
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (tournament.entryFee == 0L) ProfitGreen else HighDensityPrimary
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ff_confirm_register_btn")
                ) {
                    Text(
                        text = if (tournament.entryFee == 0L) "CONFIRM FREE ENTRY" else "PAY ₹${tournament.entryFee} & LOCK SLOT",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

/**
 * Free Fire Room Credentials Modal with 1-Tap Copy
 */
@Composable
fun FFRoomCredentialsDialog(
    tournament: FreeFireTournament,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var copiedItem by remember { mutableStateOf<String?>(null) }

    fun copyToClipboard(label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText(label, text)
        clipboard.setPrimaryClip(clip)
        copiedItem = "$label Copied!"
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = HighDensitySurface,
            border = BorderStroke(1.dp, HighDensityBorder),
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.VpnKey, contentDescription = null, tint = HighDensityPrimary)
                        Text(
                            text = "CUSTOM ROOM DETAILS",
                            color = HighDensityTextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black
                        )
                    }

                    IconButton(onClick = onDismiss, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = HighDensityTextSecondary)
                    }
                }

                Text(
                    text = tournament.title,
                    color = HighDensityTextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )

                // Room ID Tile
                Surface(
                    color = HighDensitySurfaceElevated,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, HighDensityBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = "CUSTOM ROOM ID", color = HighDensityTextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = tournament.roomId ?: "REVEAL_SOON",
                                color = HighDensityTextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black
                            )
                        }

                        IconButton(
                            onClick = { tournament.roomId?.let { copyToClipboard("Room ID", it) } },
                            modifier = Modifier.testTag("copy_room_id_btn")
                        ) {
                            Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy Room ID", tint = HighDensityPrimary)
                        }
                    }
                }

                // Room Password Tile
                Surface(
                    color = HighDensitySurfaceElevated,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, HighDensityBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = "ROOM PASSWORD", color = HighDensityTextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = tournament.roomPassword ?: "••••••••",
                                color = HighDensityTextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black
                            )
                        }

                        IconButton(
                            onClick = { tournament.roomPassword?.let { copyToClipboard("Password", it) } },
                            modifier = Modifier.testTag("copy_room_pass_btn")
                        ) {
                            Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy Password", tint = HighDensityPrimary)
                        }
                    }
                }

                if (copiedItem != null) {
                    Surface(
                        color = ProfitGreen.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "✓ $copiedItem",
                            color = ProfitGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Join instructions
                Surface(
                    color = Color(0xFFFFFBEB),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, Color(0xFFFDE68A))
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "📌 HOW TO JOIN IN FREE FIRE:",
                            color = Color(0xFF92400E),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = "1. Open Free Fire -> Mode Select -> Custom Rooms\n2. Search Room ID and enter Password\n3. Sit in your assigned slot 10 mins before match start",
                            color = Color(0xFF78350F),
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }
    }
}

/**
 * Free Fire Leaderboard & Winners Standings Modal
 */
@Composable
fun FFLeaderboardDialog(
    tournament: FreeFireTournament,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = HighDensitySurface,
            border = BorderStroke(1.dp, HighDensityBorder),
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = Color(0xFFFFB800))
                        Text(
                            text = "TOURNAMENT STANDINGS",
                            color = HighDensityTextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black
                        )
                    }

                    IconButton(onClick = onDismiss, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = HighDensityTextSecondary)
                    }
                }

                Text(
                    text = "${tournament.title} • ${tournament.mode.displayName}",
                    color = HighDensityTextSecondary,
                    fontSize = 11.sp
                )

                if (tournament.leaderboard.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Standings will be updated once the match begins!",
                            color = HighDensityTextMuted,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    // Table Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(HighDensitySurfaceElevated, RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "#", color = HighDensityTextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(24.dp))
                        Text(text = "TEAM / PLAYER", color = HighDensityTextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Text(text = "KILLS", color = HighDensityTextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(44.dp), textAlign = TextAlign.Center)
                        Text(text = "PTS", color = HighDensityTextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(36.dp), textAlign = TextAlign.Center)
                        Text(text = "PRIZE", color = HighDensityTextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(54.dp), textAlign = TextAlign.End)
                    }

                    // Table Rows
                    tournament.leaderboard.forEach { entry ->
                        val isFirst = entry.rank == 1
                        Surface(
                            color = if (entry.isUser) HighDensityPrimaryContainer else if (isFirst) Color(0xFFFFFBEB) else HighDensitySurface,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(
                                1.dp,
                                if (entry.isUser) HighDensityPrimary else if (isFirst) Color(0xFFFDE68A) else HighDensityBorder.copy(alpha = 0.5f)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isFirst) "👑" else "${entry.rank}",
                                    color = HighDensityTextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.width(24.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = entry.teamOrPlayerName,
                                        color = if (entry.isUser) HighDensityOnPrimaryContainer else HighDensityTextPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "UID: ${entry.playerUid} • [${entry.guildTag}]",
                                        color = HighDensityTextMuted,
                                        fontSize = 9.sp
                                    )
                                }
                                Text(
                                    text = "${entry.kills}",
                                    color = HighDensityTextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.width(44.dp),
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "${entry.totalPoints}",
                                    color = HighDensityPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.width(36.dp),
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = if (entry.prizeWon > 0) "₹${"%,d".format(entry.prizeWon)}" else "-",
                                    color = if (entry.prizeWon > 0) ProfitGreen else HighDensityTextMuted,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.width(54.dp),
                                    textAlign = TextAlign.End
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Free Fire Rules & Scoring Points System Dialog
 */
@Composable
fun FFRulesAndScoringDialog(
    tournament: FreeFireTournament,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = HighDensitySurface,
            border = BorderStroke(1.dp, HighDensityBorder),
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.Shield, contentDescription = null, tint = HighDensityPrimary)
                        Text(
                            text = "RULES & POINT SYSTEM",
                            color = HighDensityTextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black
                        )
                    }

                    IconButton(onClick = onDismiss, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = HighDensityTextSecondary)
                    }
                }

                // Points System Grid
                Surface(
                    color = HighDensitySurfaceElevated,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, HighDensityBorder)
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(text = "📊 OFFICIAL POINTS TABLE", color = HighDensityPrimary, fontSize = 10.sp, fontWeight = FontWeight.Black)
                        Text(text = "• 1st Place (Booyah!): 12 Points", color = HighDensityTextPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Text(text = "• 2nd Place: 9 Points | 3rd Place: 8 Points", color = HighDensityTextSecondary, fontSize = 11.sp)
                        Text(text = "• 4th: 7 Pts | 5th: 6 Pts | 6th: 5 Pts | 7th: 4 Pts", color = HighDensityTextSecondary, fontSize = 11.sp)
                        Text(text = "• Each Kill = 1 Point + ₹${tournament.perKillBonus} Cash Bounty", color = ProfitGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Official Rules List
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(text = "FAIR PLAY GUIDELINES", color = HighDensityTextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    tournament.rules.forEach { rule ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(text = "•", color = HighDensityPrimary, fontWeight = FontWeight.Black)
                            Text(text = rule, color = HighDensityTextSecondary, fontSize = 11.sp)
                        }
                    }
                }

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = HighDensityPrimary),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "I UNDERSTAND THE RULES", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}

/**
 * Host Custom Scrim / Tournament Dialog
 */
@Composable
fun FFHostCustomTournamentDialog(
    onDismiss: () -> Unit,
    onConfirm: (title: String, mode: FFTournamentMode, map: String, entryFee: Long, prizePool: Long, slots: Int) -> Unit
) {
    var titleText by remember { mutableStateOf("Free Fire Scrims Cup") }
    var selectedMode by remember { mutableStateOf(FFTournamentMode.SQUAD) }
    var selectedMap by remember { mutableStateOf("Bermuda") }
    var entryFeeText by remember { mutableStateOf("50") }
    var prizePoolText by remember { mutableStateOf("25000") }
    var slotsText by remember { mutableStateOf("48") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = HighDensitySurface,
            border = BorderStroke(1.dp, HighDensityBorder),
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.SportsEsports, contentDescription = null, tint = HighDensityPrimary)
                        Text(
                            text = "HOST CUSTOM TOURNAMENT",
                            color = HighDensityTextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black
                        )
                    }

                    IconButton(onClick = onDismiss, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = HighDensityTextSecondary)
                    }
                }

                OutlinedTextField(
                    value = titleText,
                    onValueChange = { titleText = it },
                    label = { Text("Tournament Title") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = HighDensityPrimary,
                        unfocusedBorderColor = HighDensityBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Mode Selector
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(text = "Game Mode", color = HighDensityTextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf(FFTournamentMode.SQUAD, FFTournamentMode.SOLO, FFTournamentMode.CLASH_SQUAD).forEach { mode ->
                            val isSel = selectedMode == mode
                            Surface(
                                color = if (isSel) HighDensityPrimaryContainer else HighDensitySurfaceElevated,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, if (isSel) HighDensityPrimary else HighDensityBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { selectedMode = mode }
                            ) {
                                Text(
                                    text = mode.displayName,
                                    color = if (isSel) HighDensityOnPrimaryContainer else HighDensityTextPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                        }
                    }
                }

                // Map Selector
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(text = "Map", color = HighDensityTextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf("Bermuda", "Purgatory", "Kalahari", "NexTerra").forEach { map ->
                            val isSel = selectedMap == map
                            Surface(
                                color = if (isSel) HighDensityPrimaryContainer else HighDensitySurfaceElevated,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, if (isSel) HighDensityPrimary else HighDensityBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { selectedMap = map }
                            ) {
                                Text(
                                    text = map,
                                    color = if (isSel) HighDensityOnPrimaryContainer else HighDensityTextPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                        }
                    }
                }

                // Entry Fee & Prize Pool
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = entryFeeText,
                        onValueChange = { if (it.all { c -> c.isDigit() }) entryFeeText = it },
                        label = { Text("Entry Fee (₹)") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = prizePoolText,
                        onValueChange = { if (it.all { c -> c.isDigit() }) prizePoolText = it },
                        label = { Text("Prize Pool (₹)") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Button(
                    onClick = {
                        val fee = entryFeeText.toLongOrNull() ?: 0L
                        val pool = prizePoolText.toLongOrNull() ?: 10000L
                        val slots = slotsText.toIntOrNull() ?: 48
                        onConfirm(titleText.ifBlank { "Custom Free Fire Scrims" }, selectedMode, selectedMap, fee, pool, slots)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = HighDensityPrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "PUBLISH TOURNAMENT", color = Color.White, fontWeight = FontWeight.Black, fontSize = 13.sp)
                }
            }
        }
    }
}
