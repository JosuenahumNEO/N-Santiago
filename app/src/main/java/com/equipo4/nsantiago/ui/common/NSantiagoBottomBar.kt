package com.equipo4.nsantiago.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite as FavoriteFilledIcon
import androidx.compose.material.icons.filled.Home as HomeFilledIcon
import androidx.compose.material.icons.filled.Notifications as NotificationsFilledIcon
import androidx.compose.material.icons.filled.Person as PersonFilledIcon
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home as HomeOutlinedIcon
import androidx.compose.material.icons.outlined.Notifications as NotificationsOutlinedIcon
import androidx.compose.material.icons.outlined.Person as PersonOutlinedIcon
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class NavItem(
    val index: Int,
    val label: String,
    val icon: ImageVector,
    val iconSelected: ImageVector
)

/** Índice del botón central "Publicar". */
const val TAB_PUBLISH = 4

/**
 * Navegación global.
 * Índices: 0 Inicio, 1 Favoritos, 2 Notificaciones, 3 Perfil, 4 (TAB_PUBLISH) Publicar.
 * Visualmente "Publicar" va al centro, en un botón naranja que sobresale de la barra.
 */
@Composable
fun NSantiagoBottomBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    var lastClickTime by remember { mutableStateOf(0L) }
    val cs = MaterialTheme.colorScheme

    val click: (Int) -> Unit = { index ->
        val now = System.currentTimeMillis()
        if (now - lastClickTime > 400) {
            lastClickTime = now
            onTabSelected(index)
        }
    }

    val left = listOf(
        NavItem(0, "Inicio", Icons.Outlined.HomeOutlinedIcon, Icons.Filled.HomeFilledIcon),
        NavItem(1, "Favoritos", Icons.Outlined.FavoriteBorder, Icons.Filled.FavoriteFilledIcon)
    )
    val right = listOf(
        NavItem(2, "Notificaciones", Icons.Outlined.NotificationsOutlinedIcon, Icons.Filled.NotificationsFilledIcon),
        NavItem(3, "Perfil", Icons.Outlined.PersonOutlinedIcon, Icons.Filled.PersonFilledIcon)
    )

    val barShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(12.dp, barShape, clip = false)
            .background(cs.surface, barShape)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            left.forEach { NavBarItem(it, selectedTab == it.index, click) }
            PublishItem(onClick = { click(TAB_PUBLISH) })
            right.forEach { NavBarItem(it, selectedTab == it.index, click) }
        }
        Spacer(modifier = Modifier.navigationBarsPadding())
    }
}

@Composable
private fun RowScope.NavBarItem(
    item: NavItem,
    selected: Boolean,
    onClick: (Int) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val tint = if (selected) cs.primary else cs.onSurfaceVariant

    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onClick(item.index) },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = if (selected) item.iconSelected else item.icon,
            contentDescription = item.label,
            tint = tint,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = item.label,
            fontSize = 10.sp,
            color = tint,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Clip
        )
    }
}

@Composable
private fun RowScope.PublishItem(onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .offset(y = (-12).dp)
                .shadow(6.dp, CircleShape)
                .size(52.dp)
                .background(cs.primary, CircleShape)
                .border(4.dp, cs.surface, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Publicar",
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
        }
        Text(
            text = "Publicar",
            fontSize = 10.sp,
            color = cs.primary,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.offset(y = (-10).dp)
        )
    }
}
