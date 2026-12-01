package com.mohitsatr.game.ui.game

import android.annotation.SuppressLint
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.mohitsatr.game.R
import com.mohitsatr.game.ui.CBoard
import com.mohitsatr.game.ui.Cell
import com.mohitsatr.game.ui.GameKey
import com.mohitsatr.game.ui.game.components.GameKeyboard
import com.mohitsatr.game.ui.game.components.GameMenu
import com.mohitsatr.game.ui.game.components.board.DrawGameBoard
import com.mohitsatr.ui.SudokuBoardColors.LocalBoardColors
import kotlin.time.Duration

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun GameScreen(
    game: CBoard,
    onBack: () -> Unit,
) {
    val localView = LocalView.current // for vibration

    var restartButtonAngleState by remember { mutableFloatStateOf(0f) }
    val restartButtonAnimation: Float by animateFloatAsState(
        targetValue = restartButtonAngleState,
        animationSpec = tween(durationMillis = 250), label = "restartButtonAnimation"
    )

    // without this, timer won't start when board is loaded
    LaunchedEffect(Unit) {
        if (!game.isFinished())
            game.triggerTimer()
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                game.triggerTimer()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    GameScreen(
        boardUi = game,
        onBackClick = onBack,
        onPauseClick = game::triggerTimer,
        onGiveUp = {},
        onKeyClick = game::selectKey,
        onCellClick = game::selectCell,
    )
}

@Suppress("ParamsComparedByRef")
@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun GameScreen(
    boardUi: CBoard,
    onBackClick: () -> Unit,
    onPauseClick: () -> Unit,
    onGiveUp: () -> Unit,
    onKeyClick: (GameKey) -> Unit,
    onCellClick: (Cell) -> Unit,
) {
    val size = boardUi.size
    var cellSize by remember(size) { mutableFloatStateOf(-1f) }
    val uiState = boardUi.model
    val timerState by uiState.timerState

    val boardScale by animateFloatAsState(
        targetValue = if (timerState.status == TimerStatus.Running) 1f else 0.90f,
        label = "Game board scale"
    )

    Scaffold(
        topBar = {
            GameHeader(
                onBackClick = onBackClick,
                timerState = timerState,
                onPause = onPauseClick,
                onRestart = {},
                onGiveUp = onGiveUp,
                onGameMenuDismiss = {},
                onMenuClick = {}
            )
        },
        containerColor = LocalBoardColors.current.backgroundColor,
    ) { scaffoldPaddings ->
        Column(
            modifier = Modifier
                .padding(scaffoldPaddings)
                .padding(horizontal = 12.dp)
        ) {
            Box(modifier = Modifier.weight(0.7f)) {
                BoxWithConstraints(
                    modifier = Modifier
                        .scale(boardScale, boardScale)
                        .fillMaxWidth()
                        .aspectRatio(1f)
                ) {
                    val maxWidth = constraints.maxWidth.toFloat()
                    // single cell size - 99 / 9 = 11 - 11 * 11 sq^2
                    cellSize = maxWidth / size.toFloat()

                    DrawGameBoard(
                        cells = uiState.cells,
                        onCellClick = onCellClick,
                        maxWidth = maxWidth,
                    )
                }
                Column(Modifier.align(Alignment.Center)) {
                    AnimatedVisibility(
                        visible = timerState.status == TimerStatus.Paused,
                        enter = expandVertically(clip = false) + fadeIn(),
                        exit = shrinkVertically(clip = false) + fadeOut()
                    ) {
                        PauseScreen(onPauseClick)
                    }
                }
            }
            Box(modifier = Modifier.weight(0.3f)) {
                GameKeyboard(
                    keys = uiState.keys,
                    onClick = onKeyClick,
                    keySize = cellSize * 0.5f,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameHeader(
    onBackClick: () -> Unit,
    onPause: () -> Unit,
    onRestart: () -> Unit,
    onMenuClick: () -> Unit,
    onGameMenuDismiss: () -> Unit,
    onGiveUp: () -> Unit,
    timerState: TimerState,
) {
    val localColors = LocalBoardColors.current
    Log.d("GameScreen", "${timerState.gameTimer}")
    TopAppBar(
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                TopBarTimer(timerState.gameTimer.toFormattedString())
            }
        },
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(
                    painter = painterResource(R.drawable.ic_round_arrow_back_24),
                    contentDescription = null,
                    tint = localColors.nonSelectedNumberColor
                )
            }
        },
        actions = {
            val gameIsRunning = timerState.status == TimerStatus.Running
            AnimatedVisibility(visible = gameIsRunning) {
                val rotationAngle by animateFloatAsState(
                    targetValue = if (gameIsRunning) 0f else 360f,
                    label = "Play/Pause game icon rotation"
                )
                IconButton(onClick = onPause) {
                    Icon(
                        modifier = Modifier.rotate(rotationAngle),
                        painter = painterResource(
                            if (gameIsRunning) {
                                R.drawable.ic_round_pause_24
                            } else {
                                R.drawable.ic_round_play_24
                            }
                        ),
                        contentDescription = null,
                        tint = localColors.nonSelectedNumberColor
                    )
                }
            }
            AnimatedVisibility(visible = gameIsRunning) {
                IconButton(onClick = onRestart) {
                    Icon(
                        modifier = Modifier.rotate(180f),
                        painter = painterResource(R.drawable.ic_round_replay_24),
                        contentDescription = null,
                        tint = localColors.nonSelectedNumberColor

                    )
                }
            }
            AnimatedVisibility(visible = timerState.status != TimerStatus.Finished) {
                Box {
                    IconButton(onClick = onMenuClick) {
                        Icon(
                            Icons.Default.MoreVert,
                            contentDescription = null,
                            tint = localColors.nonSelectedNumberColor

                        )
                    }
                }
                GameMenu(
                    expanded = false,
                    onDismiss = onGameMenuDismiss,
                    onGiveUpClick = onGiveUp,
                    onSettingsClick = {},
                    onExportClicked = {}
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = localColors.backgroundColor
        )
    )
}

@Composable
fun PauseScreen(onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(
            imageVector = Icons.Rounded.PlayArrow,
            contentDescription = null,
            modifier = Modifier
                .size(48.dp)
                .shadow(12.dp)
        )
    }
}

@Composable
fun TopBarTimer(
    text: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 4.dp),
            color = LocalBoardColors.current.nonSelectedNumberColor
        )
    }
}

fun Duration.toFormattedString(): String {
    return this.toComponents { hours, minutes, seconds, _ ->
        if (hours > 0) String.format("%02d:%02d:%02d", hours, minutes, seconds)
        else String.format("%02d:%02d", minutes, seconds)
    }
}

@Preview
@Composable
fun GameScreenPreview() {
//    val fakeGameString =
//        "530070000600195000098000060800060003400803001700020006060000280000419005000080079"
//    val fakeGameBoard = parseToGameBoard(fakeGameString)
//    val fakeBoardState = SudokuGame()
//    SudokuTheme {
//        GameScreenContent(
//            boardUi = fakeBoardState,
//            isGameRunning = true,
//            hasGameEnded = true,
//            boardSize = 9,
//            onBackClick = {},
//            onPauseButtonClick = {},
//            onGiveUp = {},
//            onKeyboardClick = {},
//            onBoardCellClick = {},
//        )
//    }
}
