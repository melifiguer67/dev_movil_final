package com.mcmovil.care.viewmodel

import com.mcmovil.care.data.repository.Repositorio
import com.mcmovil.care.model.Usuario
import com.mcmovil.care.util.CredencialesInvalidasException
import com.mcmovil.care.util.Sesion
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.io.IOException

// Pruebas del AuthViewModel. El Repositorio (red + Room) se MOCKEA: así probamos
// solo la lógica del ViewModel, sin servidor, sin base de datos y sin emulador.
@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    private lateinit var repo: Repositorio
    private lateinit var vm: AuthViewModel

    private val camila = Usuario(1, "Camila Rojas", "cliente@mc.cl", "CLIENTE")

    @Before
    fun preparar() {
        // viewModelScope usa el hilo principal de Android, que no existe en un test de JVM.
        // Se reemplaza por un despachador de pruebas que ejecuta todo de inmediato.
        Dispatchers.setMain(UnconfinedTestDispatcher())
        repo = mockk()                 // Repositorio falso: solo responde lo que le indiquemos
        vm = AuthViewModel(repo)
    }

    @After
    fun limpiar() {
        Dispatchers.resetMain()
        Sesion.cerrar()
    }

    @Test
    fun login_exitoso_guarda_el_usuario_en_el_estado_y_en_la_sesion() {
        // Dado: el servidor acepta las credenciales
        coEvery { repo.login("cliente@mc.cl", "1234") } returns camila

        // Cuando: el usuario escribe y presiona "Iniciar sesión"
        vm.onCorreoChange("cliente@mc.cl")
        vm.onClaveChange("1234")
        vm.iniciarSesion()

        // Entonces: el estado trae al usuario, no hay errores y termina de cargar
        assertEquals(camila, vm.estado.value.usuario)
        assertEquals(camila, Sesion.usuario)
        assertNull(vm.estado.value.errorGeneral)
        assertFalse(vm.estado.value.cargando)
    }

    @Test
    fun credenciales_incorrectas_muestran_error_y_no_inician_sesion() {
        // Dado: el servidor responde 401 (el Repositorio lanza nuestra excepción propia)
        coEvery { repo.login(any(), any()) } throws CredencialesInvalidasException()

        vm.onCorreoChange("cliente@mc.cl")
        vm.onClaveChange("claveMala")
        vm.iniciarSesion()

        assertEquals("Correo o clave incorrectos", vm.estado.value.errorGeneral)
        assertNull(vm.estado.value.usuario)
        assertNull(Sesion.usuario)
        assertFalse(vm.estado.value.cargando)
    }

    @Test
    fun servidor_caido_muestra_mensaje_de_conexion_sin_cerrar_la_app() {
        // Dado: la red falla (try-catch de IOException)
        coEvery { repo.login(any(), any()) } throws IOException("sin red")

        vm.onCorreoChange("cliente@mc.cl")
        vm.onClaveChange("1234")
        vm.iniciarSesion()

        assertNotNull(vm.estado.value.errorGeneral)
        assertEquals(
            "No se pudo conectar con el servidor. ¿Están encendidos los microservicios?",
            vm.estado.value.errorGeneral
        )
        assertNull(vm.estado.value.usuario)
    }

    @Test
    fun error_inesperado_muestra_mensaje_generico() {
        coEvery { repo.login(any(), any()) } throws IllegalStateException("fallo raro")

        vm.onCorreoChange("cliente@mc.cl")
        vm.onClaveChange("1234")
        vm.iniciarSesion()

        assertEquals("Ocurrió un error inesperado", vm.estado.value.errorGeneral)
    }

    @Test
    fun con_datos_invalidos_no_se_llama_al_servidor() {
        // Cuando: se intenta iniciar sesión con correo y clave vacíos
        vm.iniciarSesion()

        // Entonces: aparecen los errores de validación...
        assertEquals("El correo es obligatorio", vm.estado.value.errorCorreo)
        assertEquals("La clave es obligatoria", vm.estado.value.errorClave)
        // ...y NUNCA se llamó al Repositorio (no se gasta red con datos inválidos)
        coVerify(exactly = 0) { repo.login(any(), any()) }
    }

    @Test
    fun escribir_un_correo_invalido_actualiza_el_error_en_vivo() {
        vm.onCorreoChange("correo-malo")

        assertEquals("correo-malo", vm.estado.value.correo)
        assertNotNull(vm.estado.value.errorCorreo)
    }

    @Test
    fun el_correo_se_envia_sin_espacios_sobrantes() {
        coEvery { repo.login("cliente@mc.cl", "1234") } returns camila

        vm.onCorreoChange("  cliente@mc.cl  ")
        vm.onClaveChange("1234")
        vm.iniciarSesion()

        // Se verifica que el Repositorio recibió el correo ya recortado (trim)
        coVerify(exactly = 1) { repo.login("cliente@mc.cl", "1234") }
        assertEquals(camila, vm.estado.value.usuario)
    }
}