package com.github.santiago.lablibre.persistencia;

import com.github.santiago.lablibre.excepciones.MaterialNoDisponibleException;
import com.github.santiago.lablibre.modelo.PrestamoMaterial;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface PrestamoDAO {

    void insertar(PrestamoMaterial p) throws SQLException, MaterialNoDisponibleException;

    void actualizar(PrestamoMaterial p) throws SQLException;

    void eliminar(int id) throws SQLException;

    List<PrestamoMaterial> listar() throws SQLException;

    /** Consulta a: préstamos sin devolver cuya fecha límite es anterior a la fecha dada. */
    List<PrestamoMaterial> vencidosA(LocalDate fecha) throws SQLException;

    /** Consulta b: total de multas cobradas por tipo de material. */
    Map<String, Double> multasPorTipo() throws SQLException;
}
