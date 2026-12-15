package com.gestionventa.msorden.dao;

import com.gestionventa.msorden.model.OrdenCabecera;
import com.gestionventa.msorden.model.OrdenDetalle;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface OrdenDao {

    /** Inserta la cabecera (el id lo genera la secuencia) y devuelve la cabecera creada. */
    OrdenCabecera insertarCabecera(OrdenCabecera cabecera);

    OrdenDetalle insertarDetalle(OrdenDetalle detalle);

    /** Cancela la orden: estado = 2 y fecha_cancelacion = fecha. Devuelve filas afectadas. */
    int cancelar(Long idOrdenVenta, LocalDate fechaCancelacion);

    Optional<OrdenCabecera> buscarCabeceraPorId(Long idOrdenVenta);

    List<OrdenDetalle> buscarDetallesPorOrden(Long idOrdenVenta);

    List<OrdenCabecera> buscarPorRangoFechaCreacion(LocalDate desde, LocalDate hasta);

    List<OrdenCabecera> buscarPorRangoFechaCancelacion(LocalDate desde, LocalDate hasta, int estado);
}
