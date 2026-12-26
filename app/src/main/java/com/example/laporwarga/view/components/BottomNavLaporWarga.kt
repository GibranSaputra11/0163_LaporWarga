package com.example.laporwarga.view.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.outlined.AddCircleOutline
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.laporwarga.R
import com.example.laporwarga.ui.theme.BorderLight
import com.example.laporwarga.ui.theme.NavyPrimary
import com.example.laporwarga.ui.theme.SurfaceWhite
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
    val unselectedIcon: ImageVector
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
        unselectedIcon = Icons.Outlined.AddCircleOutline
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
        shadowElevation = 10.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(thickness = 1.dp, color = BorderLight)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    val isSelected = currentRoute == item.route
                    val label = stringResource(item.labelRes)

                    val pillColor by animateColorAsState(
                        targetValue = if (isSelected) NavyPrimary else Color.Transparent,
                        animationSpec = tween(durationMillis = 260),
                        label = "bottomNavPillColor"
                    )
                    val contentColor by animateColorAsState(
                        targetValue = if (isSelected) Color.White else TextMuted,
                        animationSpec = tween(durationMillis = 220),
                        label = "bottomNavContentColor"
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.06f else 1.0f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        label = "bottomNavIconScale"
                    )

                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(pillColor)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                if (!isSelected) onSelectRoute(item.route)
                            }
                            .animateContentSize(
                                animationSpec = spring(
                                    dampingRatio = 0.72f,
                                    stiffness = Spring.StiffnessMediumLow
                                )
                            )
                            .padding(
                                horizontal = if (isSelected) 16.dp else 14.dp,
                                vertical = 10.dp
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                            contentDescription = label,
                            tint = contentColor,
                            modifier = Modifier
                                .size(22.dp)
                                .scale(iconScale)
                        )

                        AnimatedVisibility(
                            visible = isSelected,
                            enter = fadeIn(tween(durationMillis = 180, delayMillis = 50)) +
                                expandHorizontally(
                                    animationSpec = spring(
                                        dampingRatio = 0.75f,
                                        stiffness = Spring.StiffnessMediumLow
                                    ),
                                    expandFrom = Alignment.Start
                                ),
                            exit = fadeOut(tween(durationMillis = 110)) +
                                shrinkHorizontally(
                                    animationSpec = tween(durationMillis = 180),
                                    shrinkTowards = Alignment.Start
                                )
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Spacer(modifier = Modifier.width(7.dp))
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
