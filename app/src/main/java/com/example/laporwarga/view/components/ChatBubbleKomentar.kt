package com.example.laporwarga.view.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.unit.sp
import com.example.laporwarga.modeldata.KomentarDto
import com.example.laporwarga.ui.theme.AvatarGrayBg
import com.example.laporwarga.ui.theme.BorderLight
import com.example.laporwarga.ui.theme.NavyBorder
import com.example.laporwarga.ui.theme.NavyPrimary
import com.example.laporwarga.ui.theme.SurfaceWhite
import com.example.laporwarga.ui.theme.TealBorder
import com.example.laporwarga.ui.theme.TealContainer
import com.example.laporwarga.ui.theme.TealText
import com.example.laporwarga.ui.theme.TextEditorial
import com.example.laporwarga.ui.theme.TextMuted
import com.example.laporwarga.ui.theme.TextPrimary
import com.example.laporwarga.ui.theme.TextSecondary
import com.example.laporwarga.util.DateFormatter
import com.example.laporwarga.view.getInisialNama

@Composable
fun ChatBubbleKomentar(
    komentar: KomentarDto,
    currentUserId: Int,
    modifier: Modifier = Modifier
) {
    val isOwn = currentUserId > 0 && komentar.userId == currentUserId
    val isPakDukuh = komentar.peran.equals("PAK_DUKUH", ignoreCase = true)
    val jam = DateFormatter.formatJamChat(komentar.dibuatPada)

    if (isOwn) {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Card(
                modifier = Modifier.widthIn(max = 290.dp),
                shape = RoundedCornerShape(
                    topStart = 16.dp,
                    topEnd = 4.dp,
                    bottomEnd = 16.dp,
                    bottomStart = 16.dp
                ),
                colors = CardDefaults.cardColors(containerColor = TealContainer),
                border = BorderStroke(1.dp, TealBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Anda (${komentar.username})",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = TealText
                        )
                        if (isPakDukuh) {
                            BadgePakDukuhMini()
                        }
                        if (jam.isNotBlank()) {
                            Text(
                                text = jam,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                fontWeight = FontWeight.Normal,
                                color = TealText.copy(alpha = 0.8f)
                            )
                        }
                    }
                    Text(
                        text = komentar.isiKomentar,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                }
            }
        }
    } else {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(if (isPakDukuh) NavyPrimary else AvatarGrayBg),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = getInisialNama(komentar.username),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    fontWeight = FontWeight.Bold,
                    color = if (isPakDukuh) Color.White else TextSecondary
                )
            }

            Spacer(modifier = Modifier.size(8.dp))

            Card(
                modifier = Modifier.widthIn(max = 276.dp),
                shape = RoundedCornerShape(
                    topStart = 4.dp,
                    topEnd = 16.dp,
                    bottomEnd = 16.dp,
                    bottomStart = 16.dp
                ),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                border = BorderStroke(1.dp, if (isPakDukuh) NavyBorder else BorderLight),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = komentar.username.ifBlank { "Warga" },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isPakDukuh) NavyPrimary else TextPrimary
                        )
                        if (isPakDukuh) {
                            BadgePakDukuhMini()
                        }
                        if (jam.isNotBlank()) {
                            Text(
                                text = jam,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                fontWeight = FontWeight.Normal,
                                color = TextMuted
                            )
                        }
                    }
                    Text(
                        text = komentar.isiKomentar,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextEditorial
                    )
                }
            }
        }
    }
}

@Composable
private fun BadgePakDukuhMini() {
    Surface(
        color = NavyPrimary,
        shape = CircleShape
    ) {
        Text(
            text = "PAK DUKUH",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}
