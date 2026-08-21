package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.ExchangeRepository
import com.example.model.BetType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("ReddyBook", appName)
  }

  @Test
  fun `test place bet and ledger transaction`() {
    val repository = ExchangeRepository()
    val initialMatches = repository.matches.value
    val match = initialMatches.first()
    val initialBalance = repository.userProfile.value.balance

    val placed = repository.placeBet(
      match = match,
      selectionName = match.teamA,
      marketName = "Match Odds",
      betType = BetType.BACK,
      odds = 1.50,
      stake = 5000
    )

    assertTrue(placed)
    assertEquals(initialBalance - 5000, repository.userProfile.value.balance)
    assertEquals(5000L + 5000L, repository.userProfile.value.totalExposure) // 5000 initial + 5000 new
  }
}
