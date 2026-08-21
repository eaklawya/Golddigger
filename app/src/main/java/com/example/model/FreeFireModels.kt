package com.example.model

enum class FFTournamentMode(val displayName: String, val icon: String, val teamSize: String) {
    ALL("All Modes", "🎮", "All"),
    SQUAD("Squad 4v4", "🛡️", "4 Players"),
    SOLO("Solo Arena", "🎯", "1 Player"),
    DUO("Duo Duo", "👥", "2 Players"),
    CLASH_SQUAD("Clash Squad", "⚡", "4v4 Round")
}

enum class FFTournamentStatus(val label: String) {
    REGISTERING("OPEN FOR ENTRY"),
    LIVE("LIVE NOW"),
    UPCOMING("STARTS SOON"),
    COMPLETED("COMPLETED")
}

data class FFLeaderboardEntry(
    val rank: Int,
    val teamOrPlayerName: String,
    val playerUid: String,
    val guildTag: String = "ELITE",
    val kills: Int,
    val placementPoints: Int,
    val totalPoints: Int,
    val prizeWon: Long,
    val isUser: Boolean = false
)

data class FreeFireTournament(
    val id: String,
    val title: String,
    val subtitle: String = "Official Free Fire Esports Season",
    val mode: FFTournamentMode,
    val mapName: String, // "Bermuda", "Purgatory", "Kalahari", "Alpine", "NexTerra"
    val prizePool: Long,
    val firstPrize: Long,
    val secondPrize: Long,
    val thirdPrize: Long,
    val perKillBonus: Long = 25,
    val entryFee: Long, // 0 for Free
    val slotsTotal: Int,
    val slotsFilled: Int,
    val status: FFTournamentStatus,
    val startTimeText: String,
    val serverRegion: String = "India (IND)",
    val roomId: String? = null,
    val roomPassword: String? = null,
    val isUserRegistered: Boolean = false,
    val registeredPlayerName: String? = null,
    val registeredPlayerUid: String? = null,
    val registeredTeamName: String? = null,
    val rules: List<String> = listOf(
        "Level 35+ Free Fire account required to participate",
        "Gun Attributes: OFF • Character Skills: ON",
        "Emulators, scripts, and third-party tools are strictly prohibited (Auto-Ban)",
        "Points System: 1st (Booyah) = 12 Pts, 2nd = 9 Pts, 3rd = 8 Pts, 4th = 7 Pts, 5th = 6 Pts",
        "Each Kill = 1 Point + Per-Kill Cash Bounty",
        "Room ID & Password will be revealed 15 minutes prior to match time",
        "Prizes credited instantly to wallet upon match screenshot verification"
    ),
    val leaderboard: List<FFLeaderboardEntry> = emptyList()
)
