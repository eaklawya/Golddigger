package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ExchangeRepository
import com.example.model.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class AppTab(val title: String, val iconName: String) {
    EXCHANGE("In-Play", "sports"),
    FREE_FIRE("Free Fire", "sports_esports"),
    MATCH_CENTER("Match Center", "analytics"),
    CALCULATOR("Bookie Tools", "calculate"),
    PASSBOOK("My Ledger", "receipt_long"),
    VIP_CLUB("Tips & Help", "stars"),
    ADMIN("Admin Panel", "admin_panel_settings")
}

data class ActiveBetSlip(
    val match: CricketMatch,
    val selectionName: String,
    val marketName: String,
    val betType: BetType,
    val initialOdds: Double,
    val stake: Long = 1000
)

data class CalculatorState(
    val backOdds: String = "1.80",
    val backStake: String = "5000",
    val currentLayOdds: String = "1.40",
    val layStakeResult: Double = 0.0,
    val guaranteedProfit: Double = 0.0,
    val isHedgingProfitable: Boolean = true,
    
    // Fancy calculator
    val sessionRunsOver: String = "175",
    val sessionRunsUnder: String = "172",
    val sessionYesStake: String = "2000",
    val sessionNoStake: String = "2000"
)

data class ExchangeUiState(
    val isLoggedIn: Boolean = false,
    val isAdmin: Boolean = false,
    val currentUsername: String = "",
    val selectedTab: AppTab = AppTab.EXCHANGE,
    val selectedSport: SportType = SportType.CRICKET,
    val searchQuery: String = "",
    val activeBetSlip: ActiveBetSlip? = null,
    val selectedMatchId: String = "m1",
    val isDepositDialogOpen: Boolean = false,
    val isWithdrawDialogOpen: Boolean = false,
    val isPinUnlocked: Boolean = true,
    val enteredPin: String = "",
    val pinError: String? = null,
    val notificationMessage: String? = null,
    val calculatorState: CalculatorState = CalculatorState(),
    
    // Free Fire Tournament State
    val selectedFFTourneyId: String? = null,
    val selectedFFModeFilter: FFTournamentMode = FFTournamentMode.ALL,
    val selectedFFStatusFilter: FFTournamentStatus? = null,
    val isFFRegisterDialogOpen: Boolean = false,
    val isFFRoomCredentialsOpen: Boolean = false,
    val isFFLeaderboardOpen: Boolean = false,
    val isFFHostDialogOpen: Boolean = false,

    // Admin Panel State
    val selectedAdminTab: AdminTab = AdminTab.DASHBOARD,
    val isAdminAuthenticated: Boolean = false,
    val adminSecurityKeyInput: String = "",
    val adminSelectedUserId: String? = null,
    val adminSelectedMatchId: String? = null,
    val isAddMatchDialogOpen: Boolean = false,
    val isAdjustBalanceDialogOpen: Boolean = false,
    val isSettleMatchDialogOpen: Boolean = false,
    val isEditOddsDialogOpen: Boolean = false,
    val isEditFFRoomDialogOpen: Boolean = false
)

class ExchangeViewModel(
    private val repository: ExchangeRepository = ExchangeRepository()
) : ViewModel() {

    val matches = repository.matches
    val userProfile = repository.userProfile
    val userBets = repository.userBets
    val transactions = repository.transactions
    val expertTips = repository.expertTips
    val communityChats = repository.communityChats
    val ffTournaments = repository.ffTournaments

    // Admin State Flows
    val adminStats = repository.adminStats
    val managedUsers = repository.managedUsers
    val financialRequests = repository.financialRequests
    val auditLogs = repository.auditLogs

    private val _uiState = MutableStateFlow(ExchangeUiState())
    val uiState: StateFlow<ExchangeUiState> = _uiState.asStateFlow()

    init {
        // Recalculate default calculator values
        recalculateHedge("1.80", "5000", "1.40")
        
        // Auto live ball ticker simulation loop
        viewModelScope.launch {
            while (true) {
                delay(7000)
                repository.simulateNextBall(_uiState.value.selectedMatchId)
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun selectSport(sport: SportType) {
        _uiState.update { it.copy(selectedSport = sport) }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectMatch(matchId: String) {
        _uiState.update {
            it.copy(
                selectedMatchId = matchId,
                selectedTab = AppTab.MATCH_CENTER
            )
        }
    }

    fun stepNextBall() {
        repository.simulateNextBall(_uiState.value.selectedMatchId)
    }

    fun openBetSlip(
        match: CricketMatch,
        selectionName: String,
        marketName: String,
        betType: BetType,
        odds: Double,
        defaultStake: Long = 1000
    ) {
        _uiState.update {
            it.copy(
                activeBetSlip = ActiveBetSlip(
                    match = match,
                    selectionName = selectionName,
                    marketName = marketName,
                    betType = betType,
                    initialOdds = odds,
                    stake = defaultStake
                )
            )
        }
    }

    fun closeBetSlip() {
        _uiState.update { it.copy(activeBetSlip = null) }
    }

    fun updateBetSlipStake(stake: Long) {
        val slip = _uiState.value.activeBetSlip ?: return
        _uiState.update {
            it.copy(activeBetSlip = slip.copy(stake = stake.coerceAtLeast(100)))
        }
    }

    fun submitCurrentBet() {
        val slip = _uiState.value.activeBetSlip ?: return
        val success = repository.placeBet(
            match = slip.match,
            selectionName = slip.selectionName,
            marketName = slip.marketName,
            betType = slip.betType,
            odds = slip.initialOdds,
            stake = slip.stake
        )

        if (success) {
            _uiState.update {
                it.copy(
                    activeBetSlip = null,
                    notificationMessage = "✅ Bet Placed Successfully! (₹${slip.stake} @ ${slip.initialOdds})"
                )
            }
        } else {
            _uiState.update {
                it.copy(notificationMessage = "❌ Insufficient Wallet Balance for liability!")
            }
        }
    }

    fun cashoutBet(betId: String) {
        repository.cashoutBet(betId)
        _uiState.update {
            it.copy(notificationMessage = "💰 Cashout Processed! PnL credited to wallet.")
        }
    }

    fun openDepositDialog(open: Boolean) {
        _uiState.update { it.copy(isDepositDialogOpen = open) }
    }

    fun openWithdrawDialog(open: Boolean) {
        _uiState.update { it.copy(isWithdrawDialogOpen = open) }
    }

    fun depositFunds(amount: Long, method: String) {
        repository.depositFunds(amount, method)
        _uiState.update {
            it.copy(
                isDepositDialogOpen = false,
                notificationMessage = "✅ Instant Deposit of ₹$amount successful!"
            )
        }
    }

    fun withdrawFunds(amount: Long, destination: String) {
        val success = repository.withdrawFunds(amount, destination)
        _uiState.update {
            it.copy(
                isWithdrawDialogOpen = false,
                notificationMessage = if (success) "✅ Withdrawal request of ₹$amount submitted!" else "❌ Insufficient balance for withdrawal."
            )
        }
    }

    fun postChatMessage(text: String) {
        if (text.isNotBlank()) {
            repository.postChatMessage(text)
        }
    }

    fun dismissNotification() {
        _uiState.update { it.copy(notificationMessage = null) }
    }

    fun togglePinSecurity(enabled: Boolean) {
        repository.togglePinLock(enabled)
    }

    fun checkPin(pin: String) {
        if (pin == userProfile.value.pinCode) {
            _uiState.update { it.copy(isPinUnlocked = true, enteredPin = "", pinError = null) }
        } else {
            _uiState.update { it.copy(pinError = "Invalid Security PIN") }
        }
    }

    // Calculator & Greenbook Math
    fun recalculateHedge(backOddsStr: String, backStakeStr: String, currentLayOddsStr: String) {
        val bOdds = backOddsStr.toDoubleOrNull() ?: 1.0
        val bStake = backStakeStr.toDoubleOrNull() ?: 0.0
        val lOdds = currentLayOddsStr.toDoubleOrNull() ?: 1.0

        if (bOdds > 1.0 && bStake > 0.0 && lOdds > 1.0) {
            // Hedging formula for equal profit on both outcomes:
            // LayStake = (BackOdds * BackStake) / LayOdds
            val layStake = (bOdds * bStake) / lOdds
            val profit = (bOdds - 1.0) * bStake - (lOdds - 1.0) * layStake
            _uiState.update {
                it.copy(
                    calculatorState = it.calculatorState.copy(
                        backOdds = backOddsStr,
                        backStake = backStakeStr,
                        currentLayOdds = currentLayOddsStr,
                        layStakeResult = (layStake * 100).toInt() / 100.0,
                        guaranteedProfit = (profit * 100).toInt() / 100.0,
                        isHedgingProfitable = profit > 0
                    )
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    calculatorState = it.calculatorState.copy(
                        backOdds = backOddsStr,
                        backStake = backStakeStr,
                        currentLayOdds = currentLayOddsStr,
                        layStakeResult = 0.0,
                        guaranteedProfit = 0.0,
                        isHedgingProfitable = false
                    )
                )
            }
        }
    }

    // Free Fire Tournament Actions
    fun selectFFTournament(tourneyId: String) {
        _uiState.update { it.copy(selectedFFTourneyId = tourneyId) }
    }

    fun setFFModeFilter(mode: FFTournamentMode) {
        _uiState.update { it.copy(selectedFFModeFilter = mode) }
    }

    fun setFFStatusFilter(status: FFTournamentStatus?) {
        _uiState.update { it.copy(selectedFFStatusFilter = status) }
    }

    fun openFFRegisterDialog(tourneyId: String) {
        _uiState.update { it.copy(selectedFFTourneyId = tourneyId, isFFRegisterDialogOpen = true) }
    }

    fun closeFFRegisterDialog() {
        _uiState.update { it.copy(isFFRegisterDialogOpen = false) }
    }

    fun confirmFFRegistration(tourneyId: String, ign: String, uid: String, teamName: String?) {
        val success = repository.registerForFFTournament(tourneyId, ign, uid, teamName)
        if (success) {
            _uiState.update {
                it.copy(
                    isFFRegisterDialogOpen = false,
                    notificationMessage = "🎉 Successfully registered for Free Fire Tournament! Room ID will open before start."
                )
            }
        } else {
            _uiState.update {
                it.copy(notificationMessage = "❌ Insufficient wallet balance for entry fee! Please deposit funds.")
            }
        }
    }

    fun openFFRoomCredentials(tourneyId: String) {
        _uiState.update { it.copy(selectedFFTourneyId = tourneyId, isFFRoomCredentialsOpen = true) }
    }

    fun closeFFRoomCredentials() {
        _uiState.update { it.copy(isFFRoomCredentialsOpen = false) }
    }

    fun openFFLeaderboard(tourneyId: String) {
        _uiState.update { it.copy(selectedFFTourneyId = tourneyId, isFFLeaderboardOpen = true) }
    }

    fun closeFFLeaderboard() {
        _uiState.update { it.copy(isFFLeaderboardOpen = false) }
    }

    fun openFFHostDialog(open: Boolean) {
        _uiState.update { it.copy(isFFHostDialogOpen = open) }
    }

    fun hostCustomFFTournament(
        title: String,
        mode: FFTournamentMode,
        map: String,
        entryFee: Long,
        prizePool: Long,
        slots: Int
    ) {
        val newTourney = FreeFireTournament(
            id = "ff_custom_${System.currentTimeMillis() % 100000}",
            title = title,
            subtitle = "Custom Community Tournament • Host: ${userProfile.value.holderName}",
            mode = mode,
            mapName = map,
            prizePool = prizePool,
            firstPrize = (prizePool * 0.5).toLong(),
            secondPrize = (prizePool * 0.3).toLong(),
            thirdPrize = (prizePool * 0.2).toLong(),
            perKillBonus = if (entryFee > 0) (entryFee * 0.3).toLong() else 10,
            entryFee = entryFee,
            slotsTotal = slots,
            slotsFilled = 1,
            status = FFTournamentStatus.REGISTERING,
            startTimeText = "Starting in 30 Mins",
            roomId = "FF-${(100000..999999).random()}",
            roomPassword = "BOOYAH_${(100..999).random()}",
            isUserRegistered = true,
            registeredPlayerName = userProfile.value.holderName,
            registeredPlayerUid = "99410823"
        )
        repository.createCustomFFTournament(newTourney)
        _uiState.update {
            it.copy(
                isFFHostDialogOpen = false,
                notificationMessage = "🔥 Custom Free Fire Tournament '$title' Created Successfully!"
            )
        }
    }

    // ==================== ADMIN ACTIONS ====================
    fun selectAdminTab(tab: AdminTab) {
        _uiState.update { it.copy(selectedAdminTab = tab) }
    }

    fun openAdminAddMatchDialog(open: Boolean) {
        _uiState.update { it.copy(isAddMatchDialogOpen = open) }
    }

    fun openAdminAdjustBalanceDialog(userId: String?) {
        _uiState.update { it.copy(isAdjustBalanceDialogOpen = userId != null, adminSelectedUserId = userId) }
    }

    fun openAdminSettleMatchDialog(matchId: String?) {
        _uiState.update { it.copy(isSettleMatchDialogOpen = matchId != null, adminSelectedMatchId = matchId) }
    }

    fun openAdminEditOddsDialog(matchId: String?) {
        _uiState.update { it.copy(isEditOddsDialogOpen = matchId != null, adminSelectedMatchId = matchId) }
    }

    fun openAdminEditFFRoomDialog(tourneyId: String?) {
        _uiState.update { it.copy(isEditFFRoomDialogOpen = tourneyId != null, selectedFFTourneyId = tourneyId) }
    }

    fun approveDepositOrWithdraw(reqId: String) {
        val success = repository.approveFinancialRequest(reqId)
        if (success) {
            _uiState.update { it.copy(notificationMessage = "✅ Financial Request $reqId Approved & Settled Successfully!") }
        }
    }

    fun rejectDepositOrWithdraw(reqId: String, reason: String) {
        val success = repository.rejectFinancialRequest(reqId, reason)
        if (success) {
            _uiState.update { it.copy(notificationMessage = "❌ Financial Request $reqId has been Rejected.") }
        }
    }

    fun toggleUserBlock(userId: String) {
        repository.toggleUserBlockStatus(userId)
        _uiState.update { it.copy(notificationMessage = "User status updated successfully.") }
    }

    fun toggleUserBetting(userId: String) {
        repository.toggleUserBettingSuspension(userId)
        _uiState.update { it.copy(notificationMessage = "User betting status toggled.") }
    }

    fun adjustUserWalletBalance(userId: String, delta: Long, reason: String) {
        repository.adjustUserBalance(userId, delta, reason)
        _uiState.update {
            it.copy(
                isAdjustBalanceDialogOpen = false,
                adminSelectedUserId = null,
                notificationMessage = "💰 User wallet adjusted by ₹$delta ($reason)"
            )
        }
    }

    fun updateMatchOddsAdmin(matchId: String, teamABack: Double, teamALay: Double, teamBBack: Double, teamBLay: Double) {
        repository.updateMatchOddsByAdmin(matchId, teamABack, teamALay, teamBBack, teamBLay)
        _uiState.update {
            it.copy(
                isEditOddsDialogOpen = false,
                adminSelectedMatchId = null,
                notificationMessage = "⚡ Live odds updated on match $matchId"
            )
        }
    }

    fun setMatchStatusAdmin(matchId: String, status: MatchStatus) {
        repository.updateMatchStatusByAdmin(matchId, status)
        _uiState.update { it.copy(notificationMessage = "Match status switched to ${status.name}") }
    }

    fun settleMatchResultAdmin(matchId: String, winningTeam: String) {
        repository.settleMatchResult(matchId, winningTeam)
        _uiState.update {
            it.copy(
                isSettleMatchDialogOpen = false,
                adminSelectedMatchId = null,
                notificationMessage = "🏆 Match $matchId Settled. Winner: $winningTeam. Bets Paid Out!"
            )
        }
    }

    fun addNewFixtureAdmin(
        tournament: String,
        teamA: String,
        teamAShort: String,
        teamAFlag: String,
        teamB: String,
        teamBShort: String,
        teamBFlag: String,
        venue: String,
        oddsA: Double,
        oddsB: Double
    ) {
        val newMatch = CricketMatch(
            id = "m_admin_${System.currentTimeMillis() % 100000}",
            sport = SportType.CRICKET,
            tournament = tournament,
            teamA = teamA,
            teamAShort = teamAShort,
            teamAFlag = teamAFlag,
            teamB = teamB,
            teamBShort = teamBShort,
            teamBFlag = teamBFlag,
            teamAScore = "Yet to bat",
            teamAOvers = "0.0",
            teamBScore = "Yet to bat",
            teamBOvers = "0.0",
            status = MatchStatus.UPCOMING,
            statusMessage = "Fixture Created by Bookmaker Desk",
            venue = venue,
            pitchReport = "Standard balanced surface with dry bounce.",
            currentRunRate = 0.0,
            matchOdds = MatchOdds(
                teamABack = oddsA,
                teamALay = oddsA + 0.04,
                teamBBack = oddsB,
                teamBLay = oddsB + 0.04
            ),
            fancyMarkets = listOf(
                FancyMarket(id = "f_admin_1", title = "1st Innings 6 Over Session", category = "Session", yesScore = 52, noScore = 50),
                FancyMarket(id = "f_admin_2", title = "Match Total Sixes", category = "Special", yesScore = 14, noScore = 13)
            ),
            recentBalls = emptyList(),
            tossInfo = "Toss Scheduled before start",
            totalMatchedVolume = "₹10.0L"
        )
        repository.addNewMatch(newMatch)
        _uiState.update {
            it.copy(
                isAddMatchDialogOpen = false,
                notificationMessage = "🏏 Fixture '$teamA vs $teamB' Published to Exchange!"
            )
        }
    }

    fun updateFFRoomAdmin(tourneyId: String, roomId: String, pass: String) {
        repository.updateFFTournamentRoom(tourneyId, roomId, pass)
        _uiState.update {
            it.copy(
                isEditFFRoomDialogOpen = false,
                selectedFFTourneyId = null,
                notificationMessage = "🎮 Room Credentials Updated (ID: $roomId)"
            )
        }
    }

    fun updateFFStatusAdmin(tourneyId: String, status: FFTournamentStatus) {
        repository.updateFFTournamentStatus(tourneyId, status)
        _uiState.update { it.copy(notificationMessage = "Free Fire Tournament status changed to ${status.name}") }
    }

    fun verifyAdminCredentials(adminId: String, pass: String): Boolean {
        return adminId.trim() == "7717753123" && pass.trim() == "TOXIC12"
    }

    fun login(isAdmin: Boolean, username: String) {
        _uiState.update {
            it.copy(
                isLoggedIn = true,
                isAdmin = isAdmin,
                isAdminAuthenticated = isAdmin,
                currentUsername = username,
                selectedTab = if (isAdmin) AppTab.ADMIN else AppTab.EXCHANGE,
                notificationMessage = if (isAdmin) "🛡️ Master Admin Desk Authenticated" else "Welcome back, $username!"
            )
        }
    }

    fun register(fullName: String, phone: String, pass: String) {
        _uiState.update {
            it.copy(
                isLoggedIn = true,
                isAdmin = false,
                isAdminAuthenticated = false,
                currentUsername = fullName,
                selectedTab = AppTab.EXCHANGE,
                notificationMessage = "🎉 Account Created Successfully! Welcome to Cricket & FF Arena."
            )
        }
    }

    fun logout() {
        _uiState.update {
            it.copy(
                isLoggedIn = false,
                isAdmin = false,
                isAdminAuthenticated = false,
                selectedTab = AppTab.EXCHANGE,
                notificationMessage = "Logged out successfully"
            )
        }
    }
}
