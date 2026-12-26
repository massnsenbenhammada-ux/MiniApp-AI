package com.massnsenbenhammada.minappai

import com.massnsenbenhammada.minappai.fixtures.DailyTasksScreenFixture
import com.massnsenbenhammada.minappai.fixtures.EventScreenFixture
import com.massnsenbenhammada.minappai.fixtures.ExchangeScreenFixture
import com.massnsenbenhammada.minappai.fixtures.MainListScreenFixture
import com.massnsenbenhammada.minappai.fixtures.WalletScreenFixture
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GoldenFixtureStructureTest {
    @Test
    fun fiveMiniAppScreensRemainIndependentAndExtractable() {
        val screens =
            listOf(
                MainListScreenFixture.root(),
                DailyTasksScreenFixture.root(),
                ExchangeScreenFixture.root(),
                WalletScreenFixture.root(),
                EventScreenFixture.root(),
            )

        assertEquals(5, screens.size)
        screens.forEach { screen ->
            val extracted = TelegramInspectionPolicy.extract(TelegramInspectionPolicy.TELEGRAM_PACKAGE, screen)
            assertNotNull(extracted)
            assertTrue(extracted.orEmpty().isNotEmpty())
        }
    }

    @Test
    fun walletDescriptionContainingWithdrawIsDisplayOnly() {
        val elements =
            TelegramInspectionPolicy
                .extract(
                    TelegramInspectionPolicy.TELEGRAM_PACKAGE,
                    WalletScreenFixture.root(),
                ).orEmpty()
        val description = elements.single { it.text == "withdraw your bonus" }
        val meaning = SemanticUnderstanding.interpret(description)

        assertEquals(false, description.clickable)
        assertEquals(SemanticIntent.DISPLAY, meaning.intent)
        assertEquals(SemanticRisk.LOW, meaning.risk)
    }

    @Test
    fun exchangeCardDescendantIsNotConfusedWithStandaloneExchangeButton() {
        val elements =
            TelegramInspectionPolicy
                .extract(
                    TelegramInspectionPolicy.TELEGRAM_PACKAGE,
                    ExchangeScreenFixture.root(),
                ).orEmpty()
        val labels = elements.filter { it.text == "ÉCHANGER" }

        assertEquals(2, labels.size)
        assertEquals(false, labels[0].clickable)
        assertEquals(SemanticIntent.DISPLAY, SemanticUnderstanding.interpret(labels[0]).intent)
        assertEquals(true, labels[1].clickable)
        assertEquals(SemanticIntent.TRANSFER, SemanticUnderstanding.interpret(labels[1]).intent)
        assertEquals(
            ActionRisk.CONFIRM_REQUIRED,
            SemanticUnderstanding.interpret(labels[1]).actionRisk,
        )
    }

    @Test
    fun progressAndRewardLabelsRemainVisibleInDailyAndEventFixtures() {
        val daily =
            TelegramInspectionPolicy
                .extract(
                    TelegramInspectionPolicy.TELEGRAM_PACKAGE,
                    DailyTasksScreenFixture.root(),
                ).orEmpty()
        val event =
            TelegramInspectionPolicy
                .extract(
                    TelegramInspectionPolicy.TELEGRAM_PACKAGE,
                    EventScreenFixture.root(),
                ).orEmpty()

        assertTrue(daily.any { it.text == "3 / 7" })
        assertTrue(daily.any { it.text == "+200" })
        assertTrue(event.any { it.text == "NOUVEAU" })
        assertTrue(event.any { it.text == "0/10" })
    }
}
