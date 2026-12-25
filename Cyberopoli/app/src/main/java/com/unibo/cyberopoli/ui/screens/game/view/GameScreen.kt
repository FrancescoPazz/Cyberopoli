package com.unibo.cyberopoli.ui.screens.game.view

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.data.models.game.GameDialogData
import com.unibo.cyberopoli.data.models.game.GameTypeCell
import com.unibo.cyberopoli.ui.components.AppLifecycleTracker
import com.unibo.cyberopoli.ui.components.AppLifecycleTrackerScreenContext
import com.unibo.cyberopoli.ui.navigation.CyberopoliRoute
import com.unibo.cyberopoli.ui.screens.game.view.composables.DialogStyle
import com.unibo.cyberopoli.ui.screens.game.view.composables.GameContent
import com.unibo.cyberopoli.ui.screens.game.view.composables.GameDialog
import com.unibo.cyberopoli.ui.screens.game.view.composables.GameStarterEffect
import com.unibo.cyberopoli.ui.screens.game.view.composables.LoadingQuestionDialog
import com.unibo.cyberopoli.ui.screens.game.view.composables.QuestionResultDialog
import com.unibo.cyberopoli.ui.screens.game.view.composables.rememberBoardMotion
import com.unibo.cyberopoli.ui.screens.game.viewmodel.GameParams
import com.unibo.cyberopoli.ui.screens.loading.view.LoadingScreen

@Composable
fun GameScreen(
    navController: NavHostController,
    gameParams: GameParams,
) {
    val game by gameParams.game
    val user by gameParams.user
    val player by gameParams.player
    val players by gameParams.players
    val dialogData by gameParams.dialogData
    val isLoadingQuestion by gameParams.isLoadingQuestion
    val motion = rememberBoardMotion(gameParams)

    AppLifecycleTracker(
        context = AppLifecycleTrackerScreenContext.GAME,
        setInApp = gameParams.setInApp,
        user = user ?: player?.user!!,
    ) {
        navController.navigate(CyberopoliRoute.Home) {
            launchSingleTop = true
            restoreState = true
        }
        gameParams.leaveLobby(user!!)
    }

    GameStarterEffect(gameParams)

    val isPlaying = game != null && players != null && player != null
    var leave by remember { mutableStateOf<(() -> Unit)?>(null) }

    BackHandler {
        val leaveForHome = {
            gameParams.resetGame()
            gameParams.leaveLobby(user!!)
            navController.navigate(CyberopoliRoute.Home) {
                launchSingleTop = true
                restoreState = true
            }
        }
        if (isPlaying) leave = leaveForHome else leaveForHome()
    }

    if (!isPlaying) {
        if (gameParams.gameOver.value) {
            LaunchedEffect(Unit) { gameParams.refreshUserData() }
            val hasWon = player?.winner ?: false
            val dialogTitle =
                if (hasWon) stringResource(R.string.you_win) else stringResource(R.string.you_lose)
            val dialogMessage =
                if (hasWon) {
                    stringResource(R.string.congratulations_you_won)
                } else {
                    stringResource(R.string.better_luck_next_time)
                }
            GameDialog(
                title = dialogTitle,
                message = dialogMessage,
                options = listOf(stringResource(R.string.ok)),
                onOptionSelected = {
                    navController.navigate(CyberopoliRoute.Profile) {
                        launchSingleTop = true
                        restoreState = true
                    }
                    gameParams.resetGame()
                },
                onDismiss = { },
            )
        } else {
            LoadingScreen()
        }
    } else {
        GameContent(
            navController = navController,
            gameParams = gameParams,
            motion = motion,
            onLeave = { leave = it },
        )
    }

    leave?.takeIf { isPlaying }?.let { LeaveDialog(onLeave = it, onStay = { leave = null }) }

    // What the roll or the cell has to say comes once the die has landed and the pawn has arrived.
    if (isLoadingQuestion && !motion.isMoving) {
        LoadingQuestionDialog()
    }

    dialogData?.takeUnless { motion.isMoving }?.let { data ->
        var helpTitle: String? = null
        var helpMessage: String? = null

        val (title, message, options) =
            when (data) {
                is GameDialogData.ChanceQuestion ->
                    Triple(
                        stringResource(data.titleRes),
                        stringResource(data.promptRes),
                        data.optionsRes.map { stringResource(it) },
                    )

                is GameDialogData.HackerStatement ->
                    Triple(
                        data.titleString ?: stringResource(data.titleRes),
                        data.contentString ?: stringResource(data.contentRes),
                        listOf(stringResource(R.string.ok)),
                    )

                is GameDialogData.BlockChoice -> {
                    helpTitle = data.helpTitleRes?.let { stringResource(it) }
                    helpMessage = data.helpMessageRes?.let { stringResource(it) }
                    Triple(
                        stringResource(data.titleRes),
                        "",
                        data.players.map { it.user?.username ?: it.userId },
                    )
                }

                is GameDialogData.SubscribeChoice ->
                    Triple(
                        stringResource(data.titleRes),
                        data.messageArgs?.let { args ->
                            stringResource(
                                data.messageRes,
                                *args.toTypedArray(),
                            )
                        }
                            ?: stringResource(data.messageRes),
                        data.optionsRes.map { stringResource(it) },
                    )

                is GameDialogData.MakeContentChoice ->
                    Triple(
                        stringResource(data.titleRes),
                        data.messageArgs?.let { args ->
                            stringResource(
                                data.messageRes,
                                *args.toTypedArray(),
                            )
                        }
                            ?: stringResource(data.messageRes),
                        data.optionsRes.mapIndexed { index, resId ->
                            val args = data.optionsArgs?.getOrNull(index)
                            if (args != null) {
                                stringResource(resId, *args.toTypedArray())
                            } else {
                                stringResource(resId)
                            }
                        },
                    )

                is GameDialogData.QuestionResult ->
                    Triple(
                        stringResource(data.titleRes),
                        data.messageArgs?.let { args ->
                            stringResource(
                                data.messageRes,
                                *args.toTypedArray(),
                            )
                        }
                            ?: stringResource(data.messageRes),
                        data.optionsRes.map { stringResource(it) },
                    )

                is GameDialogData.Alert ->
                    Triple(
                        stringResource(data.titleRes),
                        data.messageArgs?.let { args ->
                            stringResource(
                                data.messageRes,
                                *args.toTypedArray(),
                            )
                        }
                            ?: stringResource(data.messageRes),
                        data.optionsRes?.map { stringResource(it) } ?: listOf(stringResource(R.string.ok)),
                    )
            }

        if (dialogData is GameDialogData.QuestionResult) {
            QuestionResultDialog(
                data = dialogData as GameDialogData.QuestionResult,
                onDismiss = { gameParams.onResultDismiss() },
            )
        } else {
            val playerCell =
                gameParams.cells.value
                    ?.getOrNull(player?.cellPosition ?: -1)
                    ?.type
            GameDialog(
                title = title,
                message = message,
                options = options,
                style = data.dialogStyle(),
                cellType = data.cellType(playerCell),
                helpTitle = helpTitle,
                helpMessage = helpMessage,
                onOptionSelected = { index ->
                    gameParams.onDialogOptionSelected(index)
                },
                onDismiss = {
                    gameParams.onResultDismiss()
                },
            )
        }
    }
}

@Composable
private fun LeaveDialog(
    onLeave: () -> Unit,
    onStay: () -> Unit,
) {
    GameDialog(
        title = stringResource(R.string.leave_match_title),
        message = stringResource(R.string.leave_match_message),
        options = listOf(stringResource(R.string.stay), stringResource(R.string.exit)),
        onOptionSelected = { index ->
            onStay()
            if (index == 1) onLeave()
        },
        onDismiss = onStay,
    )
}

// Questions list their answers one per row; the other dialogs are a choice.
private fun GameDialogData.dialogStyle() =
    when (this) {
        is GameDialogData.ChanceQuestion, is GameDialogData.BlockChoice -> DialogStyle.Answers
        else -> DialogStyle.Choice
    }

// The cell a dialog comes from; offers to subscribe or post come from the cell the player stands on.
private fun GameDialogData.cellType(playerCell: GameTypeCell?): GameTypeCell? =
    when (this) {
        is GameDialogData.ChanceQuestion -> GameTypeCell.CHANCE
        is GameDialogData.BlockChoice -> blockType
        is GameDialogData.HackerStatement -> GameTypeCell.HACKER
        is GameDialogData.SubscribeChoice, is GameDialogData.MakeContentChoice -> playerCell
        else -> null
    }
