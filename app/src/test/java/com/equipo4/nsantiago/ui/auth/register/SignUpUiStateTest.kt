package com.equipo4.nsantiago.ui.auth.register

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SignUpUiStateTest {
    @Test
    fun passwordMatchesApiLengthLimit() {
        assertTrue(SignUpUiState(password = "aA1".repeat(24)).isPasswordValid)
        assertFalse(SignUpUiState(password = "aA1".repeat(24) + "a").isPasswordValid)
    }
}
