package com.gestionventa.msorden.service;

import com.gestionventa.msorden.dto.OrdenRequest;
import com.gestionventa.msorden.model.OrdenCabecera;

import java.time.LocalDate;
import java.util.List;

public interface OrdenService {

    OrdenCabecera crear(OrdenRequest request);

    OrdenCabecera cancelar(Long idOrdenVenta);

    OrdenCabecera obtenerPorId(Long idOrdenVenta);

    List<OrdenCabecera> listarPorFechaCreacion(LocalDate desde, LocalDate hasta);

    List<OrdenCabecera> listarPorFechaCancelacion(LocalDate desde, LocalDate hasta, int estado);
}
