package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.*
import com.example.ui.theme.*

@Composable
fun MatchCenterScreen(
    matches: List<CricketMatch>,
    selectedMatchId: String,
    onSelectMatch: (String) -> Unit,
    onStepBall: () -> Unit,
    onOddsClick: (CricketMatch, String, String, BetType, Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentMatch = matches.find { it.id == selectedMatchId } ?: matches.firstOrNull()

    if (currentMatch == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No active match selected", color = TextSecondary)
        }
        return
    }

    var selectedSubTab by remember { mutableStateOf(0) } // 0: Exchange Odds & Fancy, 1: Ball-by-Ball, 2: Pitch & Info

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground),
        contentPadding = PaddingValues(bottom = 90.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Quick match switcher row
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(matches) { match ->
                    val isSelected = match.id == selectedMatchId
                    Surface(
                        color = if (isSelected) GoldPrimary else DarkSurfaceElevated,
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isSelected) GoldPrimary else DarkCardBorder
                        ),
                        modifier = Modifier.clickable { onSelectMatch(match.id) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(text = "${match.teamAShort} vs ${match.teamBShort}", fontSize = 11.sp, color = if (isSelected) Color.Black else TextPrimary, fontWeight = FontWeight.Bold)
                            if (match.status == MatchStatus.LIVE) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) CrimsonAccent else LivePulseRed)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Live Cricket Scoreboard Card (Stadium Aesthetic)
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    // Tournament Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = currentMatch.tournament,
                            color = GoldPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            color = LivePulseRed,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "LIVE BALL-BY-BALL",
                                color = Color.White,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Teams Scores Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Team A
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(text = currentMatch.teamAFlag, fontSize = 20.sp)
                                Text(
                                    text = currentMatch.teamA,
                                    color = TextPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "${currentMatch.teamAScore} (${currentMatch.teamAOvers})",
                                color = GoldSecondary,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black
                            )
                        }

                        // VS / Run Rate Pill
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "CRR: ${currentMatch.currentRunRate}",
                                color = ProfitGreen,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black
                            )
                            if (currentMatch.requiredRunRate != null) {
                                Text(
                                    text = "RRR: ${currentMatch.requiredRunRate}",
                                    color = CrimsonAccent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Team B
                        Column(horizontalAlignment = Alignment.End) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = currentMatch.teamB,
                                    color = TextPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(text = currentMatch.teamBFlag, fontSize = 20.sp)
                            }
                            Text(
                                text = "${currentMatch.teamBScore} (${currentMatch.teamBOvers})",
                                color = TextSecondary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Active Batsmen & Bowler Section
                    if (currentMatch.striker != null && currentMatch.bowler != null) {
                        Surface(
                            color = DarkSurfaceElevated,
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                // Batting Row
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "🏏 ${currentMatch.striker.name}*",
                                            color = GoldPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                        Text(
                                            text = "${currentMatch.striker.runs}(${currentMatch.striker.balls})",
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 12.sp
                                        )
                                    }

                                    currentMatch.nonStriker?.let {
                                        Text(
                                            text = "${it.name}: ${it.runs}(${it.balls})",
                                            color = TextSecondary,
                                            fontSize = 11.sp
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                // Bowling Row
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "⚾ Bowler: ${currentMatch.bowler.name}",
                                        color = TextSecondary,
                                        fontSize = 11.sp
                                    )
                                    Text(
                                        text = "${currentMatch.bowler.wickets}/${currentMatch.bowler.runs} (${currentMatch.bowler.overs} ov)",
                                        color = CrimsonAccent,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Recent Balls Timeline Row + Next Ball Simulator Button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Balls Row
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(text = "This Over:", color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            currentMatch.recentBalls.take(6).reversed().forEach { ball ->
                                val ballBg = when {
                                    ball.isWicket -> LossRed
                                    ball.isSix -> GoldPrimary
                                    ball.isFour -> ExchangeBackBlue
                                    else -> DarkSurfaceElevated
                                }
                                val textCol = when {
                                    ball.isWicket || ball.isFour -> Color.White
                                    ball.isSix -> Color.Black
                                    else -> TextPrimary
                                }
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(ballBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = ball.displayTag,
                                        color = textCol,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                            }
                        }

                        // Next Ball Sim Button
                        Button(
                            onClick = onStepBall,
                            colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("step_ball_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ElectricBolt,
                                contentDescription = "Next Ball",
                                tint = Color.Black,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("NEXT BALL", color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
        }

        // Sub Tabs selector
        item {
            val tabs = listOf("Exchange Odds & Fancy", "Live Commentary", "Pitch & Stadium")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tabs.forEachIndexed { index, title ->
                    val isSelected = selectedSubTab == index
                    Surface(
                        color = if (isSelected) GoldDark.copy(alpha = 0.3f) else DarkSurfaceElevated,
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isSelected) GoldPrimary else DarkCardBorder
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedSubTab = index }
                    ) {
                        Text(
                            text = title,
                            color = if (isSelected) GoldPrimary else TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Black else FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }
            }
        }

        // Tab Content
        when (selectedSubTab) {
            0 -> {
                // Exchange Market Odds (Back / Lay)
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "MATCH WINNER (EXCHANGE BOOKMAKER)",
                            color = TextMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp
                        )

                        // Team A Odds Row
                        ExchangeOddsDetailRow(
                            teamName = currentMatch.teamA,
                            flag = currentMatch.teamAFlag,
                            backRate = currentMatch.matchOdds.teamABack,
                            backVol = currentMatch.matchOdds.teamABackVolume,
                            layRate = currentMatch.matchOdds.teamALay,
                            layVol = currentMatch.matchOdds.teamALayVolume,
                            onBackClick = { onOddsClick(currentMatch, currentMatch.teamA, "Match Odds", BetType.BACK, currentMatch.matchOdds.teamABack) },
                            onLayClick = { onOddsClick(currentMatch, currentMatch.teamA, "Match Odds", BetType.LAY, currentMatch.matchOdds.teamALay) }
                        )

                        // Team B Odds Row
                        ExchangeOddsDetailRow(
                            teamName = currentMatch.teamB,
                            flag = currentMatch.teamBFlag,
                            backRate = currentMatch.matchOdds.teamBBack,
                            backVol = currentMatch.matchOdds.teamBBackVolume,
                            layRate = currentMatch.matchOdds.teamBLay,
                            layVol = currentMatch.matchOdds.teamBLayVolume,
                            onBackClick = { onOddsClick(currentMatch, currentMatch.teamB, "Match Odds", BetType.BACK, currentMatch.matchOdds.teamBBack) },
                            onLayClick = { onOddsClick(currentMatch, currentMatch.teamB, "Match Odds", BetType.LAY, currentMatch.matchOdds.teamBLay) }
                        )
                    }
                }

                // Fancy Session Markets
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "FANCY SESSION MARKETS (YES / NO)",
                            color = TextMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp
                        )

                        currentMatch.fancyMarkets.forEach { fancy ->
                            FancyMarketRow(
                                fancy = fancy,
                                onYesClick = {
                                    onOddsClick(
                                        currentMatch,
                                        "${fancy.title} (YES ${fancy.yesScore})",
                                        "Fancy Session",
                                        BetType.BACK,
                                        fancy.yesRate / 100.0 + 1.0
                                    )
                                },
                                onNoClick = {
                                    onOddsClick(
                                        currentMatch,
                                        "${fancy.title} (NO ${fancy.noScore})",
                                        "Fancy Session",
                                        BetType.LAY,
                                        fancy.noRate / 100.0 + 1.0
                                    )
                                }
                            )
                        }
                    }
                }
            }

            1 -> {
                // Ball-by-Ball Live Commentary
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "REAL-TIME BALL COMMENTARY",
                            color = TextMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black
                        )

                        currentMatch.recentBalls.forEach { ball ->
                            Card(
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                                border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        color = if (ball.isWicket) LossRed else if (ball.isSix || ball.isFour) GoldPrimary else ExchangeBackBlue,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = "${ball.over}.${ball.ball}",
                                            color = if (ball.isSix) Color.Black else Color.White,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 11.sp,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                                        )
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${ball.bowler} to ${ball.batsman}",
                                            color = GoldSecondary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                        Text(
                                            text = ball.commentary,
                                            color = TextPrimary,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                // Pitch & Match Info
                item {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = DarkSurface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "STADIUM & PITCH INTELLIGENCE",
                                color = GoldPrimary,
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Venue:", color = TextMuted, fontSize = 12.sp)
                                Text(currentMatch.venue, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Toss:", color = TextMuted, fontSize = 12.sp)
                                Text(currentMatch.tossInfo, color = GoldSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            }

                            Divider(color = DarkCardBorder)

                            Text("Pitch Analysis:", color = TextMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = currentMatch.pitchReport,
                                color = TextPrimary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ExchangeOddsDetailRow(
    teamName: String,
    flag: String,
    backRate: Double,
    backVol: String,
    layRate: Double,
    layVol: String,
    onBackClick: () -> Unit,
    onLayClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(flag, fontSize = 18.sp)
                Text(teamName, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                // Back Box (Blue)
                Surface(
                    color = ExchangeBackBlue,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .width(68.dp)
                        .height(42.dp)
                        .clickable { onBackClick() }
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "%.2f".format(backRate),
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp
                        )
                        Text(
                            text = backVol,
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 9.sp
                        )
                    }
                }

                // Lay Box (Pink)
                Surface(
                    color = ExchangeLayPink,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .width(68.dp)
                        .height(42.dp)
                        .clickable { onLayClick() }
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "%.2f".format(layRate),
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp
                        )
                        Text(
                            text = layVol,
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 9.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FancyMarketRow(
    fancy: FancyMarket,
    onYesClick: () -> Unit,
    onNoClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = fancy.title,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Text(
                    text = "Max Limit: ₹${"%,d".format(fancy.maxLimit)}",
                    color = TextMuted,
                    fontSize = 10.sp
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                // NO Button (Pink / Lay)
                Surface(
                    color = ExchangeLayPink,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .width(68.dp)
                        .height(42.dp)
                        .clickable { onNoClick() }
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${fancy.noScore}",
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "NO (100)",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // YES Button (Blue / Back)
                Surface(
                    color = ExchangeBackBlue,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .width(68.dp)
                        .height(42.dp)
                        .clickable { onYesClick() }
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${fancy.yesScore}",
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "YES (100)",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
