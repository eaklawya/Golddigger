package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.BetType
import com.example.model.CricketMatch
import com.example.ui.AppTab
import com.example.ui.ExchangeViewModel
import com.example.ui.components.BetSlipBottomSheet
import com.example.ui.components.FastDepositDialog
import com.example.ui.components.FastWithdrawDialog
import com.example.ui.components.TopExchangeBar
import com.example.ui.screens.*
import com.example.ui.theme.*
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                ReddyBookApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReddyBookApp(
    viewModel: ExchangeViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val matches by viewModel.matches.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val userBets by viewModel.userBets.collectAsStateWithLifecycle()
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val expertTips by viewModel.expertTips.collectAsStateWithLifecycle()
    val communityChats by viewModel.communityChats.collectAsStateWithLifecycle()
    val ffTournaments by viewModel.ffTournaments.collectAsStateWithLifecycle()

    // Admin State Flows
    val adminStats by viewModel.adminStats.collectAsStateWithLifecycle()
    val managedUsers by viewModel.managedUsers.collectAsStateWithLifecycle()
    val financialRequests by viewModel.financialRequests.collectAsStateWithLifecycle()
    val auditLogs by viewModel.auditLogs.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    // Display snackbar whenever a notification message arrives
    LaunchedEffect(uiState.notificationMessage) {
        uiState.notificationMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissNotification()
        }
    }

    if (!uiState.isLoggedIn) {
        AuthScreen(
            onLoginSuccess = { isAdmin, username ->
                viewModel.login(isAdmin, username)
            },
            onRegisterSuccess = { fullName, phone, password ->
                viewModel.register(fullName, phone, password)
            }
        )
    } else {
        val visibleTabs = if (uiState.isAdmin) {
            AppTab.entries
        } else {
            AppTab.entries.filter { it != AppTab.ADMIN }
        }

        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkBackground),
            topBar = {
                TopExchangeBar(
                    userProfile = userProfile,
                    onDepositClick = { viewModel.openDepositDialog(true) },
                    onAdminClick = if (uiState.isAdmin) { { viewModel.selectTab(AppTab.ADMIN) } } else null,
                    onLogoutClick = { viewModel.logout() }
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = HighDensitySurfaceElevated,
                    tonalElevation = 3.dp,
                    windowInsets = WindowInsets.navigationBars,
                    modifier = Modifier.testTag("bottom_nav_bar")
                ) {
                    visibleTabs.forEach { tab ->
                        val isSelected = uiState.selectedTab == tab
                        val icon = when (tab) {
                            AppTab.EXCHANGE -> Icons.Default.SportsCricket
                            AppTab.FREE_FIRE -> Icons.Default.SportsEsports
                            AppTab.MATCH_CENTER -> Icons.Default.Assessment
                            AppTab.CALCULATOR -> Icons.Default.Calculate
                            AppTab.PASSBOOK -> Icons.Default.ReceiptLong
                            AppTab.VIP_CLUB -> Icons.Default.Stars
                            AppTab.ADMIN -> Icons.Default.AdminPanelSettings
                        }

                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { viewModel.selectTab(tab) },
                            icon = {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = tab.title,
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = tab.title,
                                    fontSize = 8.5.sp,
                                    maxLines = 1,
                                    fontWeight = if (isSelected) FontWeight.Black else FontWeight.Medium
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = HighDensityOnPrimaryContainer,
                                selectedTextColor = HighDensityOnPrimaryContainer,
                                indicatorColor = HighDensityPrimaryContainer,
                                unselectedIconColor = HighDensityTextSecondary,
                                unselectedTextColor = HighDensityTextSecondary
                            ),
                            modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                        )
                    }
                }
            },
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = 80.dp)
            ) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = HighDensityTextPrimary,
                    contentColor = Color.White,
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(10.dp)
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(DarkBackground)
        ) {
            when (uiState.selectedTab) {
                AppTab.EXCHANGE -> {
                    HomeScreen(
                        matches = matches,
                        selectedSport = uiState.selectedSport,
                        searchQuery = uiState.searchQuery,
                        onSportSelected = { viewModel.selectSport(it) },
                        onSearchChanged = { viewModel.setSearchQuery(it) },
                        onMatchClick = { viewModel.selectMatch(it) },
                        onOddsClick = { match, selection, market, betType, odds ->
                            viewModel.openBetSlip(match, selection, market, betType, odds)
                        },
                        onNavigateToFreeFire = { viewModel.selectTab(AppTab.FREE_FIRE) }
                    )
                }
                AppTab.FREE_FIRE -> {
                    FreeFireTournamentScreen(
                        tournaments = ffTournaments,
                        userProfile = userProfile,
                        selectedModeFilter = uiState.selectedFFModeFilter,
                        selectedStatusFilter = uiState.selectedFFStatusFilter,
                        onModeFilterSelected = { viewModel.setFFModeFilter(it) },
                        onStatusFilterSelected = { viewModel.setFFStatusFilter(it) },
                        onRegisterClick = { viewModel.openFFRegisterDialog(it) },
                        onViewRoomCredentials = { viewModel.openFFRoomCredentials(it) },
                        onViewLeaderboard = { viewModel.openFFLeaderboard(it) },
                        onHostTournamentClick = { viewModel.openFFHostDialog(true) }
                    )
                }
                AppTab.MATCH_CENTER -> {
                    MatchCenterScreen(
                        matches = matches,
                        selectedMatchId = uiState.selectedMatchId,
                        onSelectMatch = { viewModel.selectMatch(it) },
                        onStepBall = { viewModel.stepNextBall() },
                        onOddsClick = { match, selection, market, betType, odds ->
                            viewModel.openBetSlip(match, selection, market, betType, odds)
                        }
                    )
                }
                AppTab.CALCULATOR -> {
                    CalculatorScreen(
                        calcState = uiState.calculatorState,
                        onRecalculateHedge = { bOdds, bStake, lOdds ->
                            viewModel.recalculateHedge(bOdds, bStake, lOdds)
                        }
                    )
                }
                AppTab.PASSBOOK -> {
                    PassbookScreen(
                        userProfile = userProfile,
                        userBets = userBets,
                        transactions = transactions,
                        onDepositClick = { viewModel.openDepositDialog(true) },
                        onWithdrawClick = { viewModel.openWithdrawDialog(true) },
                        onCashoutBet = { viewModel.cashoutBet(it) },
                        onTogglePinLock = { viewModel.togglePinSecurity(it) }
                    )
                }
                AppTab.VIP_CLUB -> {
                    VipClubScreen(
                        expertTips = expertTips,
                        communityChats = communityChats,
                        onSendMessage = { viewModel.postChatMessage(it) }
                    )
                }
                AppTab.ADMIN -> {
                    AdminPanelScreen(
                        adminStats = adminStats,
                        managedUsers = managedUsers,
                        financialRequests = financialRequests,
                        auditLogs = auditLogs,
                        matches = matches,
                        ffTournaments = ffTournaments,
                        selectedAdminTab = uiState.selectedAdminTab,
                        onTabSelected = { viewModel.selectAdminTab(it) },
                        onApproveFinancialRequest = { viewModel.approveDepositOrWithdraw(it) },
                        onRejectFinancialRequest = { id, reason -> viewModel.rejectDepositOrWithdraw(id, reason) },
                        onToggleUserBlock = { viewModel.toggleUserBlock(it) },
                        onToggleUserBetting = { viewModel.toggleUserBetting(it) },
                        onOpenAdjustBalance = { viewModel.openAdminAdjustBalanceDialog(it) },
                        onOpenAddMatch = { viewModel.openAdminAddMatchDialog(true) },
                        onOpenEditOdds = { viewModel.openAdminEditOddsDialog(it) },
                        onOpenSettleMatch = { viewModel.openAdminSettleMatchDialog(it) },
                        onSetMatchStatus = { matchId, status -> viewModel.setMatchStatusAdmin(matchId, status) },
                        onOpenEditFFRoom = { viewModel.openAdminEditFFRoomDialog(it) },
                        onSetFFStatus = { tourneyId, status -> viewModel.updateFFStatusAdmin(tourneyId, status) }
                    )
                }
            }

            // Bet Slip Bottom Sheet Modal
            uiState.activeBetSlip?.let { slip ->
                BetSlipBottomSheet(
                    slip = slip,
                    userBalance = userProfile.balance,
                    onStakeChange = { viewModel.updateBetSlipStake(it) },
                    onSubmitBet = { viewModel.submitCurrentBet() },
                    onDismiss = { viewModel.closeBetSlip() }
                )
            }

            // Fast Deposit Dialog
            if (uiState.isDepositDialogOpen) {
                FastDepositDialog(
                    onDismiss = { viewModel.openDepositDialog(false) },
                    onConfirmDeposit = { amt, method ->
                        viewModel.depositFunds(amt, method)
                    }
                )
            }

            // Fast Withdraw Dialog
            if (uiState.isWithdrawDialogOpen) {
                FastWithdrawDialog(
                    userBalance = userProfile.balance,
                    onDismiss = { viewModel.openWithdrawDialog(false) },
                    onConfirmWithdraw = { amt, dest ->
                        viewModel.withdrawFunds(amt, dest)
                    }
                )
            }

            // Free Fire Registration Dialog
            if (uiState.isFFRegisterDialogOpen) {
                val selectedTourney = ffTournaments.find { it.id == uiState.selectedFFTourneyId }
                if (selectedTourney != null) {
                    FFRegisterDialog(
                        tournament = selectedTourney,
                        userBalance = userProfile.balance,
                        onDismiss = { viewModel.closeFFRegisterDialog() },
                        onConfirm = { ign, uid, team ->
                            viewModel.confirmFFRegistration(selectedTourney.id, ign, uid, team)
                        }
                    )
                }
            }

            // Free Fire Room Credentials Dialog
            if (uiState.isFFRoomCredentialsOpen) {
                val selectedTourney = ffTournaments.find { it.id == uiState.selectedFFTourneyId }
                if (selectedTourney != null) {
                    FFRoomCredentialsDialog(
                        tournament = selectedTourney,
                        onDismiss = { viewModel.closeFFRoomCredentials() }
                    )
                }
            }

            // Free Fire Leaderboard Dialog
            if (uiState.isFFLeaderboardOpen) {
                val selectedTourney = ffTournaments.find { it.id == uiState.selectedFFTourneyId }
                if (selectedTourney != null) {
                    FFLeaderboardDialog(
                        tournament = selectedTourney,
                        onDismiss = { viewModel.closeFFLeaderboard() }
                    )
                }
            }

            // Free Fire Host Custom Tournament Dialog
            if (uiState.isFFHostDialogOpen) {
                FFHostCustomTournamentDialog(
                    onDismiss = { viewModel.openFFHostDialog(false) },
                    onConfirm = { title, mode, map, fee, prize, slots ->
                        viewModel.hostCustomFFTournament(title, mode, map, fee, prize, slots)
                    }
                )
            }

            // Admin Add Match Dialog
            if (uiState.isAddMatchDialogOpen) {
                AdminAddMatchDialog(
                    onDismiss = { viewModel.openAdminAddMatchDialog(false) },
                    onConfirm = { tourney, tA, sA, fA, tB, sB, fB, ven, oA, oB ->
                        viewModel.addNewFixtureAdmin(tourney, tA, sA, fA, tB, sB, fB, ven, oA, oB)
                    }
                )
            }

            // Admin Adjust User Balance Dialog
            if (uiState.isAdjustBalanceDialogOpen && uiState.adminSelectedUserId != null) {
                AdminAdjustBalanceDialog(
                    userId = uiState.adminSelectedUserId!!,
                    onDismiss = { viewModel.openAdminAdjustBalanceDialog(null) },
                    onConfirm = { delta, reason ->
                        viewModel.adjustUserWalletBalance(uiState.adminSelectedUserId!!, delta, reason)
                    }
                )
            }

            // Admin Edit Odds Dialog
            if (uiState.isEditOddsDialogOpen && uiState.adminSelectedMatchId != null) {
                val match = matches.find { it.id == uiState.adminSelectedMatchId }
                if (match != null) {
                    AdminEditOddsDialog(
                        match = match,
                        onDismiss = { viewModel.openAdminEditOddsDialog(null) },
                        onConfirm = { aB, aL, bB, bL ->
                            viewModel.updateMatchOddsAdmin(match.id, aB, aL, bB, bL)
                        }
                    )
                }
            }

            // Admin Settle Match Dialog
            if (uiState.isSettleMatchDialogOpen && uiState.adminSelectedMatchId != null) {
                val match = matches.find { it.id == uiState.adminSelectedMatchId }
                if (match != null) {
                    AdminSettleMatchDialog(
                        match = match,
                        onDismiss = { viewModel.openAdminSettleMatchDialog(null) },
                        onConfirmWinner = { winner ->
                            viewModel.settleMatchResultAdmin(match.id, winner)
                        }
                    )
                }
            }

            // Admin Edit FF Room Dialog
            if (uiState.isEditFFRoomDialogOpen && uiState.selectedFFTourneyId != null) {
                val tourney = ffTournaments.find { it.id == uiState.selectedFFTourneyId }
                if (tourney != null) {
                    AdminEditFFRoomDialog(
                        tournament = tourney,
                        onDismiss = { viewModel.openAdminEditFFRoomDialog(null) },
                        onConfirm = { roomId, pass ->
                            viewModel.updateFFRoomAdmin(tourney.id, roomId, pass)
                        }
                    )
                }
            }
        }
    }
}
}
