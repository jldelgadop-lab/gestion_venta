package com.gestionventa.msorden.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Cabecera de la orden con sus detalles. Estado: 1 = activo, 2 = cancelado. */
public record OrdenCabecera(
        Long idOrdenVenta,
        LocalDate fechaCreacion,
        LocalDate fechaCancelacion,
        Integer estado,
        Long idCliente,
        String nombreDelCliente,
        BigDecimal subTotal,
        BigDecimal iva,
        BigDecimal total,
        List<OrdenDetalle> detalles) {

    public OrdenCabecera conDetalles(List<OrdenDetalle> nuevos) {
        return new OrdenCabecera(idOrdenVenta, fechaCreacion, fechaCancelacion, estado,
                idCliente, nombreDelCliente, subTotal, iva, total, nuevos);
    }
}
