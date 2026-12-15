package com.gestionventa.msorden.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public record OrdenRequest(
        @NotNull Long idCliente,
        @NotEmpty @Valid List<Item> items) {

    /** Un item = un registro en ORDEN_DETALLE. */
    public record Item(
            @NotNull Long idArticulo,
            @NotNull @DecimalMin(value = "0.01") BigDecimal cantidad,
            /** Opcional: si no viene se usa el precio actual del artículo. */
            @DecimalMin(value = "0.00") BigDecimal precio) {
    }
}
