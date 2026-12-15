package com.gestionventa.msorden.dao;

import com.gestionventa.msorden.model.Cliente;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class ClienteDaoImpl implements ClienteDao {

    private static final RowMapper<Cliente> MAPPER = (rs, i) ->
            new Cliente(rs.getLong("id_cliente"), rs.getString("nombre_cliente"));

    private final JdbcTemplate jdbc;

    public ClienteDaoImpl(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Cliente insertar(String nombreCliente) {
        return jdbc.queryForObject(
                "INSERT INTO cliente (nombre_cliente) VALUES (?) RETURNING id_cliente, nombre_cliente",
                MAPPER, nombreCliente);
    }

    @Override
    public Optional<Cliente> buscarPorId(Long idCliente) {
        return jdbc.query("SELECT id_cliente, nombre_cliente FROM cliente WHERE id_cliente = ?",
                MAPPER, idCliente).stream().findFirst();
    }
}
