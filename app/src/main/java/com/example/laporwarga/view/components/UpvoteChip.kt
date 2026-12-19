package com.example.laporwarga.view.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.laporwarga.ui.theme.BorderLight
import com.example.laporwarga.ui.theme.SurfaceVariantLight
import com.example.laporwarga.ui.theme.TealAccent
import com.example.laporwarga.ui.theme.TealBorder
import com.example.laporwarga.ui.theme.TealContainer
import com.example.laporwarga.ui.theme.TealText
import com.example.laporwarga.ui.theme.TextSecondary

@Composable
fun UpvoteChip(
    jumlahVoting: Int,
    sudahVoting: Boolean,
    isInteractive: Boolean,
    isLoading: Boolean = false,
    onToggleClick: () -> Unit = {},
    onDarkOverlay: Boolean = false,
    showLabelDukungan: Boolean = false,
    modifier: Modifier = Modifier
) {
    val bgColor = when {
        onDarkOverlay && sudahVoting && isInteractive -> TealAccent
        onDarkOverlay -> Color.Black.copy(alpha = 0.45f)
        sudahVoting && isInteractive -> TealContainer
        else -> SurfaceVariantLight
    }

    val contentColor = when {
        onDarkOverlay -> Color.White
        sudahVoting && isInteractive -> TealText
        else -> TextSecondary
    }

    val borderStroke = when {
        onDarkOverlay && sudahVoting && isInteractive -> BorderStroke(1.dp, TealBorder)
        onDarkOverlay -> BorderStroke(1.dp, Color.White.copy(alpha = 0.3f))
        sudahVoting && isInteractive -> BorderStroke(1.dp, TealBorder)
        else -> BorderStroke(1.dp, BorderLight)
    }

    val chipModifier = if (isInteractive && !isLoading) {
        modifier
            .clip(CircleShape)
            .clickable { onToggleClick() }
    } else {
        modifier
    }

    Surface(
        modifier = chipModifier,
        shape = CircleShape,
        color = bgColor,
        border = borderStroke
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = contentColor,
                    strokeWidth = 1.8.dp,
                    modifier = Modifier.size(14.dp)
                )
            } else {
                Icon(
                    imageVector = if (isInteractive) {
                        Icons.Rounded.ThumbUp
                    } else {
                        Icons.Rounded.KeyboardArrowUp
                    },
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(14.dp)
                )
            }

            Text(
                text = if (showLabelDukungan) "$jumlahVoting dukungan" else jumlahVoting.toString(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = contentColor
            )
        }
    }
}
