package com.unibo.cyberopoli.data

import com.unibo.cyberopoli.data.models.game.GameAsset
import com.unibo.cyberopoli.data.models.game.GameEvent
import com.unibo.cyberopoli.data.models.game.GamePlayerRaw
import com.unibo.cyberopoli.data.models.game.GameTypeCell
import com.unibo.cyberopoli.data.models.lobby.LobbyMemberRaw
import com.unibo.cyberopoli.testing.member
import com.unibo.cyberopoli.testing.player
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

/** Rows as PostgREST returns them: guards the @SerialName mapping against accidental renames. */
class ModelSerializationTest {
    // Same settings supabase-kt uses by default.
    private val json = Json { ignoreUnknownKeys = true }

    private val userJson = """{"id":"u1","username":"ada","is_guest":false,"total_score":120,"created_at":"2026-12-03T10:00:00"}"""

    @Test
    fun decodesGamePlayersWithTheirUser() {
        val row =
            """
            {"lobby_id":"l1","lobby_created_at":"2026-12-03T10:00:00","game_id":"g1","user_id":"u1",
             "score":42,"cell_position":9,"round":2,"winner":false,"users":$userJson}
            """.trimIndent()

        val player = json.decodeFromString<GamePlayerRaw>(row)

        assertEquals(42, player.score)
        assertEquals(9, player.cellPosition)
        assertEquals("ada", player.user.username)
        assertEquals(120, player.user.totalScore)
    }

    @Test
    fun decodesLobbyMembersWithTheirUser() {
        val row =
            """
            {"lobby_id":"l1","lobby_created_at":"2026-12-03T10:00:00","user_id":"u1","ready":true,
             "joined_at":"2026-12-03T10:01:00","in_app":true,"users":$userJson,"extra_column":1}
            """.trimIndent()

        val member = json.decodeFromString<LobbyMemberRaw>(row)

        assertEquals(true, member.isReady)
        assertEquals("u1", member.user.id)
    }

    @Test
    fun decodesGameEventsWithTheirType() {
        val row =
            """
            {"lobby_id":"l1","lobby_created_at":"2026-12-03T10:00:00","game_id":"g1","sender_user_id":"u1",
             "recipient_user_id":null,"event_type":"BLOCK_PLAYER","value":null,"created_at":"2026-12-03T10:02:00+00:00"}
            """.trimIndent()

        val event = json.decodeFromString<GameEvent>(row)

        assertEquals(GameTypeCell.BLOCK_PLAYER, event.eventType)
        assertNull(event.recipientUserId)
    }

    @Test
    fun decodesGameAssets() {
        val row =
            """
            {"lobby_id":"l1","lobby_created_at":"2026-12-03T10:00:00","game_id":"g1","cell_id":10,
             "owner_id":"u1","placed_at_round":1,"expires_at_round":3}
            """.trimIndent()

        assertEquals(3, json.decodeFromString<GameAsset>(row).expiresAtRound)
    }

    @Test
    fun updatesNeverSendTheJoinedUser() {
        // PostgREST rejects unknown columns, so the @Transient user must stay out of update payloads.
        val playerColumns = json.encodeToJsonElement(GamePlayerSerializer, player("u1", 9)).jsonObject.keys
        val memberColumns = json.encodeToJsonElement(LobbyMemberSerializer, member("u1")).jsonObject.keys

        assertFalse("user" in playerColumns || "users" in playerColumns)
        assertFalse("user" in memberColumns || "users" in memberColumns)
    }

    private companion object {
        val GamePlayerSerializer =
            com.unibo.cyberopoli.data.models.game.GamePlayer
                .serializer()
        val LobbyMemberSerializer =
            com.unibo.cyberopoli.data.models.lobby.LobbyMember
                .serializer()
    }
}
