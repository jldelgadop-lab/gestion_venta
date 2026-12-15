package com.gestionventa.msorden.model;

import java.math.BigDecimal;

public record OrdenDetalle(
        Long idOrdenVentaDetalle,
        Long idOrdenVenta,
        Long idArticulo,
        BigDecimal cantidad,
        BigDecimal precio,
        BigDecimal totalArticulo) {
}
