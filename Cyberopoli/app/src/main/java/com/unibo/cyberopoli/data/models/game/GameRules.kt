package com.unibo.cyberopoli.data.models.game

import kotlin.math.abs

const val DICE_FACES = 6
const val MAX_ROUNDS = 5
const val ROUND_COMPLETION_POINTS = 10
const val MIN_PUBLICATION_COST = 10
const val MAX_PUBLICATION_COST = 15
private const val MAX_INITIAL_SCORE = 60
private const val MIN_INITIAL_SCORE = 40

/** What happens when a player stops on a cell. */
sealed interface Landing {
    data object Start : Landing

    /** A special cell that opens its own dialog (chance, hacker, block, VPN, broken router). */
    data class Event(
        val type: GameTypeCell,
    ) : Landing

    /** Free social cell the player is not subscribed to yet. */
    data object OfferSubscription : Landing

    /** Free social cell the player is subscribed to: they can publish content there. */
    data object OfferContent : Landing

    data object OwnContent : Landing

    data object ProtectedByVpn : Landing

    data object OwnerBlocked : Landing

    data class PayOwner(
        val ownerId: String,
        val amount: Int,
    ) : Landing
}

/** What the landing player has going for them when they stop on a cell. */
data class LandingContext(
    val me: GamePlayer,
    val assets: List<GameAsset>,
    val subscriptions: List<GameTypeCell>,
    val hasVpn: Boolean,
    val blockedPlayerIds: Set<String>,
)

/** Pure Cyberopoli rules: no Android, no backend, no coroutines. */
object GameRules {
    private val eventCells =
        setOf(
            GameTypeCell.CHANCE,
            GameTypeCell.HACKER,
            GameTypeCell.BLOCK_CONTENT,
            GameTypeCell.BLOCK_PLAYER,
            GameTypeCell.VPN,
            GameTypeCell.BROKEN_ROUTER,
        )

    /** Starting score: one point less for every two hours of weekly phone usage, within [40, 60]. */
    fun initialScore(weeklyUsageHours: Double): Int {
        val reduction = (weeklyUsageHours / 2.0).toInt()
        return (MAX_INITIAL_SCORE - reduction).coerceIn(MIN_INITIAL_SCORE, MAX_INITIAL_SCORE)
    }

    /** Cells visited, in order, moving [pips] forward from [position]; empty when [position] is not on the perimeter. */
    fun path(
        position: Int,
        pips: Int,
    ): List<Int> {
        val start = PERIMETER_PATH.indexOf(position)
        if (start == -1 || pips <= 0) return emptyList()
        return (1..pips).map { step -> PERIMETER_PATH[(start + step) % PERIMETER_PATH.size] }
    }

    /** True when the move passes the start cell, completing a round. */
    fun completesRound(
        position: Int,
        pips: Int,
    ): Boolean {
        val start = PERIMETER_PATH.indexOf(position)
        return start != -1 && start + pips >= PERIMETER_PATH.size
    }

    fun isLastRound(round: Int): Boolean = round == MAX_ROUNDS

    /** The player after [currentTurnUserId] in [players] order, wrapping around; null without players. */
    fun nextTurn(
        players: List<GamePlayer>,
        currentTurnUserId: String,
    ): String? {
        if (players.isEmpty()) return null
        val current = players.indexOfFirst { it.userId == currentTurnUserId }
        return players[(current + 1) % players.size].userId
    }

    fun landing(
        cell: GameCell,
        context: LandingContext,
    ): Landing {
        val owner = context.assets.firstOrNull { it.cellId.toString() == cell.id }?.ownerId
        return when {
            cell.type == GameTypeCell.START -> Landing.Start
            cell.type in eventCells -> Landing.Event(cell.type)
            owner == null && cell.type in context.subscriptions -> Landing.OfferContent
            owner == null -> Landing.OfferSubscription
            owner == context.me.userId -> Landing.OwnContent
            context.hasVpn -> Landing.ProtectedByVpn
            owner in context.blockedPlayerIds -> Landing.OwnerBlocked
            else -> Landing.PayOwner(owner, amount = minOf(cell.value ?: 0, context.me.score))
        }
    }

    /** The owner's content after they pass on it again: one turn shorter, or null when it expires. */
    fun afterOwnerPasses(asset: GameAsset): GameAsset? =
        if (asset.expiresAtRound > 1) asset.copy(expiresAtRound = asset.expiresAtRound - 1) else null

    /** Hacker statements always cost points, whatever sign they were written with. */
    fun hackerPenalty(points: Int): Int = -abs(points)

    fun chanceScore(
        answerIndex: Int,
        question: GameDialogData.ChanceQuestion,
    ): Int = if (answerIndex == question.correctIndex) question.points else -question.points
}
