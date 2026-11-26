package com.github.santiago.lablibre.persistencia;

import com.github.santiago.lablibre.excepciones.MaterialNoDisponibleException;
import com.github.santiago.lablibre.modelo.PrestamoMaterial;
import com.github.santiago.lablibre.patron.PrestamoFactory;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PrestamoDAOJdbc implements PrestamoDAO {

    private static final String COLUMNAS = "tipo, codigo_material, nombre_material, documento_usuario, "
            + "fecha_prestamo, fecha_limite, fecha_devolucion, valor_comercial, componentes, "
            + "componentes_faltantes, politica, seguro, multa_base, multa_final";

    private static final String SQL_INSERT = "INSERT INTO prestamo (" + COLUMNAS
            + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_UPDATE = "UPDATE prestamo SET tipo=?, codigo_material=?, "
            + "nombre_material=?, documento_usuario=?, fecha_prestamo=?, fecha_limite=?, "
            + "fecha_devolucion=?, valor_comercial=?, componentes=?, componentes_faltantes=?, "
            + "politica=?, seguro=?, multa_base=?, multa_final=? WHERE id=?";

    @Override
    public void insertar(PrestamoMaterial p) throws SQLException, MaterialNoDisponibleException {
        try (Connection con = Conexion.obtener()) {
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT COUNT(*) FROM prestamo WHERE codigo_material = ? AND fecha_devolucion IS NULL")) {
                ps.setString(1, p.getCodigoMaterial());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new MaterialNoDisponibleException("El material " + p.getCodigoMaterial()
                                + " tiene un préstamo sin devolver.");
                    }
                }
            }
            try (PreparedStatement ps = con.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
                llenar(ps, p);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        p.setId(keys.getInt(1));
                    }
                }
            }
        }
    }

    @Override
    public void actualizar(PrestamoMaterial p) throws SQLException {
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(SQL_UPDATE)) {
            llenar(ps, p);
            ps.setInt(15, p.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void eliminar(int id) throws SQLException {
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement("DELETE FROM prestamo WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public List<PrestamoMaterial> listar() throws SQLException {
        return consultar("SELECT id, " + COLUMNAS + " FROM prestamo ORDER BY id", null);
    }

    @Override
    public List<PrestamoMaterial> vencidosA(LocalDate fecha) throws SQLException {
        return consultar("SELECT id, " + COLUMNAS
                + " FROM prestamo WHERE fecha_devolucion IS NULL AND fecha_limite < ? ORDER BY fecha_limite",
                fecha);
    }

    @Override
    public Map<String, Double> multasPorTipo() throws SQLException {
        Map<String, Double> totales = new LinkedHashMap<>();
        String sql = "SELECT tipo, COALESCE(SUM(multa_final), 0) AS total FROM prestamo "
                + "WHERE fecha_devolucion IS NOT NULL GROUP BY tipo ORDER BY tipo";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                totales.put(rs.getString("tipo"), rs.getDouble("total"));
            }
        }
        return totales;
    }

    // ----- Auxiliares -----

    private List<PrestamoMaterial> consultar(String sql, LocalDate fecha) throws SQLException {
        List<PrestamoMaterial> lista = new ArrayList<>();
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (fecha != null) {
                ps.setDate(1, Date.valueOf(fecha));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(reconstruir(rs));
                }
            }
        }
        return lista;
    }

    private void llenar(PreparedStatement ps, PrestamoMaterial p) throws SQLException {
        ps.setString(1, p.getTipo());
        ps.setString(2, p.getCodigoMaterial());
        ps.setString(3, p.getNombreMaterial());
        ps.setString(4, p.getDocumentoUsuario());
        ps.setDate(5, Date.valueOf(p.getFechaPrestamo()));
        ps.setDate(6, Date.valueOf(p.getFechaLimite()));
        if (p.getFechaDevolucion() == null) {
            ps.setNull(7, Types.DATE);
        } else {
            ps.setDate(7, Date.valueOf(p.getFechaDevolucion()));
        }
        if (p.getValorComercial() == null) {
            ps.setNull(8, Types.DOUBLE);
        } else {
            ps.setDouble(8, p.getValorComercial());
        }
        if (p.getComponentes() == null) {
            ps.setNull(9, Types.INTEGER);
        } else {
            ps.setInt(9, p.getComponentes());
        }
        if (p.getComponentesFaltantes() == null) {
            ps.setNull(10, Types.INTEGER);
        } else {
            ps.setInt(10, p.getComponentesFaltantes());
        }
        ps.setString(11, p.getPoliticaNombre());
        ps.setDouble(12, p.getSeguro());
        ps.setDouble(13, p.calcularMultaBase());
        if (p.getMultaFinalGuardada() == null) {
            ps.setNull(14, Types.DOUBLE);
        } else {
            ps.setDouble(14, p.getMultaFinalGuardada());
        }
    }

    private PrestamoMaterial reconstruir(ResultSet rs) throws SQLException {
        try {
            Date prestamo = rs.getDate("fecha_prestamo");
            Date limite = rs.getDate("fecha_limite");
            Date devolucion = rs.getDate("fecha_devolucion");
            Double valor = rs.getDouble("valor_comercial");
            if (rs.wasNull()) {
                valor = null;
            }
            Integer componentes = rs.getInt("componentes");
            if (rs.wasNull()) {
                componentes = null;
            }
            Integer faltantes = rs.getInt("componentes_faltantes");
            if (rs.wasNull()) {
                faltantes = null;
            }
            Double multaFinal = rs.getDouble("multa_final");
            if (rs.wasNull()) {
                multaFinal = null;
            }
            PrestamoMaterial p = PrestamoFactory.crear(rs.getString("tipo"),
                    rs.getString("codigo_material"), rs.getString("nombre_material"),
                    rs.getString("documento_usuario"), prestamo.toLocalDate(), limite.toLocalDate(),
                    valor, componentes, faltantes);
            p.setId(rs.getInt("id"));
            p.restaurarCobro(devolucion == null ? null : devolucion.toLocalDate(),
                    rs.getString("politica"), multaFinal);
            return p;
        } catch (SQLException e) {
            throw e;
        } catch (Exception e) {
            throw new SQLException("Registro inconsistente en la base de datos: " + e.getMessage(), e);
        }
    }
}
