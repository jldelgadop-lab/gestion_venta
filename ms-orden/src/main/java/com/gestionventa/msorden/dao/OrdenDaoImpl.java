package com.gestionventa.msorden.dao;

import com.gestionventa.msorden.model.OrdenCabecera;
import com.gestionventa.msorden.model.OrdenDetalle;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public class OrdenDaoImpl implements OrdenDao {

    private static final String COLS_CAB = """
            id_orden_venta, fecha_creacion, fecha_cancelacion, estado, id_cliente,
            nombre_del_cliente, sub_total, iva, total""";

    private static final RowMapper<OrdenCabecera> CAB_MAPPER = (rs, i) -> {
        var fc = rs.getDate("fecha_cancelacion");
        return new OrdenCabecera(
                rs.getLong("id_orden_venta"),
                rs.getDate("fecha_creacion").toLocalDate(),
                fc == null ? null : fc.toLocalDate(),
                rs.getInt("estado"),
                rs.getLong("id_cliente"),
                rs.getString("nombre_del_cliente"),
                rs.getBigDecimal("sub_total"),
                rs.getBigDecimal("iva"),
                rs.getBigDecimal("total"),
                List.of());
    };

    private static final RowMapper<OrdenDetalle> DET_MAPPER = (rs, i) -> new OrdenDetalle(
            rs.getLong("id_orden_venta_detalle"),
            rs.getLong("id_orden_venta"),
            rs.getLong("id_articulo"),
            rs.getBigDecimal("cantidad"),
            rs.getBigDecimal("precio"),
            rs.getBigDecimal("total_articulo"));

    private final JdbcTemplate jdbc;

    public OrdenDaoImpl(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public OrdenCabecera insertarCabecera(OrdenCabecera c) {
        return jdbc.queryForObject("""
                INSERT INTO orden_cabecera
                    (fecha_creacion, fecha_cancelacion, estado, id_cliente, nombre_del_cliente, sub_total, iva, total)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """ + "RETURNING " + COLS_CAB,
                CAB_MAPPER,
                java.sql.Date.valueOf(c.fechaCreacion()),
                c.fechaCancelacion() == null ? null : java.sql.Date.valueOf(c.fechaCancelacion()),
                c.estado(), c.idCliente(), c.nombreDelCliente(), c.subTotal(), c.iva(), c.total());
    }

    @Override
    public OrdenDetalle insertarDetalle(OrdenDetalle d) {
        return jdbc.queryForObject("""
                INSERT INTO orden_detalle (id_orden_venta, id_articulo, cantidad, precio, total_articulo)
                VALUES (?, ?, ?, ?, ?)
                RETURNING id_orden_venta_detalle, id_orden_venta, id_articulo, cantidad, precio, total_articulo""",
                DET_MAPPER,
                d.idOrdenVenta(), d.idArticulo(), d.cantidad(), d.precio(), d.totalArticulo());
    }

    @Override
    public int cancelar(Long idOrdenVenta, LocalDate fechaCancelacion) {
        return jdbc.update(
                "UPDATE orden_cabecera SET estado = 2, fecha_cancelacion = ? WHERE id_orden_venta = ?",
                java.sql.Date.valueOf(fechaCancelacion), idOrdenVenta);
    }

    @Override
    public Optional<OrdenCabecera> buscarCabeceraPorId(Long idOrdenVenta) {
        return jdbc.query("SELECT " + COLS_CAB + " FROM orden_cabecera WHERE id_orden_venta = ?",
                CAB_MAPPER, idOrdenVenta).stream().findFirst();
    }

    @Override
    public List<OrdenDetalle> buscarDetallesPorOrden(Long idOrdenVenta) {
        return jdbc.query("""
                SELECT id_orden_venta_detalle, id_orden_venta, id_articulo, cantidad, precio, total_articulo
                FROM orden_detalle WHERE id_orden_venta = ? ORDER BY id_orden_venta_detalle""",
                DET_MAPPER, idOrdenVenta);
    }

    @Override
    public List<OrdenCabecera> buscarPorRangoFechaCreacion(LocalDate desde, LocalDate hasta) {
        return jdbc.query("SELECT " + COLS_CAB + """
                 FROM orden_cabecera
                WHERE fecha_creacion BETWEEN ? AND ?
                ORDER BY id_orden_venta""",
                CAB_MAPPER, java.sql.Date.valueOf(desde), java.sql.Date.valueOf(hasta));
    }

    @Override
    public List<OrdenCabecera> buscarPorRangoFechaCancelacion(LocalDate desde, LocalDate hasta, int estado) {
        return jdbc.query("SELECT " + COLS_CAB + """
                 FROM orden_cabecera
                WHERE estado = ? AND fecha_cancelacion BETWEEN ? AND ?
                ORDER BY id_orden_venta""",
                CAB_MAPPER, estado, java.sql.Date.valueOf(desde), java.sql.Date.valueOf(hasta));
    }
}
