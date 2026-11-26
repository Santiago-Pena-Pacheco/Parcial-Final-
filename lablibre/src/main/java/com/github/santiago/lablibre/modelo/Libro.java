package com.github.santiago.lablibre.modelo;

import com.github.santiago.lablibre.excepciones.DatoMaterialInvalidoException;
import com.github.santiago.lablibre.excepciones.PlazoExcedidoException;
import java.time.LocalDate;

public class Libro extends PrestamoMaterial {

    private static final double MULTA_DIA = 1000;

    public Libro(String codigo, String nombre, String documento, LocalDate prestamo, LocalDate limite)
            throws DatoMaterialInvalidoException, PlazoExcedidoException {
        super(codigo, nombre, documento, prestamo, limite);
    }

    @Override
    public String getTipo() {
        return "LIBRO";
    }

    @Override
    public int getMaxDias() {
        return 15;
    }

    @Override
    public double calcularMultaBase() {
        return getDiasRetraso() * MULTA_DIA;
    }
}
