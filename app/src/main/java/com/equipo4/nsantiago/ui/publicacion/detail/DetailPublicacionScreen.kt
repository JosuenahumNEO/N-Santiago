package com.equipo4.nsantiago.ui.publicacion.detail

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.equipo4.nsantiago.R
import com.equipo4.nsantiago.ui.theme.nsantiagoColors
import com.equipo4.nsantiago.util.AppStrings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailPublicacionScreen(
    publicacionId: String,
    onBackClick: () -> Unit,
    onReportClick: () -> Unit,
    onEditClick: () -> Unit,
    viewModel: DetailPublicacionViewModel = viewModel()
) {
    LaunchedEffect(publicacionId) {
        viewModel.cargarPublicacion(publicacionId)
    }

    val uiState by viewModel.uiState.collectAsState()
    var showBottomSheet by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = stringResource(R.string.common_back),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showBottomSheet = true }) {
                        Icon(
                            Icons.Default.MoreVert,
                            contentDescription = stringResource(R.string.detail_options_menu_cd),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (val state = uiState) {
                is DetailPublicacionUiState.Loading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                is DetailPublicacionUiState.Error -> {
                    Text(
                        text = state.mensaje,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                is DetailPublicacionUiState.Success -> {
                    val pub = state.publicacion

                    DetailContent(
                        pub = pub,
                        onReportClick = onReportClick
                    )

                    if (showBottomSheet) {
                        ModalBottomSheet(
                            onDismissRequest = { showBottomSheet = false },
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ) {
                            HerramientasBottomSheet(
                                esPropietario = pub.esPropietario,
                                estaGuardado = pub.estaGuardado,
                                onGuardar = {
                                    viewModel.toggleGuardar()
                                    showBottomSheet = false
                                },
                                onEditar = {
                                    showBottomSheet = false
                                    onEditClick()
                                },
                                onCompartir = {
                                    showBottomSheet = false
                                },
                                onReportar = {
                                    showBottomSheet = false
                                    onReportClick()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailContent(
    pub: PublicacionDetail,
    onReportClick: () -> Unit
) {
    val context = LocalContext.current
    var isExpandedDescription by remember { mutableStateOf(false) }

    // Solo se muestran los datos que sí tiene el inmueble (nada de "0 baños")
    val datos = listOfNotNull(
        pub.metrosCuadrados.takeIf { it > 0 }?.let { R.drawable.ic_regla_medicion to "$it m²" },
        pub.recamaras.takeIf { it > 0 }?.let { R.drawable.ic_habitaciones to stringResource(R.string.property_bedrooms_format, it) },
        pub.banos.takeIf { it > 0 }?.let { R.drawable.ic_bathrooms to stringResource(R.string.property_bathrooms_format, it) },
        pub.cocheras.takeIf { it > 0 }?.let { R.drawable.ic_cocheras to stringResource(R.string.property_garages_format, it) }
    )

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // --- FOTOS ---
            PhotoGallery(
                images = pub.imagenes,
                imageUrls = pub.imageUrls,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .clip(RoundedCornerShape(24.dp))
            ) {
                if (pub.esPropietario) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                            .background(MaterialTheme.nsantiagoColors.tagTuPublicacionBg, RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.detail_your_listing),
                            color = MaterialTheme.nsantiagoColors.tagTuPublicacionText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // --- TÍTULO, PRECIO Y DIRECCIÓN ---
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(24.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val texto = MaterialTheme.colorScheme.onPrimaryContainer
                val precio = String.format("%,.0f", pub.precio)
                Text(pub.tipoPropiedad, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = texto)
                Text(pub.titulo, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = texto)
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = stringResource(
                            if (pub.esRenta) R.string.detail_rent_price_format else R.string.property_price_format,
                            precio
                        ),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = texto
                    )
                    if (pub.esRenta) {
                        Text(
                            text = stringResource(R.string.detail_per_month),
                            fontSize = 13.sp,
                            color = texto,
                            modifier = Modifier.padding(start = 4.dp, bottom = 3.dp)
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = texto, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(pub.direccion, fontSize = 13.sp, color = texto)
                }
            }

            // --- CARACTERÍSTICAS EN CUADROS ---
            if (datos.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    datos.forEach { (icono, etiqueta) ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
                                .padding(vertical = 12.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                painter = painterResource(icono),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(etiqueta, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }

            // --- DESCRIPCIÓN ---
            SeccionDetalle {
                Text(
                    text = pub.descripcion,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = if (isExpandedDescription || pub.esPropietario) Int.MAX_VALUE else 3
                )
                if (!pub.esPropietario && !isExpandedDescription) {
                    Text(
                        text = stringResource(R.string.detail_read_more),
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .clickable { isExpandedDescription = true }
                            .padding(vertical = 4.dp)
                    )
                }
            }

            // --- MÁS DETALLES ---
            SeccionDetalle {
                Text(
                    text = stringResource(R.string.detail_more_details),
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                (pub.caracteristicasColumna1 + pub.caracteristicasColumna2).forEach { item ->
                    Row(modifier = Modifier.padding(top = 8.dp)) {
                        Icon(
                            Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(item, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }

            // --- REPORTE (solo comprador) ---
            if (!pub.esPropietario) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = stringResource(R.string.detail_report_question),
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.detail_report_here),
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { onReportClick() }
                    )
                }
            }
        }

        // --- BOTONES DE CONTACTO (fijos abajo) ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (pub.telefonoVendedor.isNotBlank()) Button(
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW).apply {
                        data = Uri.parse("https://api.whatsapp.com/send?phone=${pub.telefonoVendedor}&text=${Uri.encode(AppStrings.get(R.string.detail_whatsapp_message))}")
                    }
                    runCatching { context.startActivity(intent) }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.nsantiagoColors.whatsappBtnBg,
                    contentColor = MaterialTheme.nsantiagoColors.whatsappBtnText
                ),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(imageVector = Icons.Default.Phone, contentDescription = null, tint = MaterialTheme.nsantiagoColors.whatsappBtnText)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "WhatsApp", color = MaterialTheme.nsantiagoColors.whatsappBtnText, fontWeight = FontWeight.Bold)
            }

            if (pub.emailVendedor.isNotBlank()) Button(
                onClick = {
                    val intent = Intent(Intent.ACTION_SENDTO).apply {
                        data = Uri.parse("mailto:${pub.emailVendedor}")
                        putExtra(Intent.EXTRA_SUBJECT, AppStrings.get(R.string.detail_email_subject, pub.titulo))
                    }
                    runCatching { context.startActivity(intent) }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.nsantiagoColors.correoBtnBg,
                    contentColor = MaterialTheme.nsantiagoColors.correoBtnText
                ),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(imageVector = Icons.Default.Email, contentDescription = null, tint = MaterialTheme.nsantiagoColors.correoBtnText)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = stringResource(R.string.detail_email), color = MaterialTheme.nsantiagoColors.correoBtnText, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SeccionDetalle(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
            .padding(16.dp),
        content = content
    )
}

@Composable
private fun HerramientasBottomSheet(
    esPropietario: Boolean,
    estaGuardado: Boolean,
    onGuardar: () -> Unit,
    onEditar: () -> Unit,
    onCompartir: () -> Unit,
    onReportar: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(R.string.detail_tools),
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(modifier = Modifier.height(16.dp))

        if (esPropietario) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onEditar() }
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.width(12.dp))
                Text(text = stringResource(R.string.create_listing_edit), color = MaterialTheme.colorScheme.onSurface)
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onCompartir() }
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.Share, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.width(12.dp))
                Text(text = stringResource(R.string.detail_share), color = MaterialTheme.colorScheme.onSurface)
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onGuardar() }
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (estaGuardado) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = if (estaGuardado) stringResource(R.string.detail_saved) else stringResource(R.string.detail_save),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onCompartir() }
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.Share, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.width(12.dp))
                Text(text = stringResource(R.string.detail_share), color = MaterialTheme.colorScheme.onSurface)
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onReportar() }
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.Flag, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.width(12.dp))
                Text(text = stringResource(R.string.detail_report), color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@Composable
private fun PhotoGallery(
    images: List<Int>,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit = {}
) {
    val totalPages = images.ifEmpty { listOf(1) }.size
    val pagerState = rememberPagerState(pageCount = { totalPages })

    Box(modifier = modifier) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            val imageRes = images.getOrNull(page) ?: R.drawable.prop_depto_sala
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
        content()
    }
}
