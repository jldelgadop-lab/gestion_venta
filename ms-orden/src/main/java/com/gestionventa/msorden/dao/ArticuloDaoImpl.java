package com.gestionventa.msorden.dao;

import com.gestionventa.msorden.model.Articulo;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;

@Repository
public class ArticuloDaoImpl implements ArticuloDao {

    private static final RowMapper<Articulo> MAPPER = (rs, i) ->
            new Articulo(rs.getLong("id_articulo"), rs.getString("descripcion"), rs.getBigDecimal("precio"));

    private final JdbcTemplate jdbc;

    public ArticuloDaoImpl(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Articulo insertar(String descripcion, BigDecimal precio) {
        return jdbc.queryForObject(
                "INSERT INTO articulo (descripcion, precio) VALUES (?, ?) RETURNING id_articulo, descripcion, precio",
                MAPPER, descripcion, precio);
    }

    @Override
    public Optional<Articulo> buscarPorId(Long idArticulo) {
        return jdbc.query("SELECT id_articulo, descripcion, precio FROM articulo WHERE id_articulo = ?",
                MAPPER, idArticulo).stream().findFirst();
    }
}
