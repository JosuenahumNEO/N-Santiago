package com.equipo4.nsantiago.ui.home.list

import android.app.Activity
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Landscape
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.equipo4.nsantiago.R
import com.equipo4.nsantiago.domain.model.PropertyType
import com.equipo4.nsantiago.ui.common.NSantiagoBottomBar
import com.equipo4.nsantiago.ui.common.NSantiagoLogo
import com.equipo4.nsantiago.ui.common.PropertyCard
import com.equipo4.nsantiago.ui.home.filter.PropertyFilterManager
import com.equipo4.nsantiago.ui.theme.NSantiagoNavy
import com.equipo4.nsantiago.ui.theme.nsantiagoColors
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = viewModel(),
    onPropertyClick: (String) -> Unit = {},
    onToggleToMap: () -> Unit = {},
    onFilterClick: () -> Unit = {},
    onBottomTabSelected: (Int) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val filterState by PropertyFilterManager.filterState.collectAsState()
    val hasFilters = filterState.getSelectedCount() > 0

    // El encabezado es azul marino: íconos claros en la barra de estado mientras estamos en el Home
    val view = LocalView.current
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    DisposableEffect(isDark) {
        val window = (view.context as? Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        controller?.isAppearanceLightStatusBars = false
        onDispose { controller?.isAppearanceLightStatusBars = !isDark }
    }

    LaunchedEffect(uiState.sortOption) {
        listState.scrollToItem(0)
    }

    Scaffold(
        bottomBar = {
            NSantiagoBottomBar(
                selectedTab = 0, // Inicio
                onTabSelected = { index ->
                    if (index == 0) {
                        viewModel.onSearchQueryChange("")
                        coroutineScope.launch { listState.animateScrollToItem(0) }
                    } else {
                        onBottomTabSelected(index)
                    }
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            HomeHeader(
                searchQuery = uiState.searchQuery,
                onQueryChange = viewModel::onSearchQueryChange,
                hasFilters = hasFilters,
                onFilterClick = onFilterClick,
                onToggleToMap = onToggleToMap,
                onNotificationsClick = { onBottomTabSelected(2) },
                onHomeClick = {
                    viewModel.onSearchQueryChange("")
                    coroutineScope.launch { listState.animateScrollToItem(0) }
                }
            )

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item(key = "banner") { HomeBanner() }

                item(key = "categories") {
                    CategoriesSection(
                        selected = uiState.filterState.propertyTypes,
                        onToggle = { viewModel.onTypeToggled(it) },
                        onSeeAll = { viewModel.onTypeToggled(null) }
                    )
                }

                item(key = "featured_title") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Propiedades destacadas",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        SortDropdownButton(
                            sortOption = uiState.sortOption,
                            onSortOptionSelected = viewModel::setSortOption
                        )
                    }
                }

                if (uiState.properties.isEmpty()) {
                    item(key = "empty") {
                        EmptyHomeState(onClearFilters = { viewModel.clearFilters() })
                    }
                } else {
                    items(
                        items = uiState.properties,
                        key = { it.id }
                    ) { property ->
                        Box(
                            modifier = Modifier.animateItem(
                                placementSpec = spring(dampingRatio = 1f, stiffness = 400f)
                            )
                        ) {
                            PropertyCard(
                                property = property,
                                onToggleSave = { viewModel.toggleSaveProperty(property.id) },
                                onClick = { onPropertyClick(property.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Encabezado azul marino: logo, nombre, campana y buscador blanco. */
@Composable
private fun HomeHeader(
    searchQuery: String,
    onQueryChange: (String) -> Unit,
    hasFilters: Boolean,
    onFilterClick: () -> Unit,
    onToggleToMap: () -> Unit,
    onNotificationsClick: () -> Unit,
    onHomeClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    var lastToggleTime by remember { mutableStateOf(0L) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(NSantiagoNavy, RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
            .statusBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NSantiagoLogo(
                size = 38.dp,
                modifier = Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { onHomeClick() }
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "N'Santiago",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onNotificationsClick) {
                Icon(
                    imageVector = Icons.Outlined.Notifications,
                    contentDescription = "Notificaciones",
                    tint = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(cs.surface)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = cs.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (searchQuery.isEmpty()) {
                    Text(
                        text = "Buscar propiedades…",
                        fontSize = 14.sp,
                        color = cs.onSurfaceVariant,
                        maxLines = 1
                    )
                }
                BasicTextField(
                    value = searchQuery,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = TextStyle(fontSize = 14.sp, color = cs.onSurface),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Icon(
                imageVector = Icons.Outlined.Tune,
                contentDescription = stringResource(R.string.home_filter_btn),
                tint = if (hasFilters) cs.primary else cs.onSurface,
                modifier = Modifier
                    .size(22.dp)
                    .clickable { onFilterClick() }
            )

            Spacer(modifier = Modifier.width(12.dp))

            Icon(
                imageVector = Icons.Outlined.LocationOn,
                contentDescription = stringResource(R.string.home_view_map),
                tint = cs.onSurface,
                modifier = Modifier
                    .size(22.dp)
                    .clickable {
                        val now = System.currentTimeMillis()
                        if (now - lastToggleTime > 400) {
                            lastToggleTime = now
                            onToggleToMap()
                        }
                    }
            )
        }
    }
}

/** Banner con foto y mensaje de bienvenida. */
@Composable
private fun HomeBanner() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
            .clip(RoundedCornerShape(20.dp))
    ) {
        Image(
            painter = painterResource(id = R.drawable.prop_depto_fachada),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color(0xCC0F2540))
                    )
                )
        )
        Text(
            text = "Encuentra el hogar\nperfecto en Manzanillo ♡",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 24.sp,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, bottom = 22.dp)
        )
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(Modifier.size(7.dp).background(MaterialTheme.colorScheme.primary, CircleShape))
            Box(Modifier.size(5.dp).background(Color.White.copy(alpha = 0.6f), CircleShape))
            Box(Modifier.size(5.dp).background(Color.White.copy(alpha = 0.6f), CircleShape))
        }
    }
}

private data class CategoryUi(
    val label: String,
    val icon: ImageVector,
    val type: PropertyType
)

/** Categorías: Casas, Departamentos, Terrenos. Tocar una la activa como filtro. */
@Composable
private fun CategoriesSection(
    selected: Set<PropertyType>,
    onToggle: (PropertyType) -> Unit,
    onSeeAll: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val categories = listOf(
        CategoryUi("Casas", Icons.Outlined.Home, PropertyType.CASA),
        CategoryUi("Departamentos", Icons.Outlined.Apartment, PropertyType.DEPARTAMENTO),
        CategoryUi("Terrenos", Icons.Outlined.Landscape, PropertyType.TERRENO)
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Categorías",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = cs.onSurface
            )
            Text(
                text = "Ver todas >",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = cs.primary,
                modifier = Modifier.clickable { onSeeAll() }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            categories.forEach { category ->
                val isSelected = category.type in selected
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onToggle(category.type) }
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) cs.primaryContainer else cs.surfaceVariant)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) cs.primary else cs.outlineVariant,
                                shape = RoundedCornerShape(16.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = category.icon,
                            contentDescription = category.label,
                            tint = if (isSelected) cs.primary else cs.onSurface,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = category.label,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (isSelected) cs.primary else cs.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun SortDropdownButton(
    sortOption: SortOption,
    onSortOptionSelected: (SortOption) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var chipHeight by remember { mutableStateOf(0.dp) }
    val density = LocalDensity.current

    val labelText = when (sortOption) {
        SortOption.DEFAULT -> stringResource(R.string.home_sort)
        SortOption.PRICE_LOW_TO_HIGH -> stringResource(R.string.sort_price_low_high)
        SortOption.PRICE_HIGH_TO_LOW -> stringResource(R.string.sort_price_high_low)
    }

    Box(modifier = Modifier.onSizeChanged { chipHeight = with(density) { it.height.toDp() } }) {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.height(36.dp),
            shape = RoundedCornerShape(28.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = MaterialTheme.nsantiagoColors.filterChipBg,
                contentColor = MaterialTheme.colorScheme.onSurface
            ),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_ordenar),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = labelText,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            offset = DpOffset(0.dp, -chipHeight),
            shape = RoundedCornerShape(12.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.width(230.dp)
        ) {
            SortOptionRow(
                label = stringResource(R.string.home_sort),
                checked = sortOption == SortOption.DEFAULT,
                trailing = {
                    Icon(
                        Icons.Default.KeyboardArrowDown,
                        contentDescription = stringResource(R.string.common_close),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp).clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { expanded = false }
                    )
                }
            ) {
                onSortOptionSelected(SortOption.DEFAULT)
                expanded = false
            }

            SortOptionRow(
                label = stringResource(R.string.sort_price_low_high),
                checked = sortOption == SortOption.PRICE_LOW_TO_HIGH
            ) {
                onSortOptionSelected(SortOption.PRICE_LOW_TO_HIGH)
                expanded = false
            }

            SortOptionRow(
                label = stringResource(R.string.sort_price_high_low),
                checked = sortOption == SortOption.PRICE_HIGH_TO_LOW
            ) {
                onSortOptionSelected(SortOption.PRICE_HIGH_TO_LOW)
                expanded = false
            }
        }
    }
}

@Composable
private fun SortOptionRow(
    label: String,
    checked: Boolean,
    trailing: (@Composable () -> Unit)? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(if (checked) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = if (checked) FontWeight.Bold else FontWeight.Normal,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        trailing?.invoke()
    }
}

@Composable
private fun EmptyHomeState(onClearFilters: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        NSantiagoLogo(size = 96.dp)
        Spacer(Modifier.height(20.dp))
        Text(
            text = stringResource(R.string.home_empty_title),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.home_empty_subtitle),
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(20.dp))
        OutlinedButton(
            onClick = onClearFilters,
            shape = RoundedCornerShape(28.dp)
        ) {
            Text(stringResource(R.string.home_empty_clear_filters))
        }
    }
}
