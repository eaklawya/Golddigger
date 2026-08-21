package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.*
import com.example.ui.theme.*

@Composable
fun HomeScreen(
    matches: List<CricketMatch>,
    selectedSport: SportType,
    searchQuery: String,
    onSportSelected: (SportType) -> Unit,
    onSearchChanged: (String) -> Unit,
    onMatchClick: (String) -> Unit,
    onOddsClick: (CricketMatch, String, String, BetType, Double) -> Unit,
    onNavigateToFreeFire: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val filteredMatches = matches.filter { match ->
        val matchesSport = match.sport == selectedSport
        val matchesSearch = if (searchQuery.isBlank()) true else {
            match.teamA.contains(searchQuery, ignoreCase = true) ||
            match.teamB.contains(searchQuery, ignoreCase = true) ||
            match.tournament.contains(searchQuery, ignoreCase = true)
        }
        matchesSport && matchesSearch
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground),
        contentPadding = PaddingValues(bottom = 90.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Visual Banner
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp)
                    .height(130.dp),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, HighDensityPrimary.copy(alpha = 0.25f))
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.hero_cricket_exchange_1787280051866),
                        contentDescription = "Hero Exchange Banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Gradient scrim
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xFF21005D).copy(alpha = 0.95f),
                                        Color(0xFF381E72).copy(alpha = 0.75f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )

                    // Banner Text Content
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                color = LivePulseRed,
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = "FASTEST ODDS",
                                    color = Color.White,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = "⚡ 0% COMMISSION",
                                color = HighDensityPrimaryContainer,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "PREMIUM SPORTS EXCHANGE",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = "Live In-Play Back & Lay • Fancy Sessions • 1-Click Cashout",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }

        // Free Fire Tournament Quick Launch Card
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFB800).copy(alpha = 0.4f)),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF2B0E11)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .clickable { onNavigateToFreeFire() }
                    .testTag("home_free_fire_banner")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = Color(0xFFFFB800),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "🔥 FF",
                                color = Color.Black,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "FREE FIRE TOURNAMENTS",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Surface(
                                    color = LivePulseRed,
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = "LIVE",
                                        color = Color.White,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Black,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Daily ₹2,50,000+ Prize Pool • Solo, Duo & Squad 4v4",
                                color = Color(0xFFFFD54F),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Open Free Fire",
                        tint = Color(0xFFFFB800),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Sport Category Tabs
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(SportType.values()) { sport ->
                    val isSelected = selectedSport == sport
                    Surface(
                        color = if (isSelected) HighDensityPrimaryContainer else HighDensitySurfaceElevated,
                        shape = RoundedCornerShape(10.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isSelected) HighDensityPrimary else HighDensityBorder
                        ),
                        modifier = Modifier.clickable { onSportSelected(sport) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(text = sport.icon, fontSize = 14.sp)
                            Text(
                                 text = sport.displayName,
                                 color = if (isSelected) HighDensityOnPrimaryContainer else HighDensityTextPrimary,
                                 fontWeight = if (isSelected) FontWeight.Black else FontWeight.SemiBold,
                                 fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }

        // Search Bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChanged,
                placeholder = { Text("Search matches, teams, tournaments...", fontSize = 12.sp, color = TextMuted) },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = "Search", tint = TextMuted, modifier = Modifier.size(18.dp))
                },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GoldPrimary,
                    unfocusedBorderColor = DarkCardBorder,
                    focusedContainerColor = DarkSurfaceElevated,
                    unfocusedContainerColor = DarkSurfaceElevated,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
            )
        }

        // Section Title
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(LivePulseRed)
                    )
                    Text(
                        text = "LIVE IN-PLAY FIXTURES (${filteredMatches.count { it.status == MatchStatus.LIVE }})",
                        color = TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.5.sp
                    )
                }

                Text(
                    text = "BACK / LAY",
                    color = GoldSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Matches List
        items(filteredMatches, key = { it.id }) { match ->
            MatchCard(
                match = match,
                onMatchClick = { onMatchClick(match.id) },
                onOddsClick = onOddsClick
            )
        }
    }
}

@Composable
fun MatchCard(
    match: CricketMatch,
    onMatchClick: () -> Unit,
    onOddsClick: (CricketMatch, String, String, BetType, Double) -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .clickable { onMatchClick() }
            .testTag("match_card_${match.id}")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Match Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (match.status == MatchStatus.LIVE) {
                        Surface(
                            color = LivePulseRed,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "● LIVE",
                                color = Color.White,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Text(
                        text = match.tournament,
                        color = TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = "Matched: ${match.totalMatchedVolume}",
                    color = GoldPrimary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Teams and live score lines
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Team A
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(text = match.teamAFlag, fontSize = 16.sp)
                        Text(
                            text = match.teamA,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            maxLines = 1
                        )
                    }
                    Text(
                        text = "${match.teamAScore} (${match.teamAOvers} ov)",
                        color = GoldSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                // Odds Buttons for Team A
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    // Back
                    OddsButton(
                        rate = match.matchOdds.teamABack,
                        volume = match.matchOdds.teamABackVolume,
                        isBack = true,
                        onClick = {
                            onOddsClick(match, match.teamA, "Match Odds", BetType.BACK, match.matchOdds.teamABack)
                        }
                    )
                    // Lay
                    OddsButton(
                        rate = match.matchOdds.teamALay,
                        volume = match.matchOdds.teamALayVolume,
                        isBack = false,
                        onClick = {
                            onOddsClick(match, match.teamA, "Match Odds", BetType.LAY, match.matchOdds.teamALay)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Team B
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(text = match.teamBFlag, fontSize = 16.sp)
                        Text(
                            text = match.teamB,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            maxLines = 1
                        )
                    }
                    Text(
                        text = "${match.teamBScore} (${match.teamBOvers} ov)",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Odds Buttons for Team B
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    // Back
                    OddsButton(
                        rate = match.matchOdds.teamBBack,
                        volume = match.matchOdds.teamBBackVolume,
                        isBack = true,
                        onClick = {
                            onOddsClick(match, match.teamB, "Match Odds", BetType.BACK, match.matchOdds.teamBBack)
                        }
                    )
                    // Lay
                    OddsButton(
                        rate = match.matchOdds.teamBLay,
                        volume = match.matchOdds.teamBLayVolume,
                        isBack = false,
                        onClick = {
                            onOddsClick(match, match.teamB, "Match Odds", BetType.LAY, match.matchOdds.teamBLay)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Live status footer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(DarkSurfaceElevated)
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = match.statusMessage,
                    color = TextPrimary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Match Center",
                        color = GoldPrimary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = GoldPrimary,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun OddsButton(
    rate: Double,
    volume: String,
    isBack: Boolean,
    onClick: () -> Unit
) {
    val bgColor = if (isBack) ExchangeBackBlue else ExchangeLayPink
    val labelColor = Color.White

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(6.dp),
        modifier = Modifier
            .width(58.dp)
            .height(38.dp)
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "%.2f".format(rate),
                color = labelColor,
                fontWeight = FontWeight.Black,
                fontSize = 12.sp
            )
            Text(
                text = volume,
                color = labelColor.copy(alpha = 0.8f),
                fontSize = 8.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
