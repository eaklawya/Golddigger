package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.HighDensityBorder
import com.example.ui.theme.HighDensityPrimary
import com.example.ui.theme.HighDensityPrimaryContainer
import com.example.ui.theme.HighDensitySurface
import com.example.ui.theme.HighDensitySurfaceElevated
import com.example.ui.theme.HighDensityTextMuted
import com.example.ui.theme.HighDensityTextPrimary
import com.example.ui.theme.HighDensityTextSecondary
import com.example.ui.theme.LivePulseRed
import com.example.ui.theme.ProfitGreen

/**
 * Data model representing a live cricket match with teams, scores, overs, and match status.
 */
data class LiveCricketMatchData(
    val id: String,
    val tournament: String,
    val teamAName: String,
    val teamAShort: String,
    val teamAFlag: String,
    val teamAScore: String,
    val teamAOvers: String,
    val isTeamABatting: Boolean = false,
    val teamBName: String,
    val teamBShort: String,
    val teamBFlag: String,
    val teamBScore: String,
    val teamBOvers: String,
    val isTeamBBatting: Boolean = false,
    val matchStatus: String, // e.g. "LIVE", "INNINGS BREAK", "RAIN DELAY"
    val statusDescription: String, // e.g. "IND need 28 runs in 18 balls to win"
    val venue: String,
    val currentRunRate: String,
    val requiredRunRate: String? = null,
    val hasLiveStream: Boolean = true
)

/**
 * Sample dataset providing real-time-like live cricket fixtures.
 */
object SampleCricketMatchData {
    val liveMatches: List<LiveCricketMatchData> = listOf(
        LiveCricketMatchData(
            id = "crick_live_01",
            tournament = "ICC Champions Trophy 2026 - Final",
            teamAName = "India",
            teamAShort = "IND",
            teamAFlag = "🇮🇳",
            teamAScore = "284/4",
            teamAOvers = "44.2",
            isTeamABatting = true,
            teamBName = "Australia",
            teamBShort = "AUS",
            teamBFlag = "🇦🇺",
            teamBScore = "312/7",
            teamBOvers = "50.0",
            isTeamBBatting = false,
            matchStatus = "LIVE",
            statusDescription = "India need 29 runs in 34 balls (Target 313)",
            venue = "Dubai International Stadium",
            currentRunRate = "6.41",
            requiredRunRate = "5.12",
            hasLiveStream = true
        ),
        LiveCricketMatchData(
            id = "crick_live_02",
            tournament = "Indian Premier League 2026",
            teamAName = "Royal Challengers Bengaluru",
            teamAShort = "RCB",
            teamAFlag = "🔴",
            teamAScore = "198/5",
            teamAOvers = "20.0",
            isTeamABatting = false,
            teamBName = "Chennai Super Kings",
            teamBShort = "CSK",
            teamBFlag = "🟡",
            teamBScore = "142/3",
            teamBOvers = "14.4",
            isTeamBBatting = true,
            matchStatus = "LIVE",
            statusDescription = "CSK need 57 runs in 32 balls (RRR: 10.68)",
            venue = "M. Chinnaswamy Stadium, Bengaluru",
            currentRunRate = "9.68",
            requiredRunRate = "10.68",
            hasLiveStream = true
        ),
        LiveCricketMatchData(
            id = "crick_live_03",
            tournament = "England vs Pakistan T20I Series",
            teamAName = "England",
            teamAShort = "ENG",
            teamAFlag = "🏴󠁧󠁢󠁥󠁮󠁧󠁿",
            teamAScore = "215/6",
            teamAOvers = "20.0",
            isTeamABatting = false,
            teamBName = "Pakistan",
            teamBShort = "PAK",
            teamBFlag = "🇵🇰",
            teamBScore = "88/4",
            teamBOvers = "10.2",
            isTeamBBatting = true,
            matchStatus = "LIVE",
            statusDescription = "Pakistan need 128 runs in 58 balls",
            venue = "Lord's Cricket Ground, London",
            currentRunRate = "8.51",
            requiredRunRate = "13.24",
            hasLiveStream = true
        ),
        LiveCricketMatchData(
            id = "crick_live_04",
            tournament = "South Africa vs New Zealand 2nd ODI",
            teamAName = "South Africa",
            teamAShort = "SA",
            teamAFlag = "🇿🇦",
            teamAScore = "276/8",
            teamAOvers = "50.0",
            isTeamABatting = false,
            teamBName = "New Zealand",
            teamBShort = "NZ",
            teamBFlag = "🇳🇿",
            teamBScore = "0/0",
            teamBOvers = "0.0",
            isTeamBBatting = false,
            matchStatus = "INNINGS BREAK",
            statusDescription = "Innings Break • Target: 277 runs for NZ",
            venue = "SuperSport Park, Centurion",
            currentRunRate = "5.52",
            requiredRunRate = "5.54",
            hasLiveStream = false
        )
    )
}

/**
 * Main composable displaying a scrollable list of live cricket matches,
 * including team names, live scores, status badges, venues, and run rates.
 */
@Composable
fun LiveCricketMatchesList(
    matches: List<LiveCricketMatchData> = SampleCricketMatchData.liveMatches,
    onMatchClick: (LiveCricketMatchData) -> Unit = {},
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("live_cricket_matches_list"),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            LiveHeaderSection(liveCount = matches.count { it.matchStatus.contains("LIVE", ignoreCase = true) })
        }

        items(
            items = matches,
            key = { it.id }
        ) { match ->
            LiveCricketMatchCard(
                match = match,
                onClick = { onMatchClick(match) },
                modifier = Modifier.testTag("live_cricket_match_item_${match.id}")
            )
        }
    }
}

/**
 * Header section indicating the number of live cricket matches in progress.
 */
@Composable
private fun LiveHeaderSection(
    liveCount: Int,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(LivePulseRed.copy(alpha = alpha))
            )
            Text(
                text = "LIVE CRICKET MATCHES",
                color = HighDensityTextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.6.sp
            )
        }

        Surface(
            color = LivePulseRed.copy(alpha = 0.12f),
            shape = RoundedCornerShape(6.dp)
        ) {
            Text(
                text = "$liveCount IN-PLAY",
                color = LivePulseRed,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
    }
}

/**
 * Individual Match Card displaying complete team scores, status indicator, overs, and status text.
 */
@Composable
fun LiveCricketMatchCard(
    match: LiveCricketMatchData,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isLive = match.matchStatus.contains("LIVE", ignoreCase = true)

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = HighDensitySurface),
        border = BorderStroke(1.dp, HighDensityBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Tournament & Status Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.SportsCricket,
                        contentDescription = null,
                        tint = HighDensityPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = match.tournament,
                        color = HighDensityTextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Status Badge
                Surface(
                    color = if (isLive) LivePulseRed.copy(alpha = 0.12f) else HighDensityPrimaryContainer,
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
                                    .background(LivePulseRed)
                            )
                        }
                        Text(
                            text = match.matchStatus,
                            color = if (isLive) LivePulseRed else HighDensityPrimary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp
                        )
                    }
                }
            }

            HorizontalDivider(color = HighDensityBorder.copy(alpha = 0.6f))

            // Team Scores Column
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Team A Row
                TeamScoreRow(
                    flag = match.teamAFlag,
                    name = match.teamAName,
                    shortCode = match.teamAShort,
                    score = match.teamAScore,
                    overs = match.teamAOvers,
                    isBatting = match.isTeamABatting
                )

                // Team B Row
                TeamScoreRow(
                    flag = match.teamBFlag,
                    name = match.teamBName,
                    shortCode = match.teamBShort,
                    score = match.teamBScore,
                    overs = match.teamBOvers,
                    isBatting = match.isTeamBBatting
                )
            }

            // Status Description (e.g. "India need 29 runs...")
            if (match.statusDescription.isNotEmpty()) {
                Surface(
                    color = HighDensitySurfaceElevated,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, HighDensityBorder.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = match.statusDescription,
                        color = if (isLive) HighDensityPrimary else HighDensityTextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            // Footer: Venue & Run Rates
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = HighDensityTextMuted,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = match.venue,
                        color = HighDensityTextMuted,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "CRR: ${match.currentRunRate}",
                        color = HighDensityTextSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (match.requiredRunRate != null) {
                        Text(
                            text = "RRR: ${match.requiredRunRate}",
                            color = ProfitGreen,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

/**
 * Individual team score line displaying flag/icon, team name, batting indicator, score, and overs.
 */
@Composable
private fun TeamScoreRow(
    flag: String,
    name: String,
    shortCode: String,
    score: String,
    overs: String,
    isBatting: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Team details
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = flag,
                fontSize = 16.sp
            )
            Text(
                text = name,
                color = HighDensityTextPrimary,
                fontSize = 14.sp,
                fontWeight = if (isBatting) FontWeight.Black else FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (isBatting) {
                Surface(
                    color = ProfitGreen.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = "BATTING",
                        color = ProfitGreen,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
            }
        }

        // Team Score and Overs
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = score,
                color = HighDensityTextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Black
            )
            if (overs.isNotEmpty() && overs != "0.0") {
                Text(
                    text = "($overs ov)",
                    color = HighDensityTextMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LiveCricketMatchesListPreview() {
    MaterialTheme {
        LiveCricketMatchesList()
    }
}
