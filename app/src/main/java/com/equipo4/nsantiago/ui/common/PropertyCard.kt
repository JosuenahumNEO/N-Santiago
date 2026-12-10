package com.equipo4.nsantiago.ui.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.equipo4.nsantiago.R
import com.equipo4.nsantiago.domain.model.ListingType
import com.equipo4.nsantiago.domain.model.Property
import com.equipo4.nsantiago.domain.model.PropertyType
import com.equipo4.nsantiago.ui.theme.nsantiagoColors
import java.text.NumberFormat
import java.util.Locale
import coil.compose.AsyncImage

private val CardNavy = Color(0xFF0F2540)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PropertyCard(
    property: Property,
    onToggleSave: () -> Unit,
    onClick: () -> Unit
) {
    val totalPages = if (property.imageUrls.isNotEmpty()) property.imageUrls.size
    else property.images.ifEmpty { listOf(1) }.size
    val pagerState = rememberPagerState(pageCount = { totalPages })

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            PropertyImageCarousel(
                property = property,
                pagerState = pagerState,
                totalPages = totalPages,
                onToggleSave = onToggleSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            )

            PropertyInfoContent(property = property)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PropertyImageCarousel(
    property: Property,
    pagerState: PagerState,
    totalPages: Int,
    onToggleSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            val imageUrl = property.imageUrls.getOrNull(page)
            val imageRes = property.images.getOrNull(page)
            if (imageUrl != null) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else if (imageRes != null) {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        if (property.type == PropertyType.TERRENO) Color(0xFF53624E)
                        else Color(0xFF7A7265)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.property_image_format, page + 1),
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 15.sp
                )
            }
        }

        // Corazón de favoritos (círculo blanco)
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp)
                .size(34.dp)
                .clip(CircleShape)
                .background(Color.White)
                .clickable { onToggleSave() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (property.isSaved) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = stringResource(R.string.property_save_cd),
                tint = if (property.isSaved) MaterialTheme.colorScheme.primary else CardNavy,
                modifier = Modifier.size(20.dp)
            )
        }

        // Puntos de la galería
        if (totalPages > 1) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val dots = minOf(totalPages, 5)
                repeat(dots) { i ->
                    val active = pagerState.currentPage % dots == i
                    Box(
                        modifier = Modifier
                            .size(if (active) 7.dp else 5.dp)
                            .background(
                                if (active) Color.White else Color.White.copy(alpha = 0.55f),
                                CircleShape
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun PropertyInfoContent(
    property: Property
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(14.dp)
    ) {
        // Precio + etiqueta RENTA / VENTA
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val formattedPrice = formatCurrency(property.price)

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = stringResource(R.string.property_price_format, formattedPrice),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (property.listingType == ListingType.RENTA) {
                    Text(
                        text = stringResource(R.string.property_per_month),
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }
            }

            Surface(
                color = MaterialTheme.nsantiagoColors.tagRentaBg,
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = property.listingType.name,
                    color = MaterialTheme.nsantiagoColors.tagRentaText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Título
        Text(
            text = property.title,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Ubicación
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Outlined.LocationOn,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = property.location,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Características
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val (typeText, typeIcon) = when (property.type) {
                PropertyType.DEPARTAMENTO -> stringResource(R.string.property_short_apartment) to R.drawable.ic_departamento
                PropertyType.CASA -> stringResource(R.string.property_short_house) to R.drawable.ic_casa_relleno_abajo
                PropertyType.TERRENO -> stringResource(R.string.property_short_land) to R.drawable.ic_terreno
            }

            FeatureItem(iconRes = typeIcon, text = typeText)

            if (property.type == PropertyType.TERRENO) {
                if (property.frontMeters != null && property.depthMeters != null) {
                    FeatureItem(
                        iconRes = R.drawable.ic_regla_medicion,
                        text = "${property.frontMeters.toInt()}x${property.depthMeters.toInt()} m"
                    )
                }
            } else {
                property.bedrooms?.let {
                    FeatureItem(
                        iconRes = R.drawable.ic_habitaciones,
                        text = stringResource(R.string.property_bedrooms_format, it)
                    )
                }
                property.bathrooms?.let {
                    FeatureItem(
                        iconRes = R.drawable.ic_bathrooms,
                        text = stringResource(R.string.property_bathrooms_format, it)
                    )
                }
                property.garages?.let {
                    FeatureItem(
                        iconRes = R.drawable.ic_cocheras,
                        text = stringResource(R.string.property_garages_format, it)
                    )
                }
            }
        }
    }
}

@Composable
private fun FeatureItem(
    iconRes: Int,
    text: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(15.dp)
        )
        Text(
            text = text,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun formatCurrency(amount: Double): String {
    val formatter = NumberFormat.getNumberInstance(Locale.US)
    return formatter.format(amount.toLong())
}
