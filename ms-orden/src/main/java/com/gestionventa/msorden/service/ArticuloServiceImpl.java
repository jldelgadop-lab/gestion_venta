package com.gestionventa.msorden.service;

import com.gestionventa.msorden.dao.ArticuloDao;
import com.gestionventa.msorden.dto.ArticuloRequest;
import com.gestionventa.msorden.model.Articulo;
import com.gestionventa.msorden.exception.RecursoNoEncontradoException;
import org.springframework.stereotype.Service;

import java.math.RoundingMode;

@Service
public class ArticuloServiceImpl implements ArticuloService {

    private final ArticuloDao articuloDao;

    public ArticuloServiceImpl(ArticuloDao articuloDao) {
        this.articuloDao = articuloDao;
    }

    @Override
    public Articulo obtenerPorId(Long idArticulo) {
        return articuloDao.buscarPorId(idArticulo)
                .orElseThrow(() -> new RecursoNoEncontradoException("Articulo no existe: " + idArticulo));
    }

    @Override
    public Articulo crear(ArticuloRequest request) {
        return articuloDao.insertar(request.descripcion().trim(),
                request.precio().setScale(2, RoundingMode.HALF_UP));
    }
}
