package com.alanturing.dgwalker.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.alanturing.dgwalker.core.audio.SoundManager
import com.alanturing.dgwalker.core.audio.SoundManagerEntryPoint
import com.alanturing.dgwalker.core.navigation.Routes
import com.alanturing.dgwalker.core.ui.icons.backpack
import com.alanturing.dgwalker.core.ui.icons.grid_icon
import com.alanturing.dgwalker.core.ui.icons.home_icon
import com.alanturing.dgwalker.core.ui.icons.trading_icon
import com.alanturing.dgwalker.core.ui.theme.DGWalkerTheme
import dagger.hilt.EntryPoints

enum class BottomNavItem(val route: String, val imageVector: ImageVector, val contentDescription: String) {
    HOME(Routes.Home.route, home_icon, "Home"),
    DIGIMON(Routes.Digimon.createRoute("team"), grid_icon, "Digimon"),
    ITEMS(Routes.Items.route, backpack, "Items"),
    EXCHANGE(Routes.ExchangePrepare.route, trading_icon, "Exchange")
}

@Composable
fun BottomNavBar(
    selectedItem: BottomNavItem,
    onItemSelected: (BottomNavItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val soundManager = remember {
        EntryPoints.get(context.applicationContext, SoundManagerEntryPoint::class.java).soundManager()
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavItem.entries.forEach { item ->
                val isSelected = item == selectedItem

                val itemBg = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                val borderColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                val iconTint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant

                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(itemBg)
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = borderColor,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable {
                            soundManager.playSfx(SoundManager.SfxType.CLICK)
                            onItemSelected(item)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = item.imageVector,
                        contentDescription = item.contentDescription,
                        tint = iconTint,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF030D1A)
@Composable
fun BottomNavBarPreview() {
    DGWalkerTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 40.dp)
        ) {
            BottomNavBar(
                selectedItem = BottomNavItem.HOME,
                onItemSelected = {}
            )
        }
    }
}
