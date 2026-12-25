
package com.bfp.quizarena.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FrontHand
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val PrimaryPurple = Color(0xFF541AC7)
private val AccentBlue = Color(0xFF4D5C92)
private val BackgroundLight = Color(0xFFF4F3FA)

enum class MainTab {
    DISCOVER,
    JOIN,
    LIBRARY
}

@Composable
fun AppBottomNavigation(
    selectedTab: MainTab,
    onDiscoverClick: () -> Unit,
    onJoinClick: () -> Unit,
    onLibraryClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = BackgroundLight,
        shape = RoundedCornerShape(
            topStart = 26.dp,
            topEnd = 26.dp
        ),
        shadowElevation = 12.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(88.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            AppBottomNavigationItem(
                modifier = Modifier.weight(1f),
                label = "Discover",
                icon = Icons.Outlined.Explore,
                selected = selectedTab == MainTab.DISCOVER,
                onClick = onDiscoverClick
            )

            AppBottomNavigationItem(
                modifier = Modifier.weight(1f),
                label = "Join",
                icon = Icons.Filled.FrontHand,
                selected = selectedTab == MainTab.JOIN,
                onClick = onJoinClick
            )

            AppBottomNavigationItem(
                modifier = Modifier.weight(1f),
                label = "Library",
                icon = Icons.Outlined.FolderOpen,
                selected = selectedTab == MainTab.LIBRARY,
                onClick = onLibraryClick
            )
        }
    }
}

@Composable
private fun AppBottomNavigationItem(
    modifier: Modifier = Modifier,
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (selected) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        color = AccentBlue,
                        shape = RoundedCornerShape(16.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = Color.White,
                    modifier = Modifier.size(27.dp)
                )
            }
        } else {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = AccentBlue,
                modifier = Modifier.size(23.dp)
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = label,
            color = if (selected) PrimaryPurple else AccentBlue,
            fontSize = 11.sp,
            fontWeight = if (selected) {
                FontWeight.Bold
            } else {
                FontWeight.Normal
            }
        )
    }
}
