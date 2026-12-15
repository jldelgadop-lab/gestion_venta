package com.gestionventa.msorden.service;

import com.gestionventa.msorden.dto.ArticuloRequest;
import com.gestionventa.msorden.model.Articulo;

public interface ArticuloService {
    Articulo obtenerPorId(Long idArticulo);

    Articulo crear(ArticuloRequest request);
}
