package com.gestionventa.msorden.model;

import java.math.BigDecimal;

public record Articulo(Long idArticulo, String descripcion, BigDecimal precio) {
}
