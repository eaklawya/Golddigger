package com.example.data

import com.example.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID
import kotlin.random.Random

class ExchangeRepository {

    private val _matches = MutableStateFlow<List<CricketMatch>>(getInitialMatches())
    val matches: StateFlow<List<CricketMatch>> = _matches.asStateFlow()

    private val _userProfile = MutableStateFlow(
        UserProfile(
            accountId = "RB-VIP-99410",
            holderName = "Premium Member",
            tier = "VIP PLATINUM",
            balance = 85000,
            totalExposure = 5000,
            totalPnl = 34500,
            totalBetsCount = 12,
            winRate = 75,
            pinCode = "1234",
            isPinLockEnabled = false
        )
    )
    val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

    private val _userBets = MutableStateFlow<List<UserBet>>(getInitialBets())
    val userBets: StateFlow<List<UserBet>> = _userBets.asStateFlow()

    private val _transactions = MutableStateFlow<List<WalletTransaction>>(getInitialTransactions())
    val transactions: StateFlow<List<WalletTransaction>> = _transactions.asStateFlow()

    private val _expertTips = MutableStateFlow<List<ExpertPrediction>>(getInitialTips())
    val expertTips: StateFlow<List<ExpertPrediction>> = _expertTips.asStateFlow()

    private val _communityChats = MutableStateFlow<List<CommunityChat>>(getInitialChats())
    val communityChats: StateFlow<List<CommunityChat>> = _communityChats.asStateFlow()

    private val _ffTournaments = MutableStateFlow<List<FreeFireTournament>>(getInitialFFTournaments())
    val ffTournaments: StateFlow<List<FreeFireTournament>> = _ffTournaments.asStateFlow()

    // Admin State Management
    private val _adminStats = MutableStateFlow(AdminSystemStats())
    val adminStats: StateFlow<AdminSystemStats> = _adminStats.asStateFlow()

    private val _managedUsers = MutableStateFlow<List<ManagedUser>>(getInitialManagedUsers())
    val managedUsers: StateFlow<List<ManagedUser>> = _managedUsers.asStateFlow()

    private val _financialRequests = MutableStateFlow<List<FinancialRequest>>(getInitialFinancialRequests())
    val financialRequests: StateFlow<List<FinancialRequest>> = _financialRequests.asStateFlow()

    private val _auditLogs = MutableStateFlow<List<AdminAuditLog>>(getInitialAuditLogs())
    val auditLogs: StateFlow<List<AdminAuditLog>> = _auditLogs.asStateFlow()

    fun approveFinancialRequest(requestId: String): Boolean {
        val req = _financialRequests.value.find { it.id == requestId } ?: return false
        if (req.status != RequestStatus.PENDING) return false

        _financialRequests.update { list ->
            list.map {
                if (it.id == requestId) it.copy(status = RequestStatus.APPROVED, remarks = "Approved by Admin") else it
            }
        }

        if (req.type == FinancialRequestType.DEPOSIT) {
            // Update user balance
            _managedUsers.update { users ->
                users.map { u ->
                    if (u.id == req.userId) u.copy(balance = u.balance + req.amount, totalDeposit = u.totalDeposit + req.amount) else u
                }
            }
            if (req.userId == _userProfile.value.accountId) {
                _userProfile.update { it.copy(balance = it.balance + req.amount) }
            }
        }

        logAudit("FINANCE_APPROVE", req.id, "Approved ${req.type.name} of ₹${req.amount} for ${req.username}")
        return true
    }

    fun rejectFinancialRequest(requestId: String, reason: String): Boolean {
        val req = _financialRequests.value.find { it.id == requestId } ?: return false
        if (req.status != RequestStatus.PENDING) return false

        _financialRequests.update { list ->
            list.map {
                if (it.id == requestId) it.copy(status = RequestStatus.REJECTED, remarks = reason) else it
            }
        }

        // If rejection is for withdrawal, refund the user
        if (req.type == FinancialRequestType.WITHDRAWAL) {
            _managedUsers.update { users ->
                users.map { u ->
                    if (u.id == req.userId) u.copy(balance = u.balance + req.amount) else u
                }
            }
            if (req.userId == _userProfile.value.accountId) {
                _userProfile.update { it.copy(balance = it.balance + req.amount) }
            }
        }

        logAudit("FINANCE_REJECT", req.id, "Rejected ${req.type.name} of ₹${req.amount} (${req.username}). Reason: $reason")
        return true
    }

    fun toggleUserBlockStatus(userId: String) {
        _managedUsers.update { users ->
            users.map { u ->
                if (u.id == userId) {
                    val newBlocked = !u.isBlocked
                    logAudit("USER_STATUS_CHANGE", u.id, "User ${u.username} blocked status changed to $newBlocked")
                    u.copy(isBlocked = newBlocked)
                } else u
            }
        }
    }

    fun toggleUserBettingSuspension(userId: String) {
        _managedUsers.update { users ->
            users.map { u ->
                if (u.id == userId) {
                    val newSuspended = !u.isBettingSuspended
                    logAudit("BETTING_SUSPENSION", u.id, "User ${u.username} betting suspended: $newSuspended")
                    u.copy(isBettingSuspended = newSuspended)
                } else u
            }
        }
    }

    fun adjustUserBalance(userId: String, amountDelta: Long, reason: String) {
        _managedUsers.update { users ->
            users.map { u ->
                if (u.id == userId) {
                    val newBal = (u.balance + amountDelta).coerceAtLeast(0)
                    logAudit("ADMIN_BALANCE_ADJUST", u.id, "Adjusted balance by ₹$amountDelta. Reason: $reason. New balance: ₹$newBal")
                    u.copy(balance = newBal)
                } else u
            }
        }
        if (userId == _userProfile.value.accountId) {
            _userProfile.update { it.copy(balance = (it.balance + amountDelta).coerceAtLeast(0)) }
        }
    }

    fun updateMatchOddsByAdmin(matchId: String, teamABack: Double, teamALay: Double, teamBBack: Double, teamBLay: Double) {
        _matches.update { list ->
            list.map { m ->
                if (m.id == matchId) {
                    logAudit("ADMIN_ODDS_UPDATE", matchId, "Adjusted market odds for ${m.teamA} vs ${m.teamB}")
                    m.copy(
                        matchOdds = m.matchOdds.copy(
                            teamABack = teamABack,
                            teamALay = teamALay,
                            teamBBack = teamBBack,
                            teamBLay = teamBLay
                        )
                    )
                } else m
            }
        }
    }

    fun updateMatchStatusByAdmin(matchId: String, newStatus: MatchStatus) {
        _matches.update { list ->
            list.map { m ->
                if (m.id == matchId) {
                    logAudit("MATCH_STATUS_CHANGE", matchId, "Changed match status of ${m.teamA} vs ${m.teamB} to ${newStatus.name}")
                    m.copy(status = newStatus)
                } else m
            }
        }
    }

    fun settleMatchResult(matchId: String, winningTeam: String) {
        // Settle all open bets on this match
        val openBets = _userBets.value.filter { it.matchId == matchId && it.status == BetStatus.OPEN }
        var totalWonPnl = 0L

        _userBets.update { list ->
            list.map { bet ->
                if (bet.matchId == matchId && bet.status == BetStatus.OPEN) {
                    val isWinner = bet.selectionName.contains(winningTeam, ignoreCase = true)
                    if (isWinner) {
                        val profit = bet.potentialProfit
                        totalWonPnl += (profit + bet.liability)
                        bet.copy(status = BetStatus.WON, settledPnl = profit)
                    } else {
                        bet.copy(status = BetStatus.LOST, settledPnl = -bet.liability)
                    }
                } else bet
            }
        }

        if (totalWonPnl > 0) {
            _userProfile.update {
                it.copy(
                    balance = it.balance + totalWonPnl,
                    totalPnl = it.totalPnl + totalWonPnl
                )
            }
        }

        _matches.update { list ->
            list.map { m ->
                if (m.id == matchId) {
                    m.copy(status = MatchStatus.COMPLETED, statusMessage = "Match Ended: $winningTeam won the match")
                } else m
            }
        }

        logAudit("SETTLE_MATCH", matchId, "Settled match result. Winner: $winningTeam. Settled ${openBets.size} bets.")
    }

    fun addNewMatch(newMatch: CricketMatch) {
        _matches.update { listOf(newMatch) + it }
        logAudit("ADD_MATCH", newMatch.id, "Added new fixture: ${newMatch.teamA} vs ${newMatch.teamB}")
    }

    fun updateFFTournamentRoom(tourneyId: String, roomId: String, password: String) {
        _ffTournaments.update { list ->
            list.map { t ->
                if (t.id == tourneyId) {
                    t.copy(roomId = roomId, roomPassword = password)
                } else t
            }
        }
        logAudit("FF_ROOM_UPDATE", tourneyId, "Updated Room ID to $roomId and Pass to $password")
    }

    fun updateFFTournamentStatus(tourneyId: String, status: FFTournamentStatus) {
        _ffTournaments.update { list ->
            list.map { t ->
                if (t.id == tourneyId) {
                    t.copy(status = status)
                } else t
            }
        }
        logAudit("FF_STATUS_UPDATE", tourneyId, "Updated tournament status to ${status.name}")
    }

    private fun logAudit(action: String, target: String, details: String) {
        val newLog = AdminAuditLog(
            id = "LOG-${UUID.randomUUID().toString().take(6).uppercase()}",
            action = action,
            target = target,
            details = details,
            timestamp = "Just now"
        )
        _auditLogs.update { (listOf(newLog) + it).take(50) }
    }

    fun registerForFFTournament(tournamentId: String, ign: String, uid: String, teamName: String?): Boolean {
        val tournament = _ffTournaments.value.find { it.id == tournamentId } ?: return false
        val currentBalance = _userProfile.value.balance

        if (tournament.entryFee > 0 && currentBalance < tournament.entryFee) {
            return false
        }

        // Deduct entry fee if > 0
        if (tournament.entryFee > 0) {
            val newBalance = currentBalance - tournament.entryFee
            _userProfile.update { it.copy(balance = newBalance) }
            val tx = WalletTransaction(
                id = "TX-FF-${System.currentTimeMillis() % 100000}",
                type = TransactionType.WITHDRAWAL,
                amount = tournament.entryFee,
                referenceId = "ENTRY-${tournament.id.uppercase()}",
                description = "Free Fire Tournament Entry: ${tournament.title}",
                balanceAfter = newBalance
            )
            _transactions.update { listOf(tx) + it }
        }

        _ffTournaments.update { list ->
            list.map { tourney ->
                if (tourney.id == tournamentId) {
                    val updatedSlots = (tourney.slotsFilled + 1).coerceAtMost(tourney.slotsTotal)
                    tourney.copy(
                        isUserRegistered = true,
                        slotsFilled = updatedSlots,
                        registeredPlayerName = ign,
                        registeredPlayerUid = uid,
                        registeredTeamName = teamName ?: ign
                    )
                } else {
                    tourney
                }
            }
        }
        return true
    }

    fun createCustomFFTournament(newTourney: FreeFireTournament) {
        _ffTournaments.update { listOf(newTourney) + it }
    }

    // Interactive Ball Simulator
    fun simulateNextBall(matchId: String) {
        _matches.update { list ->
            list.map { match ->
                if (match.id == matchId && match.status == MatchStatus.LIVE) {
                    val currentOverInt = match.teamAOvers.substringBefore(".").toIntOrNull() ?: 17
                    val currentBallInt = match.teamAOvers.substringAfter(".", "0").toIntOrNull() ?: 3
                    
                    val outcomes = listOf(
                        Triple(0, false, "Good length ball on off stump, defended solidly to mid-off."),
                        Triple(1, false, "Pushed into the gap at deep cover for a quick single."),
                        Triple(2, false, "Whipped off the pads towards deep midwicket, sharp running for two."),
                        Triple(4, true, "CRACKING SHOT! Swept powerfully behind square for FOUR!"),
                        Triple(6, true, "MAXIMUM! Lofted clean over long-on into the top tier for SIX!"),
                        Triple(1, false, "Edge lands softly in vacant gully area, batsmen scamper single."),
                        Triple(0, false, "WICKET! Bowled him! Yorker sneaks through the gate! (W)")
                    )
                    val outcome = outcomes.random()
                    val isWicket = outcome.third.contains("WICKET")
                    val isFour = outcome.first == 4
                    val isSix = outcome.first == 6
                    val runs = outcome.first

                    val newBallInt = if (currentBallInt >= 5) 0 else currentBallInt + 1
                    val newOverInt = if (currentBallInt >= 5) currentOverInt + 1 else currentOverInt
                    val newOversStr = "$newOverInt.$newBallInt"

                    val currentScoreParts = match.teamAScore.split("/")
                    val currentRuns = currentScoreParts.getOrNull(0)?.toIntOrNull() ?: 182
                    val currentWickets = currentScoreParts.getOrNull(1)?.toIntOrNull() ?: 3

                    val newRuns = currentRuns + runs
                    val newWickets = if (isWicket) (currentWickets + 1).coerceAtMost(10) else currentWickets
                    val newScoreStr = "$newRuns/$newWickets"

                    val newBallEvent = BallEvent(
                        over = newOverInt,
                        ball = if (newBallInt == 0) 6 else newBallInt,
                        runs = runs,
                        isWicket = isWicket,
                        isFour = isFour,
                        isSix = isSix,
                        batsman = match.striker?.name ?: "V. Kohli",
                        bowler = match.bowler?.name ?: "M. Starc",
                        commentary = outcome.third
                    )

                    val updatedRecentBalls = (listOf(newBallEvent) + match.recentBalls).take(12)

                    // Shift odds slightly
                    val oddsShift = (Random.nextDouble(-0.04, 0.04))
                    val newTeamABack = ((match.matchOdds.teamABack + (if (isWicket) 0.08 else -0.04) + oddsShift).coerceIn(1.10, 5.00))
                    val newTeamALay = (newTeamABack + 0.02)
                    val newTeamBBack = ((3.00 - (newTeamABack - 1.0)).coerceIn(1.15, 6.50))
                    val newTeamBLay = (newTeamBBack + 0.02)

                    val updatedOdds = match.matchOdds.copy(
                        teamABack = String.format("%.2f", newTeamABack).toDouble(),
                        teamALay = String.format("%.2f", newTeamALay).toDouble(),
                        teamBBack = String.format("%.2f", newTeamBBack).toDouble(),
                        teamBLay = String.format("%.2f", newTeamBLay).toDouble()
                    )

                    val updatedStriker = match.striker?.let {
                        if (isWicket) {
                            it.copy(name = "H. Pandya", runs = 0, balls = 0, fours = 0, sixes = 0)
                        } else {
                            it.copy(
                                runs = it.runs + runs,
                                balls = it.balls + 1,
                                fours = it.fours + (if (isFour) 1 else 0),
                                sixes = it.sixes + (if (isSix) 1 else 0)
                            )
                        }
                    }

                    match.copy(
                        teamAScore = newScoreStr,
                        teamAOvers = newOversStr,
                        matchOdds = updatedOdds,
                        recentBalls = updatedRecentBalls,
                        striker = updatedStriker,
                        currentRunRate = (newRuns.toDouble() / (newOverInt + newBallInt / 6.0).coerceAtLeast(1.0) * 10).toInt() / 10.0
                    )
                } else match
            }
        }
    }

    fun placeBet(
        match: CricketMatch,
        selectionName: String,
        marketName: String,
        betType: BetType,
        odds: Double,
        stake: Long
    ): Boolean {
        val liability = if (betType == BetType.BACK) stake else ((odds - 1.0) * stake).toLong()
        val potentialProfit = if (betType == BetType.BACK) ((odds - 1.0) * stake).toLong() else stake

        val currentProfile = _userProfile.value
        if (currentProfile.balance < liability) {
            return false
        }

        val newBalance = currentProfile.balance - liability
        val newExposure = currentProfile.totalExposure + liability

        _userProfile.update {
            it.copy(
                balance = newBalance,
                totalExposure = newExposure,
                totalBetsCount = it.totalBetsCount + 1
            )
        }

        val bet = UserBet(
            id = "BET-" + UUID.randomUUID().toString().take(8).uppercase(),
            matchId = match.id,
            matchTitle = "${match.teamA} vs ${match.teamB}",
            selectionName = selectionName,
            marketName = marketName,
            betType = betType,
            odds = odds,
            stake = stake,
            potentialProfit = potentialProfit,
            liability = liability,
            status = BetStatus.OPEN
        )

        _userBets.update { listOf(bet) + it }

        val tx = WalletTransaction(
            id = "TX-" + UUID.randomUUID().toString().take(8).uppercase(),
            type = TransactionType.BET_LOST, // Ledger debit
            amount = liability,
            referenceId = bet.id,
            description = "Placed ${betType.name} bet on $selectionName @ $odds",
            balanceAfter = newBalance
        )
        _transactions.update { listOf(tx) + it }

        return true
    }

    fun cashoutBet(betId: String) {
        val bet = _userBets.value.find { it.id == betId } ?: return
        if (bet.status != BetStatus.OPEN) return

        val cashoutReturn = (bet.liability + bet.potentialProfit * 0.75).toLong()
        val profit = (cashoutReturn - bet.liability)

        _userBets.update { list ->
            list.map {
                if (it.id == betId) it.copy(status = BetStatus.CASHOUT, settledPnl = profit) else it
            }
        }

        _userProfile.update {
            it.copy(
                balance = it.balance + cashoutReturn,
                totalExposure = (it.totalExposure - bet.liability).coerceAtLeast(0),
                totalPnl = it.totalPnl + profit
            )
        }

        val tx = WalletTransaction(
            id = "TX-" + UUID.randomUUID().toString().take(8).uppercase(),
            type = TransactionType.CASHOUT_CREDIT,
            amount = cashoutReturn,
            referenceId = bet.id,
            description = "Cashout Greenbook return on ${bet.selectionName}",
            balanceAfter = _userProfile.value.balance
        )
        _transactions.update { listOf(tx) + it }
    }

    fun depositFunds(amount: Long, method: String) {
        val newBalance = _userProfile.value.balance + amount
        _userProfile.update { it.copy(balance = newBalance) }

        val tx = WalletTransaction(
            id = "DEP-" + UUID.randomUUID().toString().take(8).uppercase(),
            type = TransactionType.DEPOSIT,
            amount = amount,
            referenceId = "UPI-REF-${Random.nextInt(100000, 999999)}",
            description = "Instant Deposit via $method",
            balanceAfter = newBalance
        )
        _transactions.update { listOf(tx) + it }
    }

    fun withdrawFunds(amount: Long, upiOrBank: String): Boolean {
        if (_userProfile.value.balance < amount) return false
        val newBalance = _userProfile.value.balance - amount
        _userProfile.update { it.copy(balance = newBalance) }

        val tx = WalletTransaction(
            id = "WDR-" + UUID.randomUUID().toString().take(8).uppercase(),
            type = TransactionType.WITHDRAWAL,
            amount = amount,
            referenceId = "PAYOUT-REF-${Random.nextInt(100000, 999999)}",
            description = "Fast Withdrawal to $upiOrBank",
            balanceAfter = newBalance
        )
        _transactions.update { listOf(tx) + it }
        return true
    }

    fun postChatMessage(userText: String) {
        val newMsg = CommunityChat(
            id = UUID.randomUUID().toString(),
            senderName = _userProfile.value.holderName,
            badge = "VIP MEMBER",
            message = userText,
            time = "Just now",
            isAgent = false
        )
        _communityChats.update { listOf(newMsg) + it }
    }

    fun togglePinLock(enabled: Boolean) {
        _userProfile.update { it.copy(isPinLockEnabled = enabled) }
    }

    fun toggleSound(enabled: Boolean) {
        _userProfile.update { it.copy(isSoundEffectsEnabled = enabled) }
    }

    private fun getInitialMatches(): List<CricketMatch> {
        return listOf(
            CricketMatch(
                id = "m1",
                sport = SportType.CRICKET,
                tournament = "T20 International Cup Final",
                teamA = "India",
                teamAShort = "IND",
                teamAFlag = "🇮🇳",
                teamB = "Australia",
                teamBShort = "AUS",
                teamBFlag = "🇦🇺",
                teamAScore = "194/3",
                teamAOvers = "18.2",
                teamBScore = "Yet to bat",
                teamBOvers = "20.0",
                status = MatchStatus.LIVE,
                statusMessage = "IND 194/3 (18.2 ov) - Projected: 218",
                venue = "Narendra Modi Stadium, Ahmedabad",
                pitchReport = "Hard batting track with excellent bounce. High scoring venue.",
                currentRunRate = 10.58,
                matchOdds = MatchOdds(
                    teamABack = 1.44,
                    teamALay = 1.46,
                    teamBBack = 3.25,
                    teamBLay = 3.30,
                    teamABackVolume = "48.2L",
                    teamALayVolume = "22.5L",
                    teamBBackVolume = "18.4L",
                    teamBLayVolume = "9.1L"
                ),
                fancyMarkets = listOf(
                    FancyMarket(
                        id = "f1",
                        title = "20 Over Total IND",
                        category = "Session",
                        yesScore = 212,
                        noScore = 210,
                        yesRate = 100.0,
                        noRate = 100.0
                    ),
                    FancyMarket(
                        id = "f2",
                        title = "V. Kohli 75 Runs",
                        category = "Player Runs",
                        yesScore = 75,
                        noScore = 74,
                        yesRate = 95.0,
                        noRate = 105.0
                    ),
                    FancyMarket(
                        id = "f3",
                        title = "Fall of 4th Wkt IND",
                        category = "Wickets",
                        yesScore = 205,
                        noScore = 202
                    ),
                    FancyMarket(
                        id = "f4",
                        title = "Total Match Sixes",
                        category = "Special",
                        yesScore = 18,
                        noScore = 17
                    )
                ),
                recentBalls = listOf(
                    BallEvent(18, 2, 4, isFour = true, batsman = "V. Kohli", bowler = "M. Starc", commentary = "FOUR! Pierces backward point with surgical precision!"),
                    BallEvent(18, 1, 1, batsman = "H. Pandya", bowler = "M. Starc", commentary = "Full on off stump, punched to long-off for a single."),
                    BallEvent(17, 6, 6, isSix = true, batsman = "V. Kohli", bowler = "P. Cummins", commentary = "SIX! Into the stands over mid-wicket! Majestic whip!"),
                    BallEvent(17, 5, 2, batsman = "V. Kohli", bowler = "P. Cummins", commentary = "Steered towards third man, brilliant running between wickets."),
                    BallEvent(17, 4, 1, batsman = "H. Pandya", bowler = "P. Cummins", commentary = "Slow bouncer, pulled down to deep backward square."),
                    BallEvent(17, 3, 0, batsman = "H. Pandya", bowler = "P. Cummins", commentary = "Beaten outside off with a cutter.")
                ),
                striker = BatterStats("V. Kohli", runs = 72, balls = 41, fours = 7, sixes = 3, isStriker = true),
                nonStriker = BatterStats("H. Pandya", runs = 28, balls = 14, fours = 2, sixes = 2),
                bowler = BowlerStats("M. Starc", overs = 3.2, maidens = 0, runs = 38, wickets = 1),
                tossInfo = "Australia won the toss and elected to field first",
                totalMatchedVolume = "₹8.4 Cr"
            ),
            CricketMatch(
                id = "m2",
                sport = SportType.CRICKET,
                tournament = "Indian Premier League 2026",
                teamA = "Chennai Super Kings",
                teamAShort = "CSK",
                teamAFlag = "🦁",
                teamB = "Mumbai Indians",
                teamBShort = "MI",
                teamBFlag = "⚡",
                teamAScore = "178/6",
                teamAOvers = "20.0",
                teamBScore = "142/4",
                teamBOvers = "15.4",
                status = MatchStatus.LIVE,
                statusMessage = "MI need 37 runs in 26 balls (RRR: 8.54)",
                venue = "M. A. Chidambaram Stadium, Chepauk",
                pitchReport = "Turning surface with grip for spinners in middle overs.",
                currentRunRate = 9.06,
                requiredRunRate = 8.54,
                target = 179,
                matchOdds = MatchOdds(
                    teamABack = 2.10,
                    teamALay = 2.14,
                    teamBBack = 1.90,
                    teamBLay = 1.94,
                    teamABackVolume = "35.1L",
                    teamALayVolume = "28.0L",
                    teamBBackVolume = "42.3L",
                    teamBLayVolume = "19.8L"
                ),
                fancyMarkets = listOf(
                    FancyMarket(
                        id = "f5",
                        title = "MI 16 Over Total",
                        category = "Session",
                        yesScore = 148,
                        noScore = 145
                    ),
                    FancyMarket(
                        id = "f6",
                        title = "S. Yadav 50 Runs",
                        category = "Player Runs",
                        yesScore = 50,
                        noScore = 49
                    )
                ),
                recentBalls = listOf(
                    BallEvent(15, 4, 1, batsman = "S. Yadav", bowler = "R. Jadeja", commentary = "Tapped gently to mid-wicket for one."),
                    BallEvent(15, 3, 4, isFour = true, batsman = "S. Yadav", bowler = "R. Jadeja", commentary = "Inside out over extra cover for FOUR! Classic SKY."),
                    BallEvent(15, 2, 0, batsman = "S. Yadav", bowler = "R. Jadeja", commentary = "Flatter delivery, blocked back to the bowler.")
                ),
                striker = BatterStats("S. Yadav", runs = 48, balls = 26, fours = 5, sixes = 2, isStriker = true),
                nonStriker = BatterStats("T. Varma", runs = 31, balls = 22, fours = 3, sixes = 1),
                bowler = BowlerStats("R. Jadeja", overs = 3.4, maidens = 0, runs = 27, wickets = 1),
                tossInfo = "CSK won toss and batted first",
                totalMatchedVolume = "₹12.2 Cr"
            ),
            CricketMatch(
                id = "m3",
                sport = SportType.CRICKET,
                tournament = "T20 Super League",
                teamA = "Royal Challengers",
                teamAShort = "RCB",
                teamAFlag = "🔴",
                teamB = "Kolkata Knight Riders",
                teamBShort = "KKR",
                teamBFlag = "💜",
                teamAScore = "Upcoming",
                teamAOvers = "0.0",
                teamBScore = "Upcoming",
                teamBOvers = "0.0",
                status = MatchStatus.UPCOMING,
                statusMessage = "Starts Today @ 7:30 PM IST",
                venue = "M. Chinnaswamy Stadium, Bengaluru",
                pitchReport = "True batting paradise with short boundaries. Expect 200+ scores.",
                currentRunRate = 0.0,
                matchOdds = MatchOdds(
                    teamABack = 1.85,
                    teamALay = 1.88,
                    teamBBack = 2.15,
                    teamBLay = 2.20
                ),
                fancyMarkets = listOf(
                    FancyMarket(
                        id = "f7",
                        title = "1st Innings 6 Over Session",
                        category = "Session",
                        yesScore = 58,
                        noScore = 56
                    )
                ),
                recentBalls = emptyList(),
                tossInfo = "Toss at 7:00 PM IST",
                totalMatchedVolume = "₹3.1 Cr"
            ),
            CricketMatch(
                id = "m4",
                sport = SportType.FOOTBALL,
                tournament = "UEFA Champions League",
                teamA = "Real Madrid",
                teamAShort = "RMA",
                teamAFlag = "👑",
                teamB = "Manchester City",
                teamBShort = "MCI",
                teamBFlag = "🔷",
                teamAScore = "2",
                teamAOvers = "78'",
                teamBScore = "2",
                teamBOvers = "78'",
                status = MatchStatus.LIVE,
                statusMessage = "2 - 2 (78th Minute) - High Tempo",
                venue = "Santiago Bernabéu, Madrid",
                pitchReport = "Perfect pristine turf under clear skies.",
                currentRunRate = 0.0,
                matchOdds = MatchOdds(
                    teamABack = 2.80,
                    teamALay = 2.90,
                    teamBBack = 2.65,
                    teamBLay = 2.75,
                    drawBack = 2.20,
                    drawLay = 2.26
                ),
                fancyMarkets = listOf(
                    FancyMarket(
                        id = "f8",
                        title = "Over 4.5 Total Goals",
                        category = "Goals",
                        yesScore = 5,
                        noScore = 4
                    )
                ),
                recentBalls = emptyList(),
                totalMatchedVolume = "₹5.6 Cr"
            ),
            CricketMatch(
                id = "m5",
                sport = SportType.TENNIS,
                tournament = "Wimbledon Men's Championship",
                teamA = "C. Alcaraz",
                teamAShort = "ALC",
                teamAFlag = "🇪🇸",
                teamB = "N. Djokovic",
                teamBShort = "DJO",
                teamBFlag = "🇷🇸",
                teamAScore = "6 4 3*",
                teamAOvers = "Set 3",
                teamBScore = "3 6 4",
                teamBOvers = "Set 3",
                status = MatchStatus.LIVE,
                statusMessage = "Set 3 (3-4, 40-30 Djokovic to serve)",
                venue = "Centre Court, London",
                pitchReport = "Grass Court, fast surface favoring aggressive baseline play.",
                currentRunRate = 0.0,
                matchOdds = MatchOdds(
                    teamABack = 1.95,
                    teamALay = 1.98,
                    teamBBack = 1.95,
                    teamBLay = 1.98
                ),
                fancyMarkets = listOf(
                    FancyMarket(
                        id = "f9",
                        title = "Set 3 Total Games Over 10.5",
                        category = "Games",
                        yesScore = 11,
                        noScore = 10
                    )
                ),
                recentBalls = emptyList(),
                totalMatchedVolume = "₹2.9 Cr"
            )
        )
    }

    private fun getInitialBets(): List<UserBet> {
        return listOf(
            UserBet(
                id = "BET-89412A",
                matchId = "m1",
                matchTitle = "India vs Australia",
                selectionName = "India (Match Winner)",
                marketName = "Match Odds",
                betType = BetType.BACK,
                odds = 1.48,
                stake = 5000,
                potentialProfit = 2400,
                liability = 5000,
                status = BetStatus.OPEN
            ),
            UserBet(
                id = "BET-77291B",
                matchId = "m2",
                matchTitle = "Chennai Super Kings vs Mumbai Indians",
                selectionName = "MI 16 Over Total (Under 145)",
                marketName = "Session Fancy",
                betType = BetType.BACK,
                odds = 1.95,
                stake = 3000,
                potentialProfit = 2850,
                liability = 3000,
                status = BetStatus.OPEN
            ),
            UserBet(
                id = "BET-65103C",
                matchId = "m10",
                matchTitle = "England vs South Africa",
                selectionName = "England",
                marketName = "Match Odds",
                betType = BetType.BACK,
                odds = 1.72,
                stake = 10000,
                potentialProfit = 7200,
                liability = 10000,
                status = BetStatus.WON,
                settledPnl = 7200
            )
        )
    }

    private fun getInitialTransactions(): List<WalletTransaction> {
        return listOf(
            WalletTransaction(
                id = "TX-89104",
                type = TransactionType.DEPOSIT,
                amount = 50000,
                referenceId = "UPI-992147",
                description = "Fast UPI Deposit via PhonePe",
                balanceAfter = 85000
            ),
            WalletTransaction(
                id = "TX-77402",
                type = TransactionType.BET_WON,
                amount = 17200,
                referenceId = "BET-65103C",
                description = "Bet Settled Won (England vs SA)",
                balanceAfter = 35000
            ),
            WalletTransaction(
                id = "TX-66109",
                type = TransactionType.BONUS_VIP,
                amount = 2500,
                referenceId = "VIP-BONUS-MAR",
                description = "VIP Platinum Monthly Loyalty Reward",
                balanceAfter = 17800
            )
        )
    }

    private fun getInitialTips(): List<ExpertPrediction> {
        return listOf(
            ExpertPrediction(
                id = "t1",
                matchTitle = "India vs Australia (T20 Final)",
                category = "🏏 Cricket Safe Match Pick",
                tipHeader = "Back India in In-Play Market",
                prediction = "India is dominating powerplay and death overs. Safe back entry below 1.50 with tight greenbook cashout.",
                oddsRating = "1.45 - 1.55",
                confidencePercent = 88,
                analystName = "Master Reddy Analyst",
                reasonText = "Pitch holding bounce well. V. Kohli in prime touch with strong batting depth in reserve.",
                timeAgo = "10 mins ago"
            ),
            ExpertPrediction(
                id = "t2",
                matchTitle = "CSK vs MI (IPL Derby)",
                category = "🎯 Session Fancy Tip",
                tipHeader = "Pass 6 Over Session / Back SKY 50+",
                prediction = "Chepauk dew will accelerate boundaries after 14th over. S. Yadav boundary percentage above 65%.",
                oddsRating = "1.90 - 2.10",
                confidencePercent = 82,
                analystName = "Exchange Pro Guru",
                reasonText = "Dew factor setting in quickly, spinners struggling with grip on wet ball.",
                timeAgo = "25 mins ago"
            ),
            ExpertPrediction(
                id = "t3",
                matchTitle = "Real Madrid vs Man City",
                category = "⚽ Football Exchange",
                tipHeader = "Over 3.5 Total Goals & Both Teams to Score",
                prediction = "High offensive transition pace. Both backlines giving up counter attacking lanes.",
                oddsRating = "1.80",
                confidencePercent = 79,
                analystName = "European Sports Desk",
                reasonText = "Average expected goals (xG) currently sitting at 3.82.",
                timeAgo = "1 hour ago"
            )
        )
    }

    private fun getInitialChats(): List<CommunityChat> {
        return listOf(
            CommunityChat("c1", "Official 24/7 Agent", "VERIFIED DESK", "Welcome to ReddyBook VIP Exchange! Instant deposits and withdrawals are running smoothly 24x7.", "Just now", isAgent = true),
            CommunityChat("c2", "Vikram_Delhi", "GOLD VIP", "Kohli is on absolute fire today! 200+ guaranteed score for India 🔥", "1m ago"),
            CommunityChat("c3", "Rahul_Trader", "PLATINUM", "Great entry on Lay Australia at 3.30 earlier. Book is fully green on both sides!", "3m ago"),
            CommunityChat("c4", "Suraj_Exchange", "VIP", "Any tips for CSK vs MI last 5 overs?", "5m ago"),
            CommunityChat("c5", "Official 24/7 Agent", "VERIFIED DESK", "MI needs 37 from 26 balls. RRR is manageable. Keep eye on Fancy session odds.", "4m ago", isAgent = true)
        )
    }

    private fun getInitialFFTournaments(): List<FreeFireTournament> {
        return listOf(
            FreeFireTournament(
                id = "ff_tourney_01",
                title = "Free Fire Bermuda Pro Championship",
                subtitle = "Grand 4v4 Squad Battle Royale • Daily High-Stakes",
                mode = FFTournamentMode.SQUAD,
                mapName = "Bermuda",
                prizePool = 75000,
                firstPrize = 35000,
                secondPrize = 20000,
                thirdPrize = 10000,
                perKillBonus = 50,
                entryFee = 100,
                slotsTotal = 48,
                slotsFilled = 44,
                status = FFTournamentStatus.REGISTERING,
                startTimeText = "Today at 9:00 PM IST",
                serverRegion = "India Server (IND)",
                roomId = "FF-882910",
                roomPassword = "BOOYAH_PRO_99",
                isUserRegistered = false,
                leaderboard = listOf(
                    FFLeaderboardEntry(1, "Total Gaming Elite", "78491024", "TG", 18, 12, 30, 35000),
                    FFLeaderboardEntry(2, "GodLike Esports", "69201948", "GOD", 14, 9, 23, 20000),
                    FFLeaderboardEntry(3, "Team Elite India", "91028374", "ELITE", 11, 8, 19, 10000),
                    FFLeaderboardEntry(4, "Orangutan FF", "83719203", "OG", 9, 7, 16, 4000),
                    FFLeaderboardEntry(5, "Nigma Galaxy", "55192038", "NGX", 7, 6, 13, 2500)
                )
            ),
            FreeFireTournament(
                id = "ff_tourney_02",
                title = "Clash Squad 4v4 Fast Knockout",
                subtitle = "7-Round Rapid Clash Squad Arena • Direct Elimination",
                mode = FFTournamentMode.CLASH_SQUAD,
                mapName = "Kalahari",
                prizePool = 30000,
                firstPrize = 18000,
                secondPrize = 8000,
                thirdPrize = 4000,
                perKillBonus = 25,
                entryFee = 50,
                slotsTotal = 16,
                slotsFilled = 16,
                status = FFTournamentStatus.LIVE,
                startTimeText = "🔴 LIVE NOW • Round 5 of 7",
                serverRegion = "India Server (IND)",
                roomId = "CS-441092",
                roomPassword = "CSQUAD_FAST_26",
                isUserRegistered = true,
                registeredPlayerName = "RB_ProSniper",
                registeredPlayerUid = "99410823",
                registeredTeamName = "ReddyBook Vipers",
                leaderboard = listOf(
                    FFLeaderboardEntry(1, "ReddyBook Vipers", "99410823", "RB", 22, 14, 36, 18000, isUser = true),
                    FFLeaderboardEntry(2, "Dark Phoenix 4v4", "66291048", "DPX", 16, 10, 26, 8000),
                    FFLeaderboardEntry(3, "Headshot Kings", "88291039", "HSK", 12, 8, 20, 4000),
                    FFLeaderboardEntry(4, "Alpha Predators", "77192038", "ALPHA", 10, 6, 16, 2000)
                )
            ),
            FreeFireTournament(
                id = "ff_tourney_03",
                title = "Headshot Master Solo Deathmatch",
                subtitle = "1vAll Purgatory Solo Battle • Highest Kills Bounty",
                mode = FFTournamentMode.SOLO,
                mapName = "Purgatory",
                prizePool = 25000,
                firstPrize = 12000,
                secondPrize = 6000,
                thirdPrize = 3000,
                perKillBonus = 40,
                entryFee = 25,
                slotsTotal = 48,
                slotsFilled = 38,
                status = FFTournamentStatus.REGISTERING,
                startTimeText = "Tonight at 10:30 PM IST",
                serverRegion = "India Server (IND)",
                roomId = "FF-772910",
                roomPassword = "SOLO_HEADSHOT_77",
                isUserRegistered = false,
                leaderboard = listOf(
                    FFLeaderboardEntry(1, "AWM_King_Rohan", "66401928", "SNIPER", 12, 12, 24, 12000),
                    FFLeaderboardEntry(2, "OneTap_Aayush", "88391029", "1TAP", 9, 9, 18, 6000),
                    FFLeaderboardEntry(3, "DesertEagle_God", "77291038", "GOD", 8, 8, 16, 3000)
                )
            ),
            FreeFireTournament(
                id = "ff_tourney_04",
                title = "Free Fire Rookie Cup (FREE ENTRY ₹0)",
                subtitle = "Sponsored Free Tournament for All Players • Zero Entry Fee",
                mode = FFTournamentMode.SQUAD,
                mapName = "Alpine",
                prizePool = 10000,
                firstPrize = 5000,
                secondPrize = 3000,
                thirdPrize = 2000,
                perKillBonus = 15,
                entryFee = 0,
                slotsTotal = 48,
                slotsFilled = 48,
                status = FFTournamentStatus.UPCOMING,
                startTimeText = "Tomorrow at 5:00 PM IST",
                serverRegion = "India Server (IND)",
                roomId = "FF-FREE-1029",
                roomPassword = "FREE_ROOKIE_00",
                isUserRegistered = false,
                leaderboard = emptyList()
            ),
            FreeFireTournament(
                id = "ff_tourney_05",
                title = "NexTerra Duo Grand Showdown",
                subtitle = "High-Tier Duo Series • Premium Cashout & Trophy",
                mode = FFTournamentMode.DUO,
                mapName = "NexTerra",
                prizePool = 120000,
                firstPrize = 60000,
                secondPrize = 35000,
                thirdPrize = 15000,
                perKillBonus = 100,
                entryFee = 200,
                slotsTotal = 24,
                slotsFilled = 24,
                status = FFTournamentStatus.COMPLETED,
                startTimeText = "Completed Today (Official Payout Done)",
                serverRegion = "India Server (IND)",
                roomId = "FF-NEX-9920",
                roomPassword = "NEX_PRO_FINALS",
                isUserRegistered = false,
                leaderboard = listOf(
                    FFLeaderboardEntry(1, "Vortex Duo (Ritik & Samar)", "99102834", "VTX", 26, 12, 38, 60000),
                    FFLeaderboardEntry(2, "Toxic Strikers", "77192039", "TOXIC", 19, 9, 28, 35000),
                    FFLeaderboardEntry(3, "Inferno Esports", "88291039", "INF", 15, 8, 23, 15000),
                    FFLeaderboardEntry(4, "Shadow Ninjas", "66291048", "SHD", 11, 7, 18, 5000),
                    FFLeaderboardEntry(5, "Crimson Wolves", "55192038", "CW", 8, 6, 14, 3000)
                )
            )
        )
    }

    private fun getInitialManagedUsers(): List<ManagedUser> {
        return listOf(
            ManagedUser(
                id = "USR-99410",
                username = "Premium Member (You)",
                phone = "+91 98765 43210",
                balance = 85000,
                exposure = 5000,
                totalDeposit = 150000,
                totalWithdraw = 65000,
                totalBets = 18,
                winRate = 75,
                tier = "VIP PLATINUM",
                kycStatus = KycStatus.VERIFIED
            ),
            ManagedUser(
                id = "USR-88219",
                username = "Rahul Sharma",
                phone = "+91 98112 34567",
                balance = 142000,
                exposure = 20000,
                totalDeposit = 300000,
                totalWithdraw = 158000,
                totalBets = 42,
                winRate = 68,
                tier = "VIP GOLD",
                kycStatus = KycStatus.VERIFIED
            ),
            ManagedUser(
                id = "USR-77312",
                username = "Aakash Verma",
                phone = "+91 99201 88472",
                balance = 24000,
                exposure = 0,
                totalDeposit = 50000,
                totalWithdraw = 26000,
                totalBets = 11,
                winRate = 54,
                tier = "SILVER",
                kycStatus = KycStatus.PENDING
            ),
            ManagedUser(
                id = "USR-66409",
                username = "Deepak Patel",
                phone = "+91 97234 11094",
                balance = 8200,
                exposure = 3000,
                totalDeposit = 20000,
                totalWithdraw = 11800,
                totalBets = 8,
                winRate = 50,
                tier = "BRONZE",
                kycStatus = KycStatus.VERIFIED
            ),
            ManagedUser(
                id = "USR-55102",
                username = "Suresh Raina (Flagged)",
                phone = "+91 96102 99381",
                balance = 0,
                exposure = 0,
                totalDeposit = 10000,
                totalWithdraw = 0,
                totalBets = 3,
                winRate = 33,
                tier = "BRONZE",
                isBlocked = true,
                kycStatus = KycStatus.REJECTED
            )
        )
    }

    private fun getInitialFinancialRequests(): List<FinancialRequest> {
        return listOf(
            FinancialRequest(
                id = "REQ-DEP-9912",
                userId = "USR-88219",
                username = "Rahul Sharma",
                type = FinancialRequestType.DEPOSIT,
                amount = 25000,
                paymentMethod = "UPI (Google Pay)",
                transactionRef = "UPI/6281902847/GPay",
                requestTime = "10 Mins Ago",
                status = RequestStatus.PENDING
            ),
            FinancialRequest(
                id = "REQ-WDR-7741",
                userId = "USR-77312",
                username = "Aakash Verma",
                type = FinancialRequestType.WITHDRAWAL,
                amount = 15000,
                paymentMethod = "IMPS Bank Transfer (HDFC Bank)",
                transactionRef = "A/C: 501002938472 / HDFC0000123",
                requestTime = "25 Mins Ago",
                status = RequestStatus.PENDING
            ),
            FinancialRequest(
                id = "REQ-DEP-6638",
                userId = "USR-66409",
                username = "Deepak Patel",
                type = FinancialRequestType.DEPOSIT,
                amount = 10000,
                paymentMethod = "PhonePe UPI",
                transactionRef = "UPI/9920194827/PhonePe",
                requestTime = "45 Mins Ago",
                status = RequestStatus.PENDING
            ),
            FinancialRequest(
                id = "REQ-WDR-5521",
                userId = "USR-99410",
                username = "Premium Member",
                type = FinancialRequestType.WITHDRAWAL,
                amount = 20000,
                paymentMethod = "Paytm UPI",
                transactionRef = "paytm-9876543210@paytm",
                requestTime = "2 Hours Ago",
                status = RequestStatus.APPROVED,
                remarks = "Processed via Instant IMPS"
            )
        )
    }

    private fun getInitialAuditLogs(): List<AdminAuditLog> {
        return listOf(
            AdminAuditLog(
                id = "LOG-101",
                action = "SYSTEM_START",
                target = "Exchange Engine",
                details = "Master Trading Gateway & Liquidity Pool initialised.",
                timestamp = "Today 08:00 AM"
            ),
            AdminAuditLog(
                id = "LOG-102",
                action = "ODDS_AUTO_FEED",
                target = "T20 International Final",
                details = "Live Betfair API sync active. 2.0s refresh cycle.",
                timestamp = "Today 08:30 AM"
            ),
            AdminAuditLog(
                id = "LOG-103",
                action = "FINANCE_SETTLED",
                target = "USR-99410",
                details = "Instant withdrawal payout of ₹20,000 completed.",
                timestamp = "2 Hours Ago"
            )
        )
    }
}
