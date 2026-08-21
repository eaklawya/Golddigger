package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BetType
import com.example.ui.ActiveBetSlip
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BetSlipBottomSheet(
    slip: ActiveBetSlip,
    userBalance: Long,
    onStakeChange: (Long) -> Unit,
    onSubmitBet: () -> Unit,
    onDismiss: () -> Unit
) {
    val isBack = slip.betType == BetType.BACK
    val primaryThemeColor = if (isBack) ExchangeBackBlue else ExchangeLayPink
    val surfaceThemeColor = if (isBack) ExchangeBackBlueSurface else ExchangeLayPinkSurface

    val potentialProfit = if (isBack) {
        ((slip.initialOdds - 1.0) * slip.stake).toLong()
    } else {
        slip.stake
    }

    val liability = if (isBack) {
        slip.stake
    } else {
        ((slip.initialOdds - 1.0) * slip.stake).toLong()
    }

    val stakePresets = listOf(500L, 1000L, 2000L, 5000L, 10000L, 25000L, 50000L)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface,
        dragHandle = { BottomSheetDefaults.DragHandle(color = primaryThemeColor) },
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header: Bet Type & Match Info
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = primaryThemeColor,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = if (isBack) "BACK (LAGAI)" else "LAY (KHAI)",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    Column {
                        Text(
                            text = slip.selectionName,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "${slip.match.teamA} vs ${slip.match.teamB} • ${slip.marketName}",
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close slip",
                        tint = TextSecondary
                    )
                }
            }

            // Odds & Stake Box
            Surface(
                color = surfaceThemeColor,
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, primaryThemeColor.copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Odds Box
                    Column {
                        Text(
                            text = "ODDS / RATE",
                            color = TextSecondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "%.2f".format(slip.initialOdds),
                            color = primaryThemeColor,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black
                        )
                    }

                    // Stake Stepper
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = DarkSurface,
                            shape = CircleShape,
                            modifier = Modifier
                                .size(36.dp)
                                .clickable {
                                    if (slip.stake > 500) onStakeChange(slip.stake - 500)
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Remove,
                                    contentDescription = "Decrease stake",
                                    tint = TextPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Surface(
                            color = DarkSurface,
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder),
                            modifier = Modifier.widthIn(min = 100.dp)
                        ) {
                            Text(
                                text = "₹${"%,d".format(slip.stake)}",
                                color = GoldPrimary,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Black,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }

                        Surface(
                            color = DarkSurface,
                            shape = CircleShape,
                            modifier = Modifier
                                .size(36.dp)
                                .clickable {
                                    onStakeChange(slip.stake + 500)
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Increase stake",
                                    tint = TextPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Quick Stake Preset Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(stakePresets) { preset ->
                    val isSelected = slip.stake == preset
                    Surface(
                        color = if (isSelected) primaryThemeColor else DarkSurfaceElevated,
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isSelected) primaryThemeColor else DarkCardBorder
                        ),
                        modifier = Modifier.clickable { onStakeChange(preset) }
                    ) {
                        Text(
                            text = "+₹${preset / 1000}K",
                            color = if (isSelected) Color.White else TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                item {
                    Surface(
                        color = DarkSurfaceElevated,
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.5f)),
                        modifier = Modifier.clickable { onStakeChange(userBalance) }
                    ) {
                        Text(
                            text = "MAX",
                            color = GoldPrimary,
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Calculations Breakdown (Profit vs Exposure)
            Surface(
                color = DarkSurfaceElevated,
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "NET LIABILITY / RISK",
                            color = TextMuted,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "₹${"%,d".format(liability)}",
                            color = LossRed,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(30.dp)
                            .background(DarkCardBorder)
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "POTENTIAL PROFIT",
                            color = TextMuted,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "+₹${"%,d".format(potentialProfit)}",
                            color = ProfitGreen,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Submit Button
            val hasEnoughBalance = userBalance >= liability
            Button(
                onClick = onSubmitBet,
                enabled = hasEnoughBalance,
                colors = ButtonDefaults.buttonColors(
                    containerColor = primaryThemeColor,
                    disabledContainerColor = DarkSurfaceElevated
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("place_bet_button")
            ) {
                Text(
                    text = if (hasEnoughBalance) "CONFIRM & PLACE BET (₹${"%,d".format(slip.stake)})" else "INSUFFICIENT BALANCE",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.5.sp,
                    color = if (hasEnoughBalance) Color.White else TextMuted
                )
            }
        }
    }
}
