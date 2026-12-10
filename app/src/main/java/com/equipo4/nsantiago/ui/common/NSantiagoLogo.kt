package com.equipo4.nsantiago.ui.common

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.runtime.Composable
import com.equipo4.nsantiago.R

/**
 * Logo de N'Santiago (ic_nsantiago_logo) recortado en círculo, sin estirarse.
 * El archivo original es un JPG horizontal con fondo blanco; aquí se muestra
 * solo el círculo central para que se vea bien sobre cualquier fondo.
 */
@Composable
fun NSantiagoLogo(
    size: Dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_nsantiago_logo),
            contentDescription = "N'Santiago",
            contentScale = ContentScale.Crop,
            modifier = Modifier.requiredSize(size * 1.5f)
        )
    }
}
