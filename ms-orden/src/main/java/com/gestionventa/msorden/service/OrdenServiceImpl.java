package com.gestionventa.msorden.service;

import com.gestionventa.msorden.dao.ArticuloDao;
import com.gestionventa.msorden.dao.ClienteDao;
import com.gestionventa.msorden.dao.OrdenDao;
import com.gestionventa.msorden.dto.OrdenRequest;
import com.gestionventa.msorden.exception.RecursoNoEncontradoException;
import com.gestionventa.msorden.exception.ReglaNegocioException;
import com.gestionventa.msorden.model.Articulo;
import com.gestionventa.msorden.model.Cliente;
import com.gestionventa.msorden.model.OrdenCabecera;
import com.gestionventa.msorden.model.OrdenDetalle;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrdenServiceImpl implements OrdenService {

    private static final int ESTADO_ACTIVO = 1;
    private static final int ESTADO_CANCELADO = 2;

    private final OrdenDao ordenDao;
    private final ClienteDao clienteDao;
    private final ArticuloDao articuloDao;
    private final BigDecimal ivaPorcentaje;

    public OrdenServiceImpl(OrdenDao ordenDao, ClienteDao clienteDao, ArticuloDao articuloDao,
                            @Value("${orden.iva.porcentaje:0.13}") BigDecimal ivaPorcentaje) {
        this.ordenDao = ordenDao;
        this.clienteDao = clienteDao;
        this.articuloDao = articuloDao;
        this.ivaPorcentaje = ivaPorcentaje;
    }

    @Override
    @Transactional
    public OrdenCabecera crear(OrdenRequest request) {
        Cliente cliente = clienteDao.buscarPorId(request.idCliente())
                .orElseThrow(() -> new RecursoNoEncontradoException("Cliente no existe: " + request.idCliente()));

        // Calcula cada línea (un detalle por artículo) con el precio vigente del artículo
        List<OrdenDetalle> lineas = new ArrayList<>();
        BigDecimal subTotal = BigDecimal.ZERO;
        for (OrdenRequest.Item item : request.items()) {
            Articulo art = articuloDao.buscarPorId(item.idArticulo())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Artículo no existe: " + item.idArticulo()));
            BigDecimal cantidad = item.cantidad().setScale(2, RoundingMode.HALF_UP);
            BigDecimal precio = (item.precio() != null ? item.precio() : art.precio())
                    .setScale(2, RoundingMode.HALF_UP);
            BigDecimal totalLinea = precio.multiply(cantidad).setScale(2, RoundingMode.HALF_UP);
            subTotal = subTotal.add(totalLinea);
            lineas.add(new OrdenDetalle(null, null, art.idArticulo(), cantidad, precio, totalLinea));
        }

        BigDecimal iva = subTotal.multiply(ivaPorcentaje).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = subTotal.add(iva);

        OrdenCabecera cab = ordenDao.insertarCabecera(new OrdenCabecera(
                null, LocalDate.now(), null, ESTADO_ACTIVO,
                cliente.idCliente(), cliente.nombreCliente(), subTotal, iva, total, List.of()));

        List<OrdenDetalle> guardados = new ArrayList<>();
        for (OrdenDetalle l : lineas) {
            guardados.add(ordenDao.insertarDetalle(new OrdenDetalle(
                    null, cab.idOrdenVenta(), l.idArticulo(), l.cantidad(), l.precio(), l.totalArticulo())));
        }
        return cab.conDetalles(guardados);
    }

    @Override
    @Transactional
    public OrdenCabecera cancelar(Long idOrdenVenta) {
        OrdenCabecera orden = ordenDao.buscarCabeceraPorId(idOrdenVenta)
                .orElseThrow(() -> new RecursoNoEncontradoException("Orden no existe: " + idOrdenVenta));
        if (orden.estado() == ESTADO_CANCELADO) {
            throw new ReglaNegocioException("La orden " + idOrdenVenta + " ya está cancelada");
        }
        ordenDao.cancelar(idOrdenVenta, LocalDate.now());
        return obtenerPorId(idOrdenVenta);
    }

    @Override
    @Transactional(readOnly = true)
    public OrdenCabecera obtenerPorId(Long idOrdenVenta) {
        return ordenDao.buscarCabeceraPorId(idOrdenVenta)
                .map(this::conDetalles)
                .orElseThrow(() -> new RecursoNoEncontradoException("Orden no existe: " + idOrdenVenta));
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrdenCabecera> listarPorFechaCreacion(LocalDate desde, LocalDate hasta) {
        validarRango(desde, hasta);
        return ordenDao.buscarPorRangoFechaCreacion(desde, hasta).stream().map(this::conDetalles).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrdenCabecera> listarPorFechaCancelacion(LocalDate desde, LocalDate hasta, int estado) {
        validarRango(desde, hasta);
        if (estado != ESTADO_ACTIVO && estado != ESTADO_CANCELADO) {
            throw new ReglaNegocioException("Estado inválido (1 = activo, 2 = cancelado)");
        }
        return ordenDao.buscarPorRangoFechaCancelacion(desde, hasta, estado).stream().map(this::conDetalles).toList();
    }

    private OrdenCabecera conDetalles(OrdenCabecera c) {
        return c.conDetalles(ordenDao.buscarDetallesPorOrden(c.idOrdenVenta()));
    }

    private void validarRango(LocalDate desde, LocalDate hasta) {
        if (desde.isAfter(hasta)) {
            throw new ReglaNegocioException("La fecha 'desde' no puede ser mayor que 'hasta'");
        }
    }
}
