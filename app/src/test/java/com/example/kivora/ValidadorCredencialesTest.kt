package com.example.kivora

import com.example.kivora.herramientas.ValidadorCredenciales
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Pruebas de las reglas del login.
 * En Android Studio: clic derecho sobre este archivo → Run 'ValidadorCredencialesTest'.
 */
class ValidadorCredencialesTest {

    // ---------- Correo ----------
    @Test fun correoVacioEsInvalido() = assertNotNull(ValidadorCredenciales.validarCorreo(""))
    @Test fun correoSinArrobaEsInvalido() = assertNotNull(ValidadorCredenciales.validarCorreo("alumno.upve.mx"))
    @Test fun correoSinPuntoEsInvalido() = assertNotNull(ValidadorCredenciales.validarCorreo("alumno@upve"))
    @Test fun correoConEspaciosEsInvalido() = assertNotNull(ValidadorCredenciales.validarCorreo("al umno@upve.mx"))
    @Test fun correoCorrectoEsValido() = assertNull(ValidadorCredenciales.validarCorreo("alumno@upve.edu.mx"))

    // ---------- Contraseña ----------
    @Test fun contrasenaVaciaEsInvalida() = assertNotNull(ValidadorCredenciales.validarContrasena(""))
    @Test fun contrasenaCortaEsInvalida() = assertNotNull(ValidadorCredenciales.validarContrasena("abc123"))
    @Test fun contrasenaSoloLetrasEsInvalida() = assertNotNull(ValidadorCredenciales.validarContrasena("abcdefgh"))
    @Test fun contrasenaSoloNumerosEsInvalida() = assertNotNull(ValidadorCredenciales.validarContrasena("12345678"))
    @Test fun contrasenaConSimbolosEsInvalida() = assertNotNull(ValidadorCredenciales.validarContrasena("kivora2026!"))
    @Test fun contrasenaCorrectaEsValida() = assertNull(ValidadorCredenciales.validarContrasena("kivora2026"))

    // ---------- Registro ----------
    @Test fun nombreVacioEsInvalido() = assertNotNull(ValidadorCredenciales.validarNombre(""))
    @Test fun nombreConNumerosEsInvalido() = assertNotNull(ValidadorCredenciales.validarNombre("Hecmar99"))
    @Test fun nombreCorrectoEsValido() = assertNull(ValidadorCredenciales.validarNombre("Hecmar Arnoldo"))
    @Test fun confirmacionDistintaEsInvalida() =
        assertNotNull(ValidadorCredenciales.validarConfirmacion("kivora2026", "kivora2025"))
    @Test fun confirmacionIgualEsValida() =
        assertNull(ValidadorCredenciales.validarConfirmacion("kivora2026", "kivora2026"))

    // ---------- Saludo ----------
    @Test fun nombreSaleDelCorreo() =
        assertEquals("Hecmar", ValidadorCredenciales.nombreDesdeCorreo("hecmar.arnoldo@upve.edu.mx"))
}
