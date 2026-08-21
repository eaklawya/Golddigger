package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FastDepositDialog(
    onDismiss: () -> Unit,
    onConfirmDeposit: (Long, String) -> Unit
) {
    var selectedAmount by remember { mutableStateOf(10000L) }
    var customAmountText by remember { mutableStateOf("") }
    var selectedMethod by remember { mutableStateOf("Instant UPI / GPay / PhonePe") }

    val presetAmounts = listOf(1000L, 5000L, 10000L, 25000L, 50000L, 100000L)
    val methods = listOf("Instant UPI / GPay / PhonePe", "IMPS / NetBanking", "Crypto USDT / TRC20")

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = DarkSurface,
            border = androidx.compose.foundation.BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "INSTANT DEPOSIT",
                            color = GoldPrimary,
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp
                        )
                        Text(
                            text = "Instant 24x7 automated chips crediting",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = TextSecondary)
                    }
                }

                // Preset amount grid
                Text(
                    text = "SELECT AMOUNT",
                    color = TextMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )

                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(86.dp)
                ) {
                    items(presetAmounts) { amt ->
                        val isSelected = selectedAmount == amt && customAmountText.isEmpty()
                        Surface(
                            color = if (isSelected) HighDensityPrimaryContainer else HighDensitySurfaceElevated,
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isSelected) HighDensityPrimary else HighDensityBorder
                            ),
                            modifier = Modifier.clickable {
                                selectedAmount = amt
                                customAmountText = ""
                            }
                        ) {
                            Text(
                                text = "₹${"%,d".format(amt)}",
                                color = if (isSelected) HighDensityOnPrimaryContainer else HighDensityTextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(vertical = 10.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }

                // Custom amount field
                OutlinedTextField(
                    value = customAmountText,
                    onValueChange = { customAmountText = it },
                    label = { Text("Or Enter Custom Amount (₹)") },
                    placeholder = { Text("e.g. 15000") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = HighDensityPrimary,
                        unfocusedBorderColor = HighDensityBorder,
                        focusedTextColor = HighDensityTextPrimary,
                        unfocusedTextColor = HighDensityTextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Method selector
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "PAYMENT CHANNEL",
                        color = HighDensityTextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )

                    methods.forEach { method ->
                        val isSelected = selectedMethod == method
                        Surface(
                            color = if (isSelected) HighDensityPrimaryContainer else HighDensitySurfaceElevated,
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isSelected) HighDensityPrimary else HighDensityBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedMethod = method }
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (method.contains("UPI")) Icons.Default.QrCode else Icons.Default.AccountBalance,
                                    contentDescription = null,
                                    tint = if (isSelected) HighDensityOnPrimaryContainer else HighDensityTextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = method,
                                    color = if (isSelected) HighDensityOnPrimaryContainer else HighDensityTextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }

                val finalAmount = customAmountText.toLongOrNull() ?: selectedAmount

                Button(
                    onClick = { onConfirmDeposit(finalAmount, selectedMethod) },
                    colors = ButtonDefaults.buttonColors(containerColor = HighDensityPrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(
                        text = "PROCEED DEPOSIT ₹${"%,d".format(finalAmount)}",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FastWithdrawDialog(
    userBalance: Long,
    onDismiss: () -> Unit,
    onConfirmWithdraw: (Long, String) -> Unit
) {
    var withdrawAmountText by remember { mutableStateOf("10000") }
    var accountOrUpi by remember { mutableStateOf("reddy.trader@okaxis") }

    val withdrawAmt = withdrawAmountText.toLongOrNull() ?: 0L
    val isValid = withdrawAmt in 500..userBalance

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = DarkSurface,
            border = androidx.compose.foundation.BorderStroke(1.dp, CrimsonAccent.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "INSTANT WITHDRAWAL",
                            color = CrimsonAccent,
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp
                        )
                        Text(
                            text = "Available to withdraw: ₹${"%,d".format(userBalance)}",
                            color = ProfitGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = TextSecondary)
                    }
                }

                OutlinedTextField(
                    value = withdrawAmountText,
                    onValueChange = { withdrawAmountText = it },
                    label = { Text("Withdraw Amount (₹)") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CrimsonAccent,
                        unfocusedBorderColor = DarkCardBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = accountOrUpi,
                    onValueChange = { accountOrUpi = it },
                    label = { Text("UPI ID or Bank Account / IFSC") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CrimsonAccent,
                        unfocusedBorderColor = DarkCardBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Surface(
                    color = DarkSurfaceElevated,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = null,
                            tint = ProfitGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "100% Guaranteed 5-15 minute settlement with 0% fee.",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }

                Button(
                    onClick = { onConfirmWithdraw(withdrawAmt, accountOrUpi) },
                    enabled = isValid,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrimsonAccent,
                        disabledContainerColor = DarkSurfaceElevated
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(
                        text = if (isValid) "REQUEST WITHDRAWAL (₹${"%,d".format(withdrawAmt)})" else "ENTER VALID AMOUNT",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}
