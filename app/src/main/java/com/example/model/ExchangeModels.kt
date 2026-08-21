package com.example.model

enum class SportType(val displayName: String, val icon: String) {
    CRICKET("Cricket", "🏏"),
    FOOTBALL("Football", "⚽"),
    TENNIS("Tennis", "🎾")
}

enum class MatchStatus {
    LIVE,
    UPCOMING,
    COMPLETED
}

enum class BetType(val label: String) {
    BACK("LAGAI / BACK"),
    LAY("KHAI / LAY")
}

enum class BetStatus {
    OPEN,
    WON,
    LOST,
    CASHOUT
}

data class MatchOdds(
    val teamABack: Double,
    val teamALay: Double,
    val teamBBack: Double,
    val teamBLay: Double,
    val drawBack: Double? = null,
    val drawLay: Double? = null,
    val teamABackVolume: String = "12.4L",
    val teamALayVolume: String = "8.9L",
    val teamBBackVolume: String = "15.1L",
    val teamBLayVolume: String = "6.2L",
    val minBet: Long = 100,
    val maxBet: Long = 500000
)

data class FancyMarket(
    val id: String,
    val title: String,
    val category: String, // "Session", "Wickets", "Player Runs", "Over Runs"
    val yesScore: Int,
    val yesRate: Double = 100.0,
    val noScore: Int,
    val noRate: Double = 100.0,
    val maxLimit: Long = 100000,
    val isLive: Boolean = true
)

data class BallEvent(
    val over: Int,
    val ball: Int,
    val runs: Int,
    val isWicket: Boolean = false,
    val isFour: Boolean = false,
    val isSix: Boolean = false,
    val isExtra: Boolean = false,
    val extraType: String? = null, // "Wd", "Nb", "Lb"
    val batsman: String,
    val bowler: String,
    val commentary: String
) {
    val displayTag: String
        get() = when {
            isWicket -> "W"
            isSix -> "6"
            isFour -> "4"
            isExtra -> "${runs}${extraType ?: "Ex"}"
            runs == 0 -> "•"
            else -> "$runs"
        }
}

data class BatterStats(
    val name: String,
    val runs: Int,
    val balls: Int,
    val fours: Int,
    val sixes: Int,
    val strikeRate: Double = if (balls > 0) (runs.toDouble() / balls * 100) else 0.0,
    val isStriker: Boolean = false
)

data class BowlerStats(
    val name: String,
    val overs: Double,
    val maidens: Int,
    val runs: Int,
    val wickets: Int,
    val economy: Double = if (overs > 0) (runs / overs) else 0.0
)

data class CricketMatch(
    val id: String,
    val sport: SportType = SportType.CRICKET,
    val tournament: String,
    val teamA: String,
    val teamAShort: String,
    val teamAFlag: String,
    val teamB: String,
    val teamBShort: String,
    val teamBFlag: String,
    val teamAScore: String,
    val teamAOvers: String,
    val teamBScore: String,
    val teamBOvers: String,
    val status: MatchStatus,
    val statusMessage: String,
    val venue: String,
    val pitchReport: String,
    val currentRunRate: Double,
    val requiredRunRate: Double? = null,
    val target: Int? = null,
    val matchOdds: MatchOdds,
    val fancyMarkets: List<FancyMarket>,
    val recentBalls: List<BallEvent>,
    val striker: BatterStats? = null,
    val nonStriker: BatterStats? = null,
    val bowler: BowlerStats? = null,
    val tossInfo: String = "",
    val isStreamingAvailable: Boolean = true,
    val totalMatchedVolume: String = "₹4.8 Cr"
)

data class UserBet(
    val id: String,
    val matchId: String,
    val matchTitle: String,
    val selectionName: String,
    val marketName: String,
    val betType: BetType,
    val odds: Double,
    val stake: Long,
    val potentialProfit: Long,
    val liability: Long,
    val timestamp: Long = System.currentTimeMillis(),
    val status: BetStatus = BetStatus.OPEN,
    val settledPnl: Long = 0
)

enum class TransactionType(val label: String, val isCredit: Boolean) {
    DEPOSIT("Fast UPI / Bank Deposit", true),
    WITHDRAWAL("Instant Bank Withdrawal", false),
    BET_WON("Bet Winnings Credited", true),
    BET_LOST("Bet Settled (Loss)", false),
    BONUS_VIP("VIP Loyalty Bonus Added", true),
    CASHOUT_CREDIT("Cashout Greenbook Settlement", true)
}

data class WalletTransaction(
    val id: String,
    val type: TransactionType,
    val amount: Long,
    val timestamp: Long = System.currentTimeMillis(),
    val referenceId: String,
    val description: String,
    val balanceAfter: Long
)

data class UserProfile(
    val accountId: String = "RB-VIP-99410",
    val holderName: String = "Elite Member",
    val tier: String = "PLATINUM VIP",
    val balance: Long = 125000,
    val totalExposure: Long = 0,
    val totalPnl: Long = 48500,
    val totalBetsCount: Int = 18,
    val winRate: Int = 74,
    val pinCode: String = "1234",
    val isPinLockEnabled: Boolean = false,
    val isSoundEffectsEnabled: Boolean = true,
    val currency: String = "₹"
)

data class ExpertPrediction(
    val id: String,
    val matchTitle: String,
    val category: String,
    val tipHeader: String,
    val prediction: String,
    val oddsRating: String,
    val confidencePercent: Int,
    val analystName: String,
    val reasonText: String,
    val timeAgo: String
)

data class CommunityChat(
    val id: String,
    val senderName: String,
    val badge: String,
    val message: String,
    val time: String,
    val isAgent: Boolean = false
)
