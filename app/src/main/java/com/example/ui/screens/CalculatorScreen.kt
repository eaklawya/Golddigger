package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.CalculatorState
import com.example.ui.theme.*

@Composable
fun CalculatorScreen(
    calcState: CalculatorState,
    onRecalculateHedge: (String, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var backOdds by remember { mutableStateOf(calcState.backOdds) }
    var backStake by remember { mutableStateOf(calcState.backStake) }
    var currentLayOdds by remember { mutableStateOf(calcState.currentLayOdds) }

    var converterOdds by remember { mutableStateOf("1.85") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Title banner
        item {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Calculate, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(24.dp))
                    Text(
                        text = "EXCHANGE BOOKIE & HEDGE TOOLS",
                        color = GoldPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Black
                    )
                }
                Text(
                    text = "Lock in guaranteed risk-free profit (Greenbook) & Dutching calculations",
                    color = TextSecondary,
                    fontSize = 11.sp
                )
            }
        }

        // Greenbook Hedge Calculator Card
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "GREENBOOK HEDGE CALCULATOR",
                            color = TextPrimary,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp
                        )
                        Surface(
                            color = ProfitGreenSurface,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "100% RISK FREE",
                                color = ProfitGreen,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }

                    // Inputs Row 1: Back Odds & Stake
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = backOdds,
                            onValueChange = {
                                backOdds = it
                                onRecalculateHedge(backOdds, backStake, currentLayOdds)
                            },
                            label = { Text("Initial Back Odds", fontSize = 10.sp) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ExchangeBackBlue,
                                unfocusedBorderColor = DarkCardBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("back_odds_input")
                        )

                        OutlinedTextField(
                            value = backStake,
                            onValueChange = {
                                backStake = it
                                onRecalculateHedge(backOdds, backStake, currentLayOdds)
                            },
                            label = { Text("Back Stake (₹)", fontSize = 10.sp) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GoldPrimary,
                                unfocusedBorderColor = DarkCardBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("back_stake_input")
                        )
                    }

                    // Inputs Row 2: Current In-Play Lay Odds
                    OutlinedTextField(
                        value = currentLayOdds,
                        onValueChange = {
                            currentLayOdds = it
                            onRecalculateHedge(backOdds, backStake, currentLayOdds)
                        },
                        label = { Text("Current In-Play Lay Odds (Khai Rate)", fontSize = 11.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ExchangeLayPink,
                            unfocusedBorderColor = DarkCardBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lay_odds_input")
                    )

                    // Results Box
                    Surface(
                        color = if (calcState.isHedgingProfitable) ProfitGreenSurface else DarkSurfaceElevated,
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (calcState.isHedgingProfitable) ProfitGreen else DarkCardBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "RECOMMENDED LAY STAKE",
                                        color = TextSecondary,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "₹${"%,.2f".format(calcState.layStakeResult)}",
                                        color = ExchangeLayPinkLight,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "GUARANTEED GREEN PROFIT",
                                        color = TextSecondary,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "+₹${"%,.2f".format(calcState.guaranteedProfit)}",
                                        color = ProfitGreen,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                            }

                            Divider(color = DarkCardBorder.copy(alpha = 0.5f))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = ProfitGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (calcState.isHedgingProfitable)
                                        "Position is fully locked in profit regardless of who wins the match."
                                    else
                                        "Lay odds must be lower than Back odds for profitable greenbook.",
                                    color = TextPrimary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // Odds & Probability Converter Card
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "ODDS & WIN PROBABILITY CONVERTER",
                        color = TextPrimary,
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp
                    )

                    OutlinedTextField(
                        value = converterOdds,
                        onValueChange = { converterOdds = it },
                        label = { Text("Decimal Odds (e.g. 1.85)") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GoldPrimary,
                            unfocusedBorderColor = DarkCardBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    val oddsVal = converterOdds.toDoubleOrNull() ?: 1.0
                    val impliedProb = if (oddsVal > 0) (1.0 / oddsVal * 100).coerceIn(0.0, 100.0) else 0.0
                    val indianRatePaisa = if (oddsVal >= 1.0) ((oddsVal - 1.0) * 100).toInt() else 0

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            color = DarkSurfaceElevated,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("Implied Win %", color = TextMuted, fontSize = 10.sp)
                                Text("%.1f%%".format(impliedProb), color = GoldPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Surface(
                            color = DarkSurfaceElevated,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("Indian Bhav (Paisa)", color = TextMuted, fontSize = 10.sp)
                                Text("${indianRatePaisa}p", color = CrimsonAccent, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
