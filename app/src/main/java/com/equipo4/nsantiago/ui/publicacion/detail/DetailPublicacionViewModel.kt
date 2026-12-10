package com.equipo4.nsantiago.ui.publicacion.detail

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.equipo4.nsantiago.data.repository.PublicacionRepositoryApi
import com.equipo4.nsantiago.domain.model.ListingType
import com.equipo4.nsantiago.domain.model.Property
import com.equipo4.nsantiago.domain.model.PropertyType
import com.equipo4.nsantiago.domain.repository.PropiedadRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

import com.equipo4.nsantiago.util.AppStrings
import com.equipo4.nsantiago.R

class DetailPublicacionViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: PropiedadRepository = com.equipo4.nsantiago.data.repository.Repositories.propiedades

    private val _uiState = MutableStateFlow<DetailPublicacionUiState>(DetailPublicacionUiState.Loading)
    val uiState: StateFlow<DetailPublicacionUiState> = _uiState.asStateFlow()

    fun cargarPublicacion(id: String) {
        viewModelScope.launch {
            _uiState.value = DetailPublicacionUiState.Loading
            try {
                val property = repository.getById(id)
                if (property == null) {
                    _uiState.value = DetailPublicacionUiState.Error(AppStrings.get(R.string.detail_error_not_found))
                } else {
                    _uiState.value = DetailPublicacionUiState.Success(property.toDetail())
                }
            } catch (e: Exception) {
                _uiState.value = DetailPublicacionUiState.Error(AppStrings.get(R.string.detail_error_load))
            }
        }
    }

    fun toggleGuardar() {
        val currentState = _uiState.value
        if (currentState is DetailPublicacionUiState.Success) {
            val pub = currentState.publicacion
            val nuevoEstadoGuardado = !pub.estaGuardado
            _uiState.value = DetailPublicacionUiState.Success(pub.copy(estaGuardado = nuevoEstadoGuardado))
            // Se guarda en el repositorio para que Lista, Mapa y Guardados lo reflejen.
            viewModelScope.launch { repository.setSaved(pub.id, nuevoEstadoGuardado) }
        }
    }
}

/** Adapta una propiedad del repositorio al modelo del detalle (descripción y vendedor son de prueba). */
private fun Property.toDetail(): PublicacionDetail {
    val tipoLabel = when (type) {
        PropertyType.CASA -> AppStrings.get(R.string.search_filters_type_house)
        PropertyType.DEPARTAMENTO -> AppStrings.get(R.string.search_filters_type_apartment)
        PropertyType.CUARTO -> AppStrings.get(R.string.listing_type_room)
        PropertyType.TERRENO -> AppStrings.get(R.string.search_filters_type_land)
    }
    return PublicacionDetail(
        id = id,
        titulo = title,
        descripcion = description.ifBlank { "Sin descripción" },
        precio = price,
        esRenta = listingType == ListingType.RENTA,
        tipoPropiedad = tipoLabel,
        direccion = location,
        imagenes = images,
        imageUrls = imageUrls,
        metrosCuadrados = areaSqM,
        recamaras = bedrooms ?: 0,
        banos = bathrooms ?: 0,
        cocheras = garages ?: 0,
        caracteristicasColumna1 = listOf(
            if (amueblado) "Amueblado" else "Sin amueblar",
            if (mascotasPermitidas) "Se permiten mascotas" else "No se permiten mascotas"
        ),
        caracteristicasColumna2 = listOfNotNull(
            "Elevador".takeIf { elevador },
            "Patio o jardín".takeIf { jardinPatio },
            rules.takeIf { it.isNotBlank() }?.let { "Reglas: $it" }
        ),
        esPropietario = false,
        estaGuardado = isSaved,
        telefonoVendedor = sellerPhone.filter { it.isDigit() }.let { if (it.length == 10) "52$it" else it },
        emailVendedor = sellerEmail
    )
}