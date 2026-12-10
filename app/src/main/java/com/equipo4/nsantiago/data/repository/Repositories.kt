package com.equipo4.nsantiago.data.repository

import com.equipo4.nsantiago.domain.repository.PropiedadRepository
import com.equipo4.nsantiago.domain.repository.UserRepository

object Repositories {
    lateinit var appContext: android.content.Context

    val propiedades: PropiedadRepository by lazy { PublicacionRepositoryApi(appContext) }
    val users: UserRepository by lazy { UserRepositoryFake() }
}
