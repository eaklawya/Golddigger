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

    val snackbarHostState = remember { SnackbarHostState() }

    // Display snackbar whenever a notification message arrives
    LaunchedEffect(uiState.notificationMessage) {
        uiState.notificationMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissNotification()
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground),
        topBar = {
            TopExchangeBar(
                userProfile = userProfile,
                onDepositClick = { viewModel.openDepositDialog(true) }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = HighDensitySurfaceElevated,
                tonalElevation = 3.dp,
                windowInsets = WindowInsets.navigationBars,
                modifier = Modifier.testTag("bottom_nav_bar")
            ) {
                AppTab.values().forEach { tab ->
                    val isSelected = uiState.selectedTab == tab
                    val icon = when (tab) {
                        AppTab.EXCHANGE -> Icons.Default.SportsCricket
                        AppTab.FREE_FIRE -> Icons.Default.SportsEsports
                        AppTab.MATCH_CENTER -> Icons.Default.Assessment
                        AppTab.CALCULATOR -> Icons.Default.Calculate
                        AppTab.PASSBOOK -> Icons.Default.ReceiptLong
                        AppTab.VIP_CLUB -> Icons.Default.Stars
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
                                fontSize = 9.sp,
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
        }
    }
}
