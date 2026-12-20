package com.partyx.app.rebuild

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Stable visual tokens copied from the current PARTY X interface.
 * New screens should use these tokens so the rebuild keeps the existing UI identity.
 */
object PartyXPalette {
    val Cyan = Color(0xFF4DE1E8)
    val Violet = Color(0xFF9B83FF)
    val Night = Color(0xFF080D1C)
    val Panel = Color(0xFF151F35)
    val Cream = Color(0xFFF3F6FF)
    val Muted = Color(0xFF9AAAC5)

    val HomeNight = Color(0xFF080D19)
    val HomePanel = Color(0xFF111B2D)
    val HomePanelSoft = Color(0xFF17243A)
    val HomeCyan = Color(0xFF52DCE8)
    val HomeViolet = Color(0xFF9B8BFF)
    val HomeWhite = Color(0xFFF4F7FF)
    val HomeMuted = Color(0xFF91A0B8)
}

enum class PartyXDestination {
    HOME,
    PRIVATE_ROOM,
    NOTIFICATIONS,
    CHAT,
    PROFILE,
    STORE,
    LEADERBOARD,
    CLANS,
    SETTINGS,
    GAME
}

@Immutable
data class PartyXNavigationState(
    val destination: PartyXDestination = PartyXDestination.HOME,
    val selectedGameId: String? = null
) {
    fun open(destination: PartyXDestination): PartyXNavigationState =
        copy(destination = destination)

    fun openGame(gameId: String): PartyXNavigationState =
        copy(destination = PartyXDestination.GAME, selectedGameId = gameId)
}

/** A single immutable snapshot for the rebuilt app shell. */
@Immutable
data class PartyXSessionState(
    val isSignedIn: Boolean = false,
    val username: String = "",
    val coins: Int = 0,
    val gems: Int = 0,
    val level: Int = 1,
    val trophies: Int = 0
)
