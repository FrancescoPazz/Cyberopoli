package com.unibo.cyberopoli.game

import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.data.models.game.GameAsset
import com.unibo.cyberopoli.data.models.game.GameCell
import com.unibo.cyberopoli.data.models.game.GameDialogData
import com.unibo.cyberopoli.data.models.game.GameRules
import com.unibo.cyberopoli.data.models.game.GameTypeCell
import com.unibo.cyberopoli.data.models.game.Landing
import com.unibo.cyberopoli.data.models.game.LandingContext
import com.unibo.cyberopoli.data.models.game.PERIMETER_PATH
import com.unibo.cyberopoli.testing.CREATED_AT
import com.unibo.cyberopoli.testing.GAME_ID
import com.unibo.cyberopoli.testing.LOBBY_ID
import com.unibo.cyberopoli.testing.player
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GameRulesTest {
    private val me = player("me", cellPosition = 9, score = 8)
    private val tiktok = GameCell("9", GameTypeCell.TIKTOK, "TikTok", value = 12)

    private fun asset(
        owner: String,
        expires: Int = 2,
    ) = GameAsset(LOBBY_ID, CREATED_AT, GAME_ID, cellId = 9, ownerId = owner, placedAtRound = 1, expiresAtRound = expires)

    private fun land(
        assets: List<GameAsset> = emptyList(),
        subscriptions: List<GameTypeCell> = emptyList(),
        hasVpn: Boolean = false,
        blocked: Set<String> = emptySet(),
        cell: GameCell = tiktok,
    ) = GameRules.landing(cell, LandingContext(me, assets, subscriptions, hasVpn, blocked))

    // Movement

    @Test
    fun pathFollowsThePerimeterAndWrapsAround() {
        assertEquals(PERIMETER_PATH.subList(1, 4), GameRules.path(PERIMETER_PATH[0], 3))
        assertEquals(listOf(PERIMETER_PATH.last(), PERIMETER_PATH[0]), GameRules.path(PERIMETER_PATH[PERIMETER_PATH.size - 2], 2))
    }

    @Test
    fun noPathOffThePerimeterOrWithoutDice() {
        assertTrue(GameRules.path(position = 0, pips = 3).isEmpty())
        assertTrue(GameRules.path(PERIMETER_PATH[0], pips = 0).isEmpty())
    }

    @Test
    fun aRoundIsCompletedOnlyWhenPassingTheStart() {
        assertTrue(GameRules.completesRound(PERIMETER_PATH.last(), 1))
        assertFalse(GameRules.completesRound(PERIMETER_PATH[0], 6))
        assertFalse(GameRules.completesRound(position = 0, pips = 6))
    }

    @Test
    fun theFifthRoundIsTheLast() {
        assertFalse(GameRules.isLastRound(4))
        assertTrue(GameRules.isLastRound(5))
    }

    // Turns

    @Test
    fun turnsGoRoundInPlayerOrder() {
        val players = listOf(player("a", 8), player("b", 8), player("c", 8))
        assertEquals("b", GameRules.nextTurn(players, "a"))
        assertEquals("a", GameRules.nextTurn(players, "c"))
        assertEquals("a", GameRules.nextTurn(players, "someone-who-left"))
        assertNull(GameRules.nextTurn(emptyList(), "a"))
    }

    // Landing

    @Test
    fun specialCellsOpenTheirEvent() {
        assertEquals(Landing.Start, land(cell = GameCell("8", GameTypeCell.START, "Start")))
        listOf(GameTypeCell.CHANCE, GameTypeCell.HACKER, GameTypeCell.VPN, GameTypeCell.BLOCK_PLAYER, GameTypeCell.BROKEN_ROUTER)
            .forEach { assertEquals(Landing.Event(it), land(cell = GameCell("x", it, "x"))) }
    }

    @Test
    fun aFreeSocialCellOffersSubscriptionFirstThenContent() {
        assertEquals(Landing.OfferSubscription, land())
        assertEquals(Landing.OfferContent, land(subscriptions = listOf(GameTypeCell.TIKTOK)))
    }

    @Test
    fun nothingHappensOnYourOwnContent() = assertEquals(Landing.OwnContent, land(assets = listOf(asset("me"))))

    @Test
    fun someoneElsesContentMustBePaidUpToYourScore() {
        // The cell asks 12 but the player only has 8 points.
        assertEquals(Landing.PayOwner("other", amount = 8), land(assets = listOf(asset("other"))))
    }

    @Test
    fun vpnAndBlockedOwnersSaveYouFromPaying() {
        assertEquals(Landing.ProtectedByVpn, land(assets = listOf(asset("other")), hasVpn = true))
        assertEquals(Landing.OwnerBlocked, land(assets = listOf(asset("other")), blocked = setOf("other")))
    }

    // Assets and scores

    @Test
    fun contentExpiresAfterTheOwnerPassesOnItEnoughTimes() {
        assertEquals(1, GameRules.afterOwnerPasses(asset("me", expires = 2))?.expiresAtRound)
        assertNull(GameRules.afterOwnerPasses(asset("me", expires = 1)))
    }

    @Test
    fun hackerStatementsAlwaysCostPoints() {
        assertEquals(-4, GameRules.hackerPenalty(4))
        assertEquals(-4, GameRules.hackerPenalty(-4))
    }

    @Test
    fun chanceQuestionsWinOrLoseTheirPoints() {
        val question = GameDialogData.ChanceQuestion(R.string.chance_question_title_1, 0, listOf(1, 2), correctIndex = 1, points = 7)
        assertEquals(7, GameRules.chanceScore(1, question))
        assertEquals(-7, GameRules.chanceScore(0, question))
    }
}
