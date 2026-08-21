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
    VIP_CLUB("Tips & Help", "stars")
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
    val isFFHostDialogOpen: Boolean = false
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
}
