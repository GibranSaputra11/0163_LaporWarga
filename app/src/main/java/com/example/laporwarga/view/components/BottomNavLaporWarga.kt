package com.example.laporwarga.view.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.laporwarga.R
import com.example.laporwarga.ui.theme.BorderLight
import com.example.laporwarga.ui.theme.NavyPrimary
import com.example.laporwarga.ui.theme.SurfaceWhite
import com.example.laporwarga.ui.theme.TealAccent
import com.example.laporwarga.ui.theme.TealText
import com.example.laporwarga.ui.theme.TextMuted
import com.example.laporwarga.uicontroller.route.DestinasiAkun
import com.example.laporwarga.uicontroller.route.DestinasiBeranda
import com.example.laporwarga.uicontroller.route.DestinasiKelola
import com.example.laporwarga.uicontroller.route.DestinasiLaporanSaya
import com.example.laporwarga.uicontroller.route.DestinasiTambah

data class BottomNavItem(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val isAccentTeal: Boolean = false
)

val bottomNavItemsWarga = listOf(
    BottomNavItem(
        route = DestinasiBeranda.route,
        labelRes = R.string.nav_beranda,
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home
    ),
    BottomNavItem(
        route = DestinasiTambah.route,
        labelRes = R.string.nav_tambah,
        selectedIcon = Icons.Rounded.AddCircle,
        unselectedIcon = Icons.Rounded.AddCircle,
        isAccentTeal = true
    ),
    BottomNavItem(
        route = DestinasiLaporanSaya.route,
        labelRes = R.string.nav_laporan_saya,
        selectedIcon = Icons.AutoMirrored.Rounded.Assignment,
        unselectedIcon = Icons.Outlined.Description
    ),
    BottomNavItem(
        route = DestinasiAkun.route,
        labelRes = R.string.nav_akun,
        selectedIcon = Icons.Rounded.Person,
        unselectedIcon = Icons.Outlined.Person
    )
)

val bottomNavItemsPakDukuh = listOf(
    BottomNavItem(
        route = DestinasiBeranda.route,
        labelRes = R.string.nav_beranda,
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home
    ),
    BottomNavItem(
        route = DestinasiKelola.route,
        labelRes = R.string.nav_kelola,
        selectedIcon = Icons.Rounded.AdminPanelSettings,
        unselectedIcon = Icons.AutoMirrored.Rounded.FactCheck
    ),
    BottomNavItem(
        route = DestinasiAkun.route,
        labelRes = R.string.nav_akun,
        selectedIcon = Icons.Rounded.Person,
        unselectedIcon = Icons.Outlined.Person
    )
)

@Composable
fun BottomNavLaporWarga(
    isPakDukuh: Boolean,
    currentRoute: String?,
    onSelectRoute: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val items = if (isPakDukuh) bottomNavItemsPakDukuh else bottomNavItemsWarga

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = SurfaceWhite,
        shadowElevation = 8.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(thickness = 1.dp, color = BorderLight)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    val isSelected = currentRoute == item.route
                    val activePillColor = if (item.isAccentTeal) TealAccent else NavyPrimary
                    val iconTint = when {
                        isSelected -> Color.White
                        item.isAccentTeal -> TealAccent
                        else -> TextMuted
                    }
                    val labelColor = when {
                        isSelected && item.isAccentTeal -> TealText
                        isSelected -> NavyPrimary
                        item.isAccentTeal -> TealText
                        else -> TextMuted
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                if (!isSelected) onSelectRoute(item.route)
                            }
                            .padding(vertical = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (isSelected) activePillColor else Color.Transparent)
                                .padding(horizontal = 16.dp, vertical = 5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = stringResource(item.labelRes),
                                tint = iconTint,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = stringResource(item.labelRes),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = labelColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
