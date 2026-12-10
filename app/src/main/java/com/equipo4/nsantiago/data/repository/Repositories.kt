package com.equipo4.nsantiago.data.repository

import com.equipo4.nsantiago.domain.repository.PropiedadRepository
import com.equipo4.nsantiago.domain.repository.UserRepository

object Repositories {
    val propiedades: PropiedadRepository by lazy { PropiedadRepositoryFake() }
    val users: UserRepository by lazy { UserRepositoryFake() }
}
