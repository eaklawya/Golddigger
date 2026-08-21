package com.example.model

enum class AdminTab(val title: String, val iconName: String) {
    DASHBOARD("Dashboard", "dashboard"),
    MATCH_MGMT("Matches", "sports_cricket"),
    ODDS_COMMISSION("Odds & Margin", "tune"),
    DEPOSITS_WITHDRAWALS("Finance", "account_balance_wallet"),
    BETS_SETTLEMENT("Settlement", "gavel"),
    FF_TOURNAMENTS("Free Fire", "sports_esports"),
    SYSTEM_LOGS("Logs & System", "terminal")
}

data class ManagedUser(
    val id: String,
    val username: String,
    val phone: String,
    val balance: Long,
    val exposure: Long,
    val totalDeposit: Long,
    val totalWithdraw: Long,
    val totalBets: Int,
    val winRate: Int,
    val tier: String,
    val isBlocked: Boolean = false,
    val isBettingSuspended: Boolean = false,
    val joinedDate: String = "2026-03-15",
    val kycStatus: KycStatus = KycStatus.VERIFIED
)

enum class KycStatus(val label: String) {
    VERIFIED("Verified"),
    PENDING("Pending Approval"),
    REJECTED("Rejected")
}

data class FinancialRequest(
    val id: String,
    val userId: String,
    val username: String,
    val type: FinancialRequestType,
    val amount: Long,
    val paymentMethod: String,
    val transactionRef: String,
    val requestTime: String,
    val status: RequestStatus = RequestStatus.PENDING,
    val remarks: String? = null
)

enum class FinancialRequestType(val label: String) {
    DEPOSIT("Deposit Request"),
    WITHDRAWAL("Withdrawal Payout")
}

enum class RequestStatus(val label: String) {
    PENDING("Pending Approval"),
    APPROVED("Approved & Settled"),
    REJECTED("Rejected")
}

data class AdminSystemStats(
    val totalTurnover: Long = 48500000,
    val grossGamingRevenue: Long = 6420000,
    val activeBettorsOnline: Int = 1420,
    val totalDepositsToday: Long = 1840000,
    val totalWithdrawalsToday: Long = 1120000,
    val pendingWithdrawalsCount: Int = 3,
    val pendingDepositsCount: Int = 2,
    val liveMatchesCount: Int = 4,
    val totalCommissionEarned: Long = 385000,
    val platformLiability: Long = 920000,
    val serverStatus: String = "All Systems Operational 99.99%",
    val matchDelaySeconds: Int = 2
)

data class AdminAuditLog(
    val id: String,
    val adminName: String = "Master Bookie Admin",
    val action: String,
    val target: String,
    val details: String,
    val timestamp: String
)
