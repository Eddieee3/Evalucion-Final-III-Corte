package com.serviciotecnico.dao;

import com.serviciotecnico.models.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class ClienteDAO {

    private static final String SQL_BUSCAR_POR_ID =
            "SELECT id_cliente, nombre, telefono, correo "
          + "FROM servicios.clientes WHERE id_cliente = ?";

    /** Busca un cliente por su identificador usando PreparedStatement (sin concatenar). */
    public Optional<Cliente> buscarPorId(int idCliente) throws SQLException {
        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(SQL_BUSCAR_POR_ID)) {
            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Cliente(
                            rs.getInt("id_cliente"),
                            rs.getString("nombre"),
                            rs.getString("telefono"),
                            rs.getString("correo")));
                }
                return Optional.empty();
            }
        }
    }
}
