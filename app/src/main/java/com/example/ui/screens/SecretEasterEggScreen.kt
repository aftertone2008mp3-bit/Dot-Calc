package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DotMatrixFontFamily
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.NothingBlack
import com.example.ui.theme.NothingBorderDark
import com.example.ui.theme.NothingRed
import com.example.ui.theme.NothingRedBright
import com.example.ui.theme.NothingSurface
import com.example.ui.theme.NothingTextPrimaryDark
import com.example.ui.theme.NothingTextSecondaryDark
import com.example.ui.theme.SpaceMonoFontFamily
import kotlinx.coroutines.delay

@Composable
fun SecretEasterEggScreen(
    onBackToCalculator: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler {
        onBackToCalculator()
    }

    val context = LocalContext.current
    // Phase 0 = pixel dissolve, Phase 1 = terminal transition, Phase 2 = secret page
    var phase by remember { mutableIntStateOf(0) }
    val dissolveProgress = remember { Animatable(0f) }
    var terminalLinesShown by remember { mutableIntStateOf(0) }

    val terminalLines = remember {
        listOf(
            "> SEQUENCE 01092009 DETECTED",
            "> BYPASSING ARITHMETIC ENGINE...",
            "> PIXEL MATRIX RECALIBRATED",
            "> ARCHIVE UNLOCKED."
        )
    }

    LaunchedEffect(Unit) {
        dissolveProgress.animateTo(1f, animationSpec = tween(durationMillis = 650))
        phase = 1
        for (i in 1..terminalLines.size) {
            terminalLinesShown = i
            delay(260)
        }
        delay(320)
        phase = 2
    }

    fun openExternalUrl(url: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "No browser available to open link", Toast.LENGTH_SHORT).show()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(NothingBlack)
            .safeDrawingPadding()
            .testTag("secret_easter_egg_screen")
    ) {
        when (phase) {
            0 -> {
                // Pixel-dissolve matrix animation
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cols = 18
                    val rows = 32
                    val cellW = size.width / cols
                    val cellH = size.height / rows
                    val p = dissolveProgress.value
                    for (r in 0 until rows) {
                        for (c in 0 until cols) {
                            val threshold = ((r * 7 + c * 13) % 23) / 23f
                            if (p >= threshold * 0.7f && p <= threshold + 0.35f) {
                                val isRed = (r + c) % 9 == 0
                                drawRect(
                                    color = if (isRed) NothingRed else NothingTextPrimaryDark.copy(alpha = 0.8f),
                                    topLeft = Offset(c * cellW + 2f, r * cellH + 2f),
                                    size = Size(cellW - 4f, cellH - 4f)
                                )
                            }
                        }
                    }
                }
            }
            1 -> {
                // Terminal-style transition
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(28.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    terminalLines.take(terminalLinesShown).forEachIndexed { idx, line ->
                        Text(
                            text = line,
                            fontFamily = MonoFontFamily,
                            fontSize = 14.sp,
                            color = if (idx == terminalLines.lastIndex) NothingRedBright else NothingTextPrimaryDark,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                }
            }
            else -> {
                AnimatedVisibility(visible = true, enter = fadeIn(tween(350))) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 22.dp, vertical = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(NothingRed)
                            )
                            Text(
                                text = "ARCHIVE // 01092009",
                                fontFamily = SpaceMonoFontFamily,
                                fontSize = 11.sp,
                                color = NothingTextSecondaryDark
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "YOU FOUND SOMETHING.",
                                fontFamily = DotMatrixFontFamily,
                                fontSize = 24.sp,
                                color = NothingTextPrimaryDark,
                                lineHeight = 30.sp,
                                modifier = Modifier.testTag("secret_title")
                            )
                            Text(
                                text = "A LITTLE MORE ABOUT ME.",
                                fontFamily = DotMatrixFontFamily,
                                fontSize = 15.sp,
                                color = NothingRedBright
                            )
                        }

                        Text(
                            text = "Beyond the numbers, there's a world of cinema, creativity and things worth exploring.",
                            fontFamily = MonoFontFamily,
                            fontSize = 14.sp,
                            color = NothingTextSecondaryDark,
                            lineHeight = 22.sp
                        )

                        // DESTINATION 01
                        DestinationCard(
                            destinationTag = "DESTINATION 01:",
                            title = "INSTAGRAM",
                            description = "A little glimpse into my world.",
                            url = "https://www.instagram.com/cine_kushal369/",
                            buttonLabel = "OPEN INSTAGRAM",
                            buttonTestTag = "secret_btn_instagram",
                            onOpen = { openExternalUrl("https://www.instagram.com/cine_kushal369/") }
                        )

                        // DESTINATION 02
                        DestinationCard(
                            destinationTag = "DESTINATION 02:",
                            title = "AFTER IMAGE",
                            description = "Cinema. Frames. Stories that stay long after the screen goes dark.",
                            url = "https://afterimage01.ai.studio/#villeneuve",
                            buttonLabel = "ENTER AFTER IMAGE",
                            buttonTestTag = "secret_btn_after_image",
                            onOpen = { openExternalUrl("https://afterimage01.ai.studio/#villeneuve") }
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "NOT EVERYTHING IS MEANT TO BE CALCULATED.",
                            fontFamily = DotMatrixFontFamily,
                            fontSize = 13.sp,
                            color = NothingTextPrimaryDark,
                            lineHeight = 20.sp,
                            modifier = Modifier.testTag("secret_closing_line")
                        )

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = NothingSurface,
                            border = BorderStroke(1.dp, NothingBorderDark),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("secret_back_btn")
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onBackToCalculator() }
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 15.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = null,
                                    tint = NothingRedBright,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "  BACK TO CALCULATOR",
                                    fontFamily = DotMatrixFontFamily,
                                    fontSize = 13.sp,
                                    color = NothingTextPrimaryDark
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DestinationCard(
    destinationTag: String,
    title: String,
    description: String,
    url: String,
    buttonLabel: String,
    buttonTestTag: String,
    onOpen: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = NothingSurface,
        border = BorderStroke(1.dp, NothingBorderDark),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = destinationTag,
                fontFamily = SpaceMonoFontFamily,
                fontSize = 11.sp,
                color = NothingRedBright
            )
            Text(
                text = title,
                fontFamily = DotMatrixFontFamily,
                fontSize = 20.sp,
                color = NothingTextPrimaryDark
            )
            Text(
                text = description,
                fontFamily = MonoFontFamily,
                fontSize = 13.sp,
                color = NothingTextSecondaryDark,
                lineHeight = 19.sp
            )
            Text(
                text = url,
                fontFamily = SpaceMonoFontFamily,
                fontSize = 11.sp,
                color = NothingTextSecondaryDark.copy(alpha = 0.75f)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = NothingRed,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(buttonTestTag)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onOpen() }
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 13.dp, horizontal = 14.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = buttonLabel,
                        fontFamily = DotMatrixFontFamily,
                        fontSize = 12.sp,
                        color = Color.White
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.padding(start = 8.dp).size(15.dp)
                    )
                }
            }
        }
    }
}
