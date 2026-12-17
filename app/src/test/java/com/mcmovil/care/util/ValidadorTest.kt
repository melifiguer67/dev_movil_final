package com.mcmovil.care.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

// Pruebas del Validador: no necesitan emulador ni mocks porque es lógica pura.
// Formato: dado un dato -> se espera null (válido) o un mensaje de error.
class ValidadorTest {

    // ---------- Correo ----------
    @Test
    fun correo_valido_no_da_error() {
        assertNull(Validador.correo("cliente@mc.cl"))
    }

    @Test
    fun correo_vacio_da_error_de_obligatorio() {
        assertEquals("El correo es obligatorio", Validador.correo(""))
    }

    @Test
    fun correo_sin_arroba_da_error_de_formato() {
        assertNotNull(Validador.correo("clientemc.cl"))
    }

    @Test
    fun correo_sin_dominio_da_error_de_formato() {
        assertNotNull(Validador.correo("cliente@"))
    }

    // ---------- Clave ----------
    @Test
    fun clave_de_4_caracteres_es_valida() {
        assertNull(Validador.clave("1234"))
    }

    @Test
    fun clave_vacia_da_error() {
        assertEquals("La clave es obligatoria", Validador.clave(""))
    }

    @Test
    fun clave_de_3_caracteres_es_muy_corta() {
        assertEquals("La clave debe tener al menos 4 caracteres", Validador.clave("123"))
    }

    // ---------- Nombre ----------
    @Test
    fun nombre_con_letras_y_tildes_es_valido() {
        assertNull(Validador.nombre("Tomás Pérez"))
    }

    @Test
    fun nombre_con_numeros_da_error() {
        assertEquals("El nombre solo puede tener letras y espacios", Validador.nombre("Tomas123"))
    }

    @Test
    fun nombre_de_2_letras_es_muy_corto() {
        assertEquals("El nombre debe tener al menos 3 letras", Validador.nombre("Jo"))
    }

    // ---------- Título (límites: 5 a 50) ----------
    @Test
    fun titulo_de_5_caracteres_es_valido() {
        assertNull(Validador.titulo("Hola!"))
    }

    @Test
    fun titulo_de_4_caracteres_es_muy_corto() {
        assertEquals("El título debe tener al menos 5 caracteres", Validador.titulo("Hola"))
    }

    @Test
    fun titulo_de_51_caracteres_supera_el_maximo() {
        assertEquals("El título no puede superar los 50 caracteres", Validador.titulo("a".repeat(51)))
    }

    // ---------- Descripción (límites: 10 a 200) ----------
    @Test
    fun descripcion_de_10_caracteres_es_valida() {
        assertNull(Validador.descripcion("a".repeat(10)))
    }

    @Test
    fun descripcion_de_9_caracteres_es_muy_corta() {
        assertNotNull(Validador.descripcion("a".repeat(9)))
    }

    @Test
    fun descripcion_de_201_caracteres_supera_el_maximo() {
        assertNotNull(Validador.descripcion("a".repeat(201)))
    }

    // ---------- Equipo y rol ----------
    @Test
    fun equipo_sin_seleccionar_da_error() {
        assertEquals("Selecciona un equipo", Validador.equipo(0))
    }

    @Test
    fun equipo_seleccionado_no_da_error() {
        assertNull(Validador.equipo(3))
    }

    @Test
    fun rol_conocido_es_valido_y_desconocido_da_error() {
        assertNull(Validador.rol("TECNICO"))
        assertNotNull(Validador.rol("HACKER"))
    }
}