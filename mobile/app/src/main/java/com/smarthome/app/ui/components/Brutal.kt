package com.smarthome.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.smarthome.app.data.dto.DeviceStatus
import com.smarthome.app.theme.Ink
import com.smarthome.app.theme.MonoFont
import com.smarthome.app.theme.PanelWhite
import com.smarthome.app.theme.StatusDisconnected
import com.smarthome.app.theme.StatusError
import com.smarthome.app.theme.StatusOff
import com.smarthome.app.theme.StatusOn

fun statusColor(status: DeviceStatus): Color = when (status) {
    DeviceStatus.ON -> StatusOn
    DeviceStatus.OFF -> StatusOff
    DeviceStatus.ERROR -> StatusError
    DeviceStatus.DISCONNECTED -> StatusDisconnected
}

val BrutalBorderWidth = 3.dp
val BrutalShadowOffset = 5.dp

/**
 * Hard-edged card with a solid offset shadow (no blur) — the signature
 * "sticker" look every panel/tile in the app shares.
 */
@Composable
fun BrutalCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = PanelWhite,
    borderColor: Color = Ink,
    shadowColor: Color = Ink,
    contentPadding: Dp = 16.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = BrutalShadowOffset, y = BrutalShadowOffset)
                .background(shadowColor)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(backgroundColor)
                .border(BrutalBorderWidth, borderColor)
                .padding(contentPadding),
            content = content
        )
    }
}

/** Two-state rocker switch: tap either half, filled half shows current state. */
@Composable
fun BrutalToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onColor: Color,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Row(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.6f)
            .height(IntrinsicSize.Min)
            .border(BrutalBorderWidth, Ink)
            .background(PanelWhite)
    ) {
        ToggleHalf("ON", selected = checked, selectedColor = onColor, enabled = enabled, onClick = { onCheckedChange(true) })
        Box(Modifier.width(BrutalBorderWidth).fillMaxHeight().background(Ink))
        ToggleHalf("OFF", selected = !checked, selectedColor = com.smarthome.app.theme.StatusOff, enabled = enabled, onClick = { onCheckedChange(false) })
    }
}

@Composable
private fun ToggleHalf(label: String, selected: Boolean, selectedColor: Color, enabled: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clickable(enabled = enabled, onClick = onClick)
            .background(if (selected) selectedColor else PanelWhite)
            .padding(horizontal = 18.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            fontFamily = MonoFont,
            fontWeight = FontWeight.Black,
            color = if (!selected) Ink else contrastingTextColor(selectedColor)
        )
    }
}

private fun contrastingTextColor(background: Color): Color =
    if (background.luminance() > 0.45f) Ink else PanelWhite

@Composable
fun BrutalTab(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clickable(onClick = onClick)
            .background(if (selected) Ink else PanelWhite)
            .border(BrutalBorderWidth, Ink)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label.uppercase(),
            fontWeight = FontWeight.Black,
            color = if (selected) PanelWhite else Ink,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun StatusChip(label: String, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(color)
            .border(BrutalBorderWidth, Ink)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(label.uppercase(), fontFamily = MonoFont, fontWeight = FontWeight.Black, color = contrastingTextColor(color))
    }
}
