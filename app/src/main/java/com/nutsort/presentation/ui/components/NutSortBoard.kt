package com.nutsort.presentation.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.nutsort.R
import com.nutsort.domain.model.NutSortGame
import com.nutsort.engine.NutSortPalette

@Composable
fun NutSortBoard(
    game: NutSortGame,
    reducedMotion: Boolean,
    onBoltClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val boardDescription = stringResource(R.string.nut_sort)
    val capacity = game.level.tubeCapacity
    val boltWidth = 64.dp
    val nutHeight = 22.dp
    val boltHeight = nutHeight * capacity + 36.dp

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(12.dp)
            .semantics { contentDescription = boardDescription },
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.Bottom
        ) {
            game.tubes.forEachIndexed { boltIndex, nuts ->
                val selected = game.selectedTubeId == boltIndex
                val contentDesc = if (selected) {
                    stringResource(R.string.cd_bolt_selected, boltIndex + 1)
                } else {
                    stringResource(R.string.cd_bolt, boltIndex + 1)
                }
                Box(
                    modifier = Modifier
                        .width(boltWidth)
                        .height(boltHeight)
                        .pointerInput(boltIndex, game.selectedTubeId, game.tubes) {
                            detectTapGestures { onBoltClick(boltIndex) }
                        }
                        .semantics { contentDescription = contentDesc },
                    contentAlignment = Alignment.BottomCenter
                ) {
                    BoltWithNuts(
                        nuts = nuts,
                        capacity = capacity,
                        selected = selected,
                        nutHeight = nutHeight
                    )
                }
            }
        }
    }
}

@Composable
private fun BoltWithNuts(
    nuts: List<Int>,
    capacity: Int,
    selected: Boolean,
    nutHeight: androidx.compose.ui.unit.Dp
) {
    val boltMetal = Color(0xFF9E9E9E)
    val boltDark = Color(0xFF616161)
    val headColor = Color(0xFFBDBDBD)
    val selectionColor = MaterialTheme.colorScheme.primary
    val nutHeightPx = with(LocalDensity.current) { nutHeight.toPx() }

    Canvas(modifier = Modifier.fillMaxSize()) {
        val centerX = size.width / 2f
        val shaftWidth = size.width * 0.14f
        val nutWidth = size.width * 0.82f
        val baseHeight = size.height * 0.08f
        val headHeight = size.height * 0.06f
        val shaftTop = headHeight + 4f
        val shaftBottom = size.height - baseHeight

        drawRoundRect(
            color = boltDark,
            topLeft = Offset(centerX - size.width * 0.28f, size.height - baseHeight),
            size = Size(size.width * 0.56f, baseHeight),
            cornerRadius = CornerRadius(6f, 6f)
        )

        drawRoundRect(
            color = headColor,
            topLeft = Offset(centerX - size.width * 0.22f, 0f),
            size = Size(size.width * 0.44f, headHeight),
            cornerRadius = CornerRadius(4f, 4f)
        )
        drawRoundRect(
            color = boltMetal,
            topLeft = Offset(centerX - shaftWidth / 2f, shaftTop),
            size = Size(shaftWidth, shaftBottom - shaftTop),
            cornerRadius = CornerRadius(2f, 2f)
        )

        if (selected) {
            drawRoundRect(
                color = selectionColor,
                topLeft = Offset(2f, 2f),
                size = Size(size.width - 4f, size.height - 4f),
                cornerRadius = CornerRadius(12f, 12f),
                style = Stroke(width = 3f)
            )
        }

        repeat(capacity) { slot ->
            val slotIndex = capacity - 1 - slot
            val colorIndex = nuts.getOrNull(slotIndex)
            val nutTop = shaftTop + slot * nutHeightPx + nutHeightPx * 0.15f
            if (colorIndex != null) {
                val nutColor = NutSortPalette.colorForIndex(colorIndex)
                drawHexNut(
                    centerX = centerX,
                    top = nutTop,
                    width = nutWidth,
                    height = nutHeightPx * 0.85f,
                    color = nutColor,
                    holeRadius = shaftWidth * 0.55f
                )
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawHexNut(
    centerX: Float,
    top: Float,
    width: Float,
    height: Float,
    color: Color,
    holeRadius: Float
) {
    val left = centerX - width / 2f
    val path = Path().apply {
        val w = width
        val h = height
        moveTo(left + w * 0.25f, top)
        lineTo(left + w * 0.75f, top)
        lineTo(left + w, top + h * 0.5f)
        lineTo(left + w * 0.75f, top + h)
        lineTo(left + w * 0.25f, top + h)
        lineTo(left, top + h * 0.5f)
        close()
    }
    drawPath(path, color)
    drawPath(path, Color.Black.copy(alpha = 0.25f), style = Stroke(width = 2f))
    drawCircle(
        color = Color(0xFF424242),
        radius = holeRadius,
        center = Offset(centerX, top + height / 2f)
    )
}

@Composable
fun GameStatChip(label: String, value: String, modifier: Modifier = Modifier) {
    Text(
        text = "$label: $value",
        style = MaterialTheme.typography.labelLarge,
        modifier = modifier
    )
}
