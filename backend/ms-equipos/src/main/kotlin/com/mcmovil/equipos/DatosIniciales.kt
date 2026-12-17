package com.mcmovil.equipos

import com.mcmovil.equipos.model.Equipo
import com.mcmovil.equipos.model.OrdenTrabajo
import com.mcmovil.equipos.model.Solicitud
import com.mcmovil.equipos.repository.EquipoRepository
import com.mcmovil.equipos.repository.OrdenRepository
import com.mcmovil.equipos.repository.SolicitudRepository
import org.springframework.boot.CommandLineRunner
import org.springframework.stereotype.Component

// Datos ficticios. clienteId 1 = Camila, 2 = Diego (vienen de ms-usuarios)
@Component
class DatosIniciales(
    private val equipos: EquipoRepository,
    private val ordenes: OrdenRepository,
    private val solicitudes: SolicitudRepository
) : CommandLineRunner {

    override fun run(vararg args: String) {
        if (equipos.count() > 0L) return

        equipos.saveAll(
            listOf(
                Equipo(
                    clienteId = 1, marca = "Lenovo", modelo = "ThinkPad E14", numeroSerie = "SN-LEN-0001",
                    accesorios = "Cargador y mochila", estado = "EN_REPARACION",
                    garantiaHasta = "2027-03-15", proximaMantencion = "2027-01-10"
                ),
                Equipo(
                    clienteId = 1, marca = "HP", modelo = "Pavilion 15", numeroSerie = "SN-HP-0002",
                    accesorios = "Cargador", estado = "LISTO",
                    garantiaHasta = "2027-06-20", proximaMantencion = "2027-02-05"
                ),
                Equipo(
                    clienteId = 2, marca = "Dell", modelo = "Inspiron 3520", numeroSerie = "SN-DEL-0003",
                    accesorios = "Sin accesorios", estado = "INGRESADO",
                    garantiaHasta = "2027-09-01", proximaMantencion = "2027-03-01"
                )
            )
        )

        ordenes.saveAll(
            listOf(
                OrdenTrabajo(
                    equipoId = 1, descripcion = "Limpieza y cambio de pasta térmica",
                    diagnostico = "Sobrecalentamiento", estado = "ENTREGADO", fecha = "2026-08-10",
                    costo = 25000, estadoAutorizacion = "APROBADA"
                ),
                OrdenTrabajo(
                    equipoId = 1, descripcion = "Cambio de disco SSD",
                    diagnostico = "Disco con sectores dañados", estado = "EN_REPARACION", fecha = "2026-12-01",
                    costo = 45000, estadoAutorizacion = "PENDIENTE"
                ),
                OrdenTrabajo(
                    equipoId = 2, descripcion = "Optimización y formateo",
                    diagnostico = "Sistema lento", estado = "LISTO", fecha = "2026-11-20",
                    costo = 20000, estadoAutorizacion = "NO_REQUIERE"
                ),
                OrdenTrabajo(
                    equipoId = 3, descripcion = "Cambio de pantalla",
                    diagnostico = "Pantalla quebrada", estado = "INGRESADO", fecha = "2026-12-10",
                    costo = 60000, estadoAutorizacion = "PENDIENTE"
                )
            )
        )

        solicitudes.save(
            Solicitud(
                clienteId = 1, equipoId = 2, titulo = "Revisión de batería",
                descripcion = "La batería dura muy poco", fecha = "2026-12-05"
            )
        )
    }
}