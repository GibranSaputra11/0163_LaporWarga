package com.example.laporwarga.view.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.laporwarga.R
import com.example.laporwarga.ui.theme.NavyContainer
import com.example.laporwarga.ui.theme.NavyPrimary
import com.example.laporwarga.ui.theme.StatusDiprosesBg
import com.example.laporwarga.ui.theme.StatusDiprosesDot
import com.example.laporwarga.ui.theme.StatusDiprosesText
import com.example.laporwarga.ui.theme.StatusDitolakBg
import com.example.laporwarga.ui.theme.StatusDitolakDot
import com.example.laporwarga.ui.theme.StatusDitolakText
import com.example.laporwarga.ui.theme.StatusMenungguBg
import com.example.laporwarga.ui.theme.StatusMenungguDot
import com.example.laporwarga.ui.theme.StatusMenungguText
import com.example.laporwarga.ui.theme.StatusSelesaiBg
import com.example.laporwarga.ui.theme.StatusSelesaiDot
import com.example.laporwarga.ui.theme.StatusSelesaiText

@Composable
fun StatusLaporanBadge(
    status: String,
    modifier: Modifier = Modifier
) {
    val (bgColor, textColor, dotColor, label) = when (status.uppercase()) {
        "DIPROSES" -> QuadColorLabel(
            StatusDiprosesBg,
            StatusDiprosesText,
            StatusDiprosesDot,
            stringResource(R.string.status_diproses)
        )
        "SELESAI" -> QuadColorLabel(
            StatusSelesaiBg,
            StatusSelesaiText,
            StatusSelesaiDot,
            stringResource(R.string.status_selesai)
        )
        "DITOLAK" -> QuadColorLabel(
            StatusDitolakBg,
            StatusDitolakText,
            StatusDitolakDot,
            stringResource(R.string.status_ditolak)
        )
        else -> QuadColorLabel(
            StatusMenungguBg,
            StatusMenungguText,
            StatusMenungguDot,
            stringResource(R.string.status_menunggu)
        )
    }

    Surface(
        modifier = modifier,
        color = bgColor,
        shape = CircleShape
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = textColor
            )
        }
    }
}

@Composable
fun PeranPillBadge(
    isPakDukuh: Boolean,
    modifier: Modifier = Modifier
) {
    val bgColor = if (isPakDukuh) NavyPrimary else NavyContainer
    val contentColor = if (isPakDukuh) Color.White else NavyPrimary
    val label = if (isPakDukuh) {
        stringResource(R.string.role_pak_dukuh)
    } else {
        stringResource(R.string.role_warga)
    }

    Surface(
        modifier = modifier,
        color = bgColor,
        shape = CircleShape
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (isPakDukuh) {
                Icon(
                    imageVector = Icons.Rounded.VerifiedUser,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(13.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor
            )
        }
    }
}

private data class QuadColorLabel(
    val bg: Color,
    val text: Color,
    val dot: Color,
    val label: String
)
