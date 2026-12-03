package com.unibo.cyberopoli.data.models.lobby

enum class LobbyStatus(
    val value: String,
) {
    WAITING("waiting"),
    IN_PROGRESS("in_progress"),
    FINISHED("finished"),
}
