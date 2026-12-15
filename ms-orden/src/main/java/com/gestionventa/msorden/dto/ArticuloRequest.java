package com.gestionventa.msorden.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ArticuloRequest(
        @NotBlank @Size(max = 100) String descripcion,
        @NotNull @DecimalMin("0.00") BigDecimal precio) {
}
