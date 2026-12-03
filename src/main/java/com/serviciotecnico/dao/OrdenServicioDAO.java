package com.serviciotecnico.dao;

import com.serviciotecnico.models.Cliente;
import com.serviciotecnico.models.OrdenServicio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class OrdenServicioDAO {

    private static final String SQL_POR_CLIENTE =
            "SELECT o.id_orden, o.fecha_orden, o.tipo_servicio, o.costo, o.estado, "
          + "       c.id_cliente, c.nombre, c.telefono, c.correo "
          + "FROM servicios.ordenes_servicio o "
          + "JOIN servicios.clientes c ON c.id_cliente = o.id_cliente "
          + "WHERE o.id_cliente = ? "
          + "ORDER BY o.fecha_orden, o.id_orden";

    /** Órdenes de un cliente (consulta parametrizada; el valor nunca se concatena). */
    public List<OrdenServicio> listarPorCliente(int idCliente) throws SQLException {
        List<OrdenServicio> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(SQL_POR_CLIENTE)) {
            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Cliente c = new Cliente(rs.getInt("id_cliente"), rs.getString("nombre"),
                            rs.getString("telefono"), rs.getString("correo"));
                    lista.add(new OrdenServicio(
                            rs.getInt("id_orden"),
                            c,
                            rs.getDate("fecha_orden").toLocalDate(),
                            rs.getString("tipo_servicio"),
                            rs.getBigDecimal("costo"),
                            rs.getString("estado")));
                }
            }
        }
        return lista;
    }
}
