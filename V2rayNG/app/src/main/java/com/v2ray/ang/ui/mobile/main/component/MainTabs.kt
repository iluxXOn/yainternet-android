package com.v2ray.ang.ui.mobile.main.component

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.v2ray.ang.R
import com.v2ray.ang.ui.mobile.compose.BrandCard
import com.v2ray.ang.ui.mobile.compose.BrandCardBorder
import com.v2ray.ang.ui.mobile.compose.BrandLime
import com.v2ray.ang.ui.mobile.compose.BrandText
import com.v2ray.ang.ui.mobile.compose.BrandTextMuted

/** Bottom navigation tabs of the «Я Интернет» main screen. */
enum class MainTab(@DrawableRes val iconRes: Int, @StringRes val labelRes: Int) {
    Home(R.drawable.ic_ya_power, R.string.ya_tab_home),
    Servers(R.drawable.ic_ya_nav_servers, R.string.ya_tab_servers),
    Routes(R.drawable.ic_ya_nav_routes, R.string.ya_tab_routes),
    Settings(R.drawable.ic_ya_nav_settings, R.string.ya_tab_settings)
}

/** Screens listed on the «Маршруты» tab. */
internal val routeTabItems = listOf(
    MainDestination.PerAppProxy,
    MainDestination.Routing,
    MainDestination.UserAssets
)

/** Screens listed on the «Настройки» tab. */
internal val settingsTabItems = listOf(
    MainDestination.Subscriptions,
    MainDestination.Settings,
    MainDestination.CheckUpdate,
    MainDestination.Logcat,
    MainDestination.BackupRestore,
    MainDestination.About
)

@Composable
fun MainNavigationBar(selected: MainTab, onSelect: (MainTab) -> Unit) {
    Column {
        HorizontalDivider(color = BrandLime.copy(alpha = 0.12f))
        NavigationBar(containerColor = Color(0xF0070C08), tonalElevation = 0.dp) {
            MainTab.entries.forEach { tab ->
                NavigationBarItem(
                    selected = tab == selected,
                    onClick = { onSelect(tab) },
                    icon = {
                        Icon(
                            painter = painterResource(tab.iconRes),
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    label = {
                        Text(
                            text = stringResource(tab.labelRes),
                            fontSize = 11.sp,
                            fontWeight = if (tab == selected) FontWeight.Bold else FontWeight.SemiBold
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BrandLime,
                        selectedTextColor = BrandLime,
                        indicatorColor = BrandLime.copy(alpha = 0.14f),
                        unselectedIconColor = BrandTextMuted,
                        unselectedTextColor = BrandTextMuted
                    )
                )
            }
        }
    }
}

/** A tab made of a title and one card listing screens to open, used by «Маршруты» and «Настройки». */
@Composable
fun MainMenuTab(
    @StringRes titleRes: Int,
    items: List<MainDestination>,
    onNavigate: (MainDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 12.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(Modifier.heightIn(min = 48.dp), contentAlignment = Alignment.CenterStart) {
            Text(
                text = stringResource(titleRes),
                color = BrandText,
                fontSize = 28.sp,
                fontWeight = FontWeight.Black
            )
        }
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = BrandCard,
            border = BorderStroke(1.dp, BrandCardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                items.forEachIndexed { index, item ->
                    if (index > 0) HorizontalDivider(color = Color.White.copy(alpha = 0.06f))
                    MenuRow(item = item, onClick = { onNavigate(item) })
                }
            }
        }
    }
}

@Composable
private fun MenuRow(item: MainDestination, onClick: () -> Unit) {
    Surface(onClick = onClick, color = Color.Transparent) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(BrandLime.copy(alpha = 0.12f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(item.iconRes),
                    contentDescription = null,
                    tint = BrandLime,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = stringResource(item.labelRes),
                color = BrandText,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            Icon(
                painter = painterResource(R.drawable.ic_ya_chevron_right),
                contentDescription = null,
                tint = BrandTextMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
