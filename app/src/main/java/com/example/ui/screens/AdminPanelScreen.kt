package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.*
import com.example.ui.theme.*

@Composable
fun AdminPanelScreen(
    adminStats: AdminSystemStats,
    managedUsers: List<ManagedUser>,
    financialRequests: List<FinancialRequest>,
    auditLogs: List<AdminAuditLog>,
    matches: List<CricketMatch>,
    ffTournaments: List<FreeFireTournament>,
    selectedAdminTab: AdminTab,
    onTabSelected: (AdminTab) -> Unit,
    onApproveFinancialRequest: (String) -> Unit,
    onRejectFinancialRequest: (String, String) -> Unit,
    onToggleUserBlock: (String) -> Unit,
    onToggleUserBetting: (String) -> Unit,
    onOpenAdjustBalance: (String) -> Unit,
    onOpenAddMatch: () -> Unit,
    onOpenEditOdds: (String) -> Unit,
    onOpenSettleMatch: (String) -> Unit,
    onSetMatchStatus: (String, MatchStatus) -> Unit,
    onOpenEditFFRoom: (String) -> Unit,
    onSetFFStatus: (String, FFTournamentStatus) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        // Master Admin Header Bar
        AdminHeaderBanner(stats = adminStats, onAddMatchClick = onOpenAddMatch)

        // Sub-Navigation Tabs for Admin Desk
        AdminSubNavBar(
            selectedTab = selectedAdminTab,
            pendingFinanceCount = financialRequests.count { it.status == RequestStatus.PENDING },
            onTabSelected = onTabSelected
        )

        // Content Area per Tab
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            when (selectedAdminTab) {
                AdminTab.DASHBOARD -> AdminDashboardView(
                    stats = adminStats,
                    financialRequests = financialRequests,
                    managedUsers = managedUsers,
                    matches = matches,
                    onNavigateToTab = onTabSelected
                )
                AdminTab.DEPOSITS_WITHDRAWALS -> AdminFinanceView(
                    financialRequests = financialRequests,
                    onApprove = onApproveFinancialRequest,
                    onReject = onRejectFinancialRequest
                )
                AdminTab.MATCH_MGMT -> AdminMatchManagementView(
                    matches = matches,
                    onAddMatch = onOpenAddMatch,
                    onEditOdds = onOpenEditOdds,
                    onSettleMatch = onOpenSettleMatch,
                    onStatusChange = onSetMatchStatus
                )
                AdminTab.ODDS_COMMISSION -> AdminOddsMarginView(
                    matches = matches,
                    onEditOdds = onOpenEditOdds
                )
                AdminTab.BETS_SETTLEMENT -> AdminSettlementView(
                    matches = matches,
                    onSettleMatch = onOpenSettleMatch
                )
                AdminTab.FF_TOURNAMENTS -> AdminFFTournamentView(
                    tournaments = ffTournaments,
                    onEditRoom = onOpenEditFFRoom,
                    onSetStatus = onSetFFStatus
                )
                AdminTab.SYSTEM_LOGS -> AdminSystemLogsView(
                    logs = auditLogs,
                    stats = adminStats
                )
            }
        }
    }
}

// ==========================================
// 1. ADMIN HEADER & SUB-NAV BAR
// ==========================================

@Composable
private fun AdminHeaderBanner(
    stats: AdminSystemStats,
    onAddMatchClick: () -> Unit
) {
    Surface(
        color = HighDensitySurfaceElevated,
        tonalElevation = 4.dp,
        border = BorderStroke(1.dp, HighDensityPrimary.copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            Brush.linearGradient(listOf(Color(0xFFE53935), Color(0xFF8E0000)))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AdminPanelSettings,
                        contentDescription = "Admin Desk",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "MASTER BOOKIE DESK",
                            color = HighDensityPrimary,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp,
                            letterSpacing = 0.8.sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            color = HighDensityPrimaryContainer,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "SUPER ADMIN",
                                color = HighDensityOnPrimaryContainer,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                        }
                    }
                    Text(
                        text = "Real-Time Exchange Liquidity & Margin Control",
                        color = HighDensityTextMuted,
                        fontSize = 10.sp
                    )
                }
            }

            // Quick Create Match Button
            Button(
                onClick = onAddMatchClick,
                colors = ButtonDefaults.buttonColors(containerColor = HighDensityPrimary),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier
                    .height(34.dp)
                    .testTag("btn_admin_create_match")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Match",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Add Match",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun AdminSubNavBar(
    selectedTab: AdminTab,
    pendingFinanceCount: Int,
    onTabSelected: (AdminTab) -> Unit
) {
    val scrollState = rememberScrollState()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        AdminTab.values().forEach { tab ->
            val isSelected = selectedTab == tab
            val icon = when (tab) {
                AdminTab.DASHBOARD -> Icons.Default.Dashboard
                AdminTab.MATCH_MGMT -> Icons.Default.SportsCricket
                AdminTab.ODDS_COMMISSION -> Icons.Default.Tune
                AdminTab.DEPOSITS_WITHDRAWALS -> Icons.Default.AccountBalanceWallet
                AdminTab.BETS_SETTLEMENT -> Icons.Default.Gavel
                AdminTab.FF_TOURNAMENTS -> Icons.Default.SportsEsports
                AdminTab.SYSTEM_LOGS -> Icons.Default.Terminal
            }

            Surface(
                color = if (isSelected) HighDensityPrimary else HighDensitySurface,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(
                    1.dp,
                    if (isSelected) HighDensityPrimary else HighDensityBorder
                ),
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onTabSelected(tab) }
                    .testTag("admin_tab_${tab.name.lowercase()}")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = tab.title,
                        tint = if (isSelected) Color.White else HighDensityTextSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = tab.title,
                        color = if (isSelected) Color.White else HighDensityTextPrimary,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )

                    // Badge for Finance Tab if pending items
                    if (tab == AdminTab.DEPOSITS_WITHDRAWALS && pendingFinanceCount > 0) {
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE53935)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$pendingFinanceCount",
                                color = Color.White,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 2. DASHBOARD OVERVIEW
// ==========================================

@Composable
private fun AdminDashboardView(
    stats: AdminSystemStats,
    financialRequests: List<FinancialRequest>,
    managedUsers: List<ManagedUser>,
    matches: List<CricketMatch>,
    onNavigateToTab: (AdminTab) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // KPI Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "EXCHANGE PERFORMANCE & LIQUIDITY METRICS",
                    color = HighDensityTextMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.5.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    KpiCard(
                        title = "TOTAL TURNOVER",
                        value = "₹${"%,d".format(stats.totalTurnover)}",
                        subtitle = "Today Volume",
                        color = HighDensityPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    KpiCard(
                        title = "GROSS REVENUE (GGR)",
                        value = "₹${"%,d".format(stats.grossGamingRevenue)}",
                        subtitle = "+14.2% Margin",
                        color = LivePulseGreen,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    KpiCard(
                        title = "PLATFORM LIABILITY",
                        value = "₹${"%,d".format(stats.platformLiability)}",
                        subtitle = "Active Open Exposure",
                        color = Color(0xFFFFA726),
                        modifier = Modifier.weight(1f)
                    )
                    KpiCard(
                        title = "ACTIVE BETTORS",
                        value = "${stats.activeBettorsOnline}",
                        subtitle = "Online Players",
                        color = HighDensitySecondary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Quick Actions & Alerts
        item {
            Surface(
                color = HighDensitySurfaceElevated,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, HighDensityBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.WarningAmber,
                                contentDescription = null,
                                tint = Color(0xFFFFA726),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Action Required (${financialRequests.count { it.status == RequestStatus.PENDING }} Pending)",
                                color = HighDensityTextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }

                        TextButton(
                            onClick = { onNavigateToTab(AdminTab.DEPOSITS_WITHDRAWALS) },
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(
                                text = "View Finance Hub →",
                                color = HighDensityPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Text(
                        text = "You have ${financialRequests.count { it.type == FinancialRequestType.WITHDRAWAL && it.status == RequestStatus.PENDING }} withdrawal payouts awaiting bank authorization.",
                        color = HighDensityTextMuted,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Live Matches Quick Overview
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ACTIVE IN-PLAY FIXTURES (${matches.count { it.status == MatchStatus.LIVE }})",
                    color = HighDensityTextMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                TextButton(
                    onClick = { onNavigateToTab(AdminTab.MATCH_MGMT) },
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        text = "Manage All →",
                        color = HighDensityPrimary,
                        fontSize = 11.sp
                    )
                }
            }
        }

        items(matches.take(3)) { match ->
            Surface(
                color = HighDensitySurface,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, HighDensityBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (match.status == MatchStatus.LIVE) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(LivePulseRed)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                            }
                            Text(
                                text = "${match.teamA} vs ${match.teamB}",
                                color = HighDensityTextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                        Text(
                            text = "${match.tournament} • Vol: ${match.totalMatchedVolume}",
                            color = HighDensityTextMuted,
                            fontSize = 10.sp
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            color = ExchangeBackBlue.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "${match.teamAShort}: ${match.matchOdds.teamABack}",
                                color = ExchangeBackBlue,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Surface(
                            color = ExchangeLayPink.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "${match.teamBShort}: ${match.matchOdds.teamBBack}",
                                color = ExchangeLayPink,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiCard(
    title: String,
    value: String,
    subtitle: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = HighDensitySurfaceElevated,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, HighDensityBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = title,
                color = HighDensityTextMuted,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                color = color,
                fontSize = 15.sp,
                fontWeight = FontWeight.Black
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = HighDensityTextSecondary,
                fontSize = 9.sp
            )
        }
    }
}

// ==========================================
// 3. FINANCE & SETTLEMENT VIEW (DEPOSITS / WITHDRAWALS)
// ==========================================

@Composable
private fun AdminFinanceView(
    financialRequests: List<FinancialRequest>,
    onApprove: (String) -> Unit,
    onReject: (String, String) -> Unit
) {
    var filterType by remember { mutableStateOf<FinancialRequestType?>(null) }
    var filterStatus by remember { mutableStateOf<RequestStatus?>(null) }

    val filteredList = remember(financialRequests, filterType, filterStatus) {
        financialRequests.filter { req ->
            (filterType == null || req.type == filterType) &&
            (filterStatus == null || req.status == filterStatus)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Quick Filters
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = filterType == null,
                onClick = { filterType = null },
                label = { Text("All (${financialRequests.size})", fontSize = 10.sp) }
            )
            FilterChip(
                selected = filterType == FinancialRequestType.DEPOSIT,
                onClick = { filterType = FinancialRequestType.DEPOSIT },
                label = { Text("Deposits", fontSize = 10.sp) }
            )
            FilterChip(
                selected = filterType == FinancialRequestType.WITHDRAWAL,
                onClick = { filterType = FinancialRequestType.WITHDRAWAL },
                label = { Text("Withdrawals", fontSize = 10.sp) }
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filteredList) { req ->
                FinancialRequestCard(
                    request = req,
                    onApprove = { onApprove(req.id) },
                    onReject = { onReject(req.id, "Rejected by Admin (KYC/Bank Discrepancy)") }
                )
            }
        }
    }
}

@Composable
private fun FinancialRequestCard(
    request: FinancialRequest,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    val isDeposit = request.type == FinancialRequestType.DEPOSIT
    val isPending = request.status == RequestStatus.PENDING

    Surface(
        color = HighDensitySurfaceElevated,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(
            1.dp,
            if (isPending) (if (isDeposit) LivePulseGreen.copy(alpha = 0.4f) else Color(0xFFFFA726).copy(alpha = 0.4f)) else HighDensityBorder
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(
                                if (isDeposit) LivePulseGreen.copy(alpha = 0.2f) else Color(0xFFE53935).copy(alpha = 0.2f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isDeposit) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward,
                            contentDescription = null,
                            tint = if (isDeposit) LivePulseGreen else Color(0xFFE53935),
                            modifier = Modifier.size(14.dp)
                        )
                    }

                    Column {
                        Text(
                            text = request.username,
                            color = HighDensityTextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                        Text(
                            text = "UID: ${request.userId} • ${request.requestTime}",
                            color = HighDensityTextMuted,
                            fontSize = 9.sp
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "₹${"%,d".format(request.amount)}",
                        color = if (isDeposit) LivePulseGreen else HighDensityPrimary,
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp
                    )
                    Surface(
                        color = when (request.status) {
                            RequestStatus.PENDING -> Color(0xFFFFA726).copy(alpha = 0.2f)
                            RequestStatus.APPROVED -> LivePulseGreen.copy(alpha = 0.2f)
                            RequestStatus.REJECTED -> Color(0xFFE53935).copy(alpha = 0.2f)
                        },
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = request.status.label,
                            color = when (request.status) {
                                RequestStatus.PENDING -> Color(0xFFFFA726)
                                RequestStatus.APPROVED -> LivePulseGreen
                                RequestStatus.REJECTED -> Color(0xFFE53935)
                            },
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Divider(color = HighDensityBorder.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Payment: ${request.paymentMethod}",
                        color = HighDensityTextSecondary,
                        fontSize = 10.sp
                    )
                    Text(
                        text = "Ref: ${request.transactionRef}",
                        color = HighDensityTextMuted,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }

                if (isPending) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = onReject,
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            border = BorderStroke(1.dp, Color(0xFFE53935).copy(alpha = 0.6f)),
                            modifier = Modifier.height(30.dp)
                        ) {
                            Text("Reject", color = Color(0xFFE53935), fontSize = 10.sp)
                        }

                        Button(
                            onClick = onApprove,
                            colors = ButtonDefaults.buttonColors(containerColor = LivePulseGreen),
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.height(30.dp)
                        ) {
                            Text("Approve & Pay", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                } else if (request.remarks != null) {
                    Text(
                        text = "Note: ${request.remarks}",
                        color = HighDensityTextMuted,
                        fontSize = 9.sp
                    )
                }
            }
        }
    }
}

// ==========================================
// 4. MATCH MANAGEMENT & LIVE FIXTURES
// ==========================================

@Composable
private fun AdminMatchManagementView(
    matches: List<CricketMatch>,
    onAddMatch: () -> Unit,
    onEditOdds: (String) -> Unit,
    onSettleMatch: (String) -> Unit,
    onStatusChange: (String, MatchStatus) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "EXCHANGE FIXTURE CONTROL (${matches.size})",
                color = HighDensityTextMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Button(
                onClick = onAddMatch,
                colors = ButtonDefaults.buttonColors(containerColor = HighDensityPrimary),
                shape = RoundedCornerShape(6.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.height(30.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(3.dp))
                Text("New Match", fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(matches) { match ->
                AdminMatchCard(
                    match = match,
                    onEditOdds = { onEditOdds(match.id) },
                    onSettle = { onSettleMatch(match.id) },
                    onToggleLive = {
                        val nextStatus = if (match.status == MatchStatus.LIVE) MatchStatus.UPCOMING else MatchStatus.LIVE
                        onStatusChange(match.id, nextStatus)
                    }
                )
            }
        }
    }
}

@Composable
private fun AdminMatchCard(
    match: CricketMatch,
    onEditOdds: () -> Unit,
    onSettle: () -> Unit,
    onToggleLive: () -> Unit
) {
    Surface(
        color = HighDensitySurfaceElevated,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, HighDensityBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = when (match.status) {
                                MatchStatus.LIVE -> LivePulseRed.copy(alpha = 0.2f)
                                MatchStatus.UPCOMING -> HighDensityPrimaryContainer
                                MatchStatus.COMPLETED -> HighDensitySurface
                            },
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = match.status.name,
                                color = when (match.status) {
                                    MatchStatus.LIVE -> LivePulseRed
                                    MatchStatus.UPCOMING -> HighDensityOnPrimaryContainer
                                    MatchStatus.COMPLETED -> HighDensityTextMuted
                                },
                                fontSize = 8.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = match.tournament,
                            color = HighDensityTextMuted,
                            fontSize = 10.sp
                        )
                    }

                    Text(
                        text = "${match.teamAFlag} ${match.teamA} vs ${match.teamBFlag} ${match.teamB}",
                        color = HighDensityTextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }

                Text(
                    text = "Vol: ${match.totalMatchedVolume}",
                    color = HighDensityPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Odds Display Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    color = ExchangeBackBlue.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, ExchangeBackBlue.copy(alpha = 0.3f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("${match.teamAShort} Back", color = ExchangeBackBlue, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text("${match.matchOdds.teamABack}", color = ExchangeBackBlue, fontSize = 13.sp, fontWeight = FontWeight.Black)
                    }
                }

                Surface(
                    color = ExchangeLayPink.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, ExchangeLayPink.copy(alpha = 0.3f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("${match.teamAShort} Lay", color = ExchangeLayPink, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text("${match.matchOdds.teamALay}", color = ExchangeLayPink, fontSize = 13.sp, fontWeight = FontWeight.Black)
                    }
                }

                Surface(
                    color = ExchangeBackBlue.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, ExchangeBackBlue.copy(alpha = 0.3f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("${match.teamBShort} Back", color = ExchangeBackBlue, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text("${match.matchOdds.teamBBack}", color = ExchangeBackBlue, fontSize = 13.sp, fontWeight = FontWeight.Black)
                    }
                }

                Surface(
                    color = ExchangeLayPink.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, ExchangeLayPink.copy(alpha = 0.3f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("${match.teamBShort} Lay", color = ExchangeLayPink, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text("${match.matchOdds.teamBLay}", color = ExchangeLayPink, fontSize = 13.sp, fontWeight = FontWeight.Black)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedButton(
                    onClick = onEditOdds,
                    shape = RoundedCornerShape(6.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(30.dp)
                ) {
                    Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("Adjust Odds", fontSize = 10.sp)
                }

                OutlinedButton(
                    onClick = onToggleLive,
                    shape = RoundedCornerShape(6.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(30.dp)
                ) {
                    Text(if (match.status == MatchStatus.LIVE) "Pause Live" else "Set Live", fontSize = 10.sp)
                }

                Button(
                    onClick = onSettle,
                    colors = ButtonDefaults.buttonColors(containerColor = LivePulseGreen),
                    shape = RoundedCornerShape(6.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier
                        .weight(1.2f)
                        .height(30.dp)
                ) {
                    Icon(Icons.Default.Gavel, contentDescription = null, modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("Declare Winner", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ==========================================
// 5. ODDS & MARGIN CONTROL VIEW
// ==========================================

@Composable
private fun AdminOddsMarginView(
    matches: List<CricketMatch>,
    onEditOdds: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Surface(
                color = HighDensitySurfaceElevated,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, HighDensityBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "GLOBAL BOOKMAKER MARGIN & SPREAD",
                        color = HighDensityPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Default Back-Lay spread is locked at 2 ticks (2%). Adjust individual matches below to balance liability or shift market balance.",
                        color = HighDensityTextMuted,
                        fontSize = 10.sp
                    )
                }
            }
        }

        items(matches) { match ->
            Surface(
                color = HighDensitySurface,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, HighDensityBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${match.teamA} vs ${match.teamB}",
                            color = HighDensityTextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                        Text(
                            text = "Back: ${match.matchOdds.teamABack} / Lay: ${match.matchOdds.teamALay} • ${match.matchOdds.teamBBack} / ${match.matchOdds.teamBLay}",
                            color = HighDensityTextMuted,
                            fontSize = 10.sp
                        )
                    }

                    Button(
                        onClick = { onEditOdds(match.id) },
                        colors = ButtonDefaults.buttonColors(containerColor = HighDensityPrimary),
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Text("Edit Odds", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ==========================================
// 7. BET SETTLEMENT & WINNER DECLARATION
// ==========================================

@Composable
private fun AdminSettlementView(
    matches: List<CricketMatch>,
    onSettleMatch: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Surface(
                color = HighDensitySurfaceElevated,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, HighDensityBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "OFFICIAL RESULT & WINNING SETTLEMENT",
                        color = LivePulseGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Declaring a match winner will instantly settle all open back/lay bets, credit user passbooks with payouts, and write audit ledgers.",
                        color = HighDensityTextMuted,
                        fontSize = 10.sp
                    )
                }
            }
        }

        items(matches) { match ->
            Surface(
                color = HighDensitySurface,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, HighDensityBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${match.teamA} vs ${match.teamB}",
                            color = HighDensityTextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                        Text(
                            text = "Status: ${match.status.name} • ${match.statusMessage}",
                            color = HighDensityTextMuted,
                            fontSize = 10.sp
                        )
                    }

                    Button(
                        onClick = { onSettleMatch(match.id) },
                        colors = ButtonDefaults.buttonColors(containerColor = LivePulseGreen),
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Icon(Icons.Default.Gavel, contentDescription = null, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("Settle Now", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ==========================================
// 8. FREE FIRE TOURNAMENT MODERATION
// ==========================================

@Composable
private fun AdminFFTournamentView(
    tournaments: List<FreeFireTournament>,
    onEditRoom: (String) -> Unit,
    onSetStatus: (String, FFTournamentStatus) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(tournaments) { tourney ->
            Surface(
                color = HighDensitySurfaceElevated,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, HighDensityBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    color = HighDensityPrimaryContainer,
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = tourney.status.name,
                                        color = HighDensityOnPrimaryContainer,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${tourney.mode.displayName} • ${tourney.mapName}",
                                    color = HighDensityTextMuted,
                                    fontSize = 10.sp
                                )
                            }
                            Text(
                                text = tourney.title,
                                color = HighDensityTextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }

                        Text(
                            text = "Prize: ₹${"%,d".format(tourney.prizePool)}",
                            color = HighDensityPrimary,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Room ID: ${tourney.roomId ?: "Not Created"}",
                            color = HighDensityTextSecondary,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "Password: ${tourney.roomPassword ?: "Not Set"}",
                            color = HighDensityTextSecondary,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "Slots: ${tourney.slotsFilled}/${tourney.slotsTotal}",
                            color = HighDensityTextSecondary,
                            fontSize = 10.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onEditRoom(tourney.id) },
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(28.dp)
                        ) {
                            Icon(Icons.Default.Key, contentDescription = null, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("Room Credentials", fontSize = 9.sp)
                        }

                        Button(
                            onClick = {
                                val next = when (tourney.status) {
                                    FFTournamentStatus.REGISTERING -> FFTournamentStatus.LIVE
                                    FFTournamentStatus.LIVE -> FFTournamentStatus.COMPLETED
                                    FFTournamentStatus.UPCOMING -> FFTournamentStatus.REGISTERING
                                    FFTournamentStatus.COMPLETED -> FFTournamentStatus.REGISTERING
                                }
                                onSetStatus(tourney.id, next)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = HighDensityPrimary),
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(28.dp)
                        ) {
                            Text("Next State →", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 9. SYSTEM LOGS & AUDIT TRAIL
// ==========================================

@Composable
private fun AdminSystemLogsView(
    logs: List<AdminAuditLog>,
    stats: AdminSystemStats
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        item {
            Surface(
                color = HighDensitySurfaceElevated,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, HighDensityBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stats.serverStatus,
                        color = LivePulseGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Match Latency: ${stats.matchDelaySeconds}s",
                        color = HighDensityTextMuted,
                        fontSize = 10.sp
                    )
                }
            }
        }

        items(logs) { log ->
            Surface(
                color = HighDensitySurface,
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, HighDensityBorder.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = HighDensityPrimaryContainer,
                                shape = RoundedCornerShape(3.dp)
                            ) {
                                Text(
                                    text = log.action,
                                    color = HighDensityOnPrimaryContainer,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Target: ${log.target}",
                                color = HighDensityTextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                        Text(
                            text = log.details,
                            color = HighDensityTextSecondary,
                            fontSize = 10.sp
                        )
                    }

                    Text(
                        text = log.timestamp,
                        color = HighDensityTextMuted,
                        fontSize = 9.sp
                    )
                }
            }
        }
    }
}

// ==========================================
// 10. ADMIN MODAL DIALOGS
// ==========================================

@Composable
fun AdminAddMatchDialog(
    onDismiss: () -> Unit,
    onConfirm: (tournament: String, teamA: String, shortA: String, flagA: String, teamB: String, shortB: String, flagB: String, venue: String, oddsA: Double, oddsB: Double) -> Unit
) {
    var tournament by remember { mutableStateOf("T20 Premier Clash 2026") }
    var teamA by remember { mutableStateOf("India") }
    var shortA by remember { mutableStateOf("IND") }
    var flagA by remember { mutableStateOf("🇮🇳") }
    var teamB by remember { mutableStateOf("Pakistan") }
    var shortB by remember { mutableStateOf("PAK") }
    var flagB by remember { mutableStateOf("🇵🇰") }
    var venue by remember { mutableStateOf("Dubai International Stadium") }
    var oddsA by remember { mutableStateOf("1.55") }
    var oddsB by remember { mutableStateOf("2.60") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Publish New Fixture to Exchange",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = HighDensityPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = tournament,
                    onValueChange = { tournament = it },
                    label = { Text("Tournament Series") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = teamA,
                        onValueChange = { teamA = it },
                        label = { Text("Team A") },
                        singleLine = true,
                        modifier = Modifier.weight(1.5f)
                    )
                    OutlinedTextField(
                        value = shortA,
                        onValueChange = { shortA = it },
                        label = { Text("Code") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = flagA,
                        onValueChange = { flagA = it },
                        label = { Text("Flag") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = teamB,
                        onValueChange = { teamB = it },
                        label = { Text("Team B") },
                        singleLine = true,
                        modifier = Modifier.weight(1.5f)
                    )
                    OutlinedTextField(
                        value = shortB,
                        onValueChange = { shortB = it },
                        label = { Text("Code") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = flagB,
                        onValueChange = { flagB = it },
                        label = { Text("Flag") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = venue,
                    onValueChange = { venue = it },
                    label = { Text("Venue & Stadium") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = oddsA,
                        onValueChange = { oddsA = it },
                        label = { Text("Team A Odds") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = oddsB,
                        onValueChange = { oddsB = it },
                        label = { Text("Team B Odds") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val oA = oddsA.toDoubleOrNull() ?: 1.50
                    val oB = oddsB.toDoubleOrNull() ?: 2.50
                    onConfirm(tournament, teamA, shortA, flagA, teamB, shortB, flagB, venue, oA, oB)
                },
                colors = ButtonDefaults.buttonColors(containerColor = HighDensityPrimary)
            ) {
                Text("Publish Fixture")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun AdminAdjustBalanceDialog(
    userId: String,
    onDismiss: () -> Unit,
    onConfirm: (delta: Long, reason: String) -> Unit
) {
    var amountText by remember { mutableStateOf("5000") }
    var isCredit by remember { mutableStateOf(true) }
    var reason by remember { mutableStateOf("Admin Manual Adjustment") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Adjust User Balance ($userId)", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = isCredit,
                        onClick = { isCredit = true },
                        label = { Text("Add Credit (+)") }
                    )
                    FilterChip(
                        selected = !isCredit,
                        onClick = { isCredit = false },
                        label = { Text("Debit / Penalty (-)") }
                    )
                }

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Amount (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Adjustment Reason") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val rawAmt = amountText.toLongOrNull() ?: 0L
                    val finalDelta = if (isCredit) rawAmt else -rawAmt
                    onConfirm(finalDelta, reason)
                },
                colors = ButtonDefaults.buttonColors(containerColor = HighDensityPrimary)
            ) {
                Text("Apply Adjustment")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun AdminEditOddsDialog(
    match: CricketMatch,
    onDismiss: () -> Unit,
    onConfirm: (teamABack: Double, teamALay: Double, teamBBack: Double, teamBLay: Double) -> Unit
) {
    var aBack by remember { mutableStateOf(match.matchOdds.teamABack.toString()) }
    var aLay by remember { mutableStateOf(match.matchOdds.teamALay.toString()) }
    var bBack by remember { mutableStateOf(match.matchOdds.teamBBack.toString()) }
    var bLay by remember { mutableStateOf(match.matchOdds.teamBLay.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Adjust Live Market Odds", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("${match.teamA} vs ${match.teamB}", fontWeight = FontWeight.Bold, color = HighDensityPrimary)

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = aBack,
                        onValueChange = { aBack = it },
                        label = { Text("${match.teamAShort} Back") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = aLay,
                        onValueChange = { aLay = it },
                        label = { Text("${match.teamAShort} Lay") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = bBack,
                        onValueChange = { bBack = it },
                        label = { Text("${match.teamBShort} Back") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = bLay,
                        onValueChange = { bLay = it },
                        label = { Text("${match.teamBShort} Lay") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val oAB = aBack.toDoubleOrNull() ?: match.matchOdds.teamABack
                    val oAL = aLay.toDoubleOrNull() ?: match.matchOdds.teamALay
                    val oBB = bBack.toDoubleOrNull() ?: match.matchOdds.teamBBack
                    val oBL = bLay.toDoubleOrNull() ?: match.matchOdds.teamBLay
                    onConfirm(oAB, oAL, oBB, oBL)
                },
                colors = ButtonDefaults.buttonColors(containerColor = HighDensityPrimary)
            ) {
                Text("Save Odds")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun AdminSettleMatchDialog(
    match: CricketMatch,
    onDismiss: () -> Unit,
    onConfirmWinner: (String) -> Unit
) {
    var selectedWinner by remember { mutableStateOf(match.teamA) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Declare Winner & Settle Bets", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = LivePulseGreen)
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Select the winning team for ${match.teamA} vs ${match.teamB}:")

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedWinner == match.teamA,
                        onClick = { selectedWinner = match.teamA },
                        label = { Text(match.teamA) }
                    )
                    FilterChip(
                        selected = selectedWinner == match.teamB,
                        onClick = { selectedWinner = match.teamB },
                        label = { Text(match.teamB) }
                    )
                }

                Text(
                    text = "⚠️ Warning: All open bets will be settled immediately. Winners will receive payouts into their wallet passbook.",
                    color = Color(0xFFFFA726),
                    fontSize = 11.sp
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmWinner(selectedWinner) },
                colors = ButtonDefaults.buttonColors(containerColor = LivePulseGreen)
            ) {
                Text("Settle & Pay Out")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun AdminEditFFRoomDialog(
    tournament: FreeFireTournament,
    onDismiss: () -> Unit,
    onConfirm: (roomId: String, pass: String) -> Unit
) {
    var roomId by remember { mutableStateOf(tournament.roomId ?: "FF-881920") }
    var password by remember { mutableStateOf(tournament.roomPassword ?: "BOOYAH_PRO") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Edit Free Fire Room Credentials", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(tournament.title, fontWeight = FontWeight.Bold, color = HighDensityPrimary)

                OutlinedTextField(
                    value = roomId,
                    onValueChange = { roomId = it },
                    label = { Text("Custom Room ID") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Room Password") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(roomId, password) },
                colors = ButtonDefaults.buttonColors(containerColor = HighDensityPrimary)
            ) {
                Text("Save Credentials")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
