package com.gestionventa.msorden.dao;

import com.gestionventa.msorden.model.Articulo;

import java.math.BigDecimal;
import java.util.Optional;

public interface ArticuloDao {
    Articulo insertar(String descripcion, BigDecimal precio);

    Optional<Articulo> buscarPorId(Long idArticulo);
}
