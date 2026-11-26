package com.github.santiago.lablibre.modelo;

import com.github.santiago.lablibre.excepciones.DatoMaterialInvalidoException;
import com.github.santiago.lablibre.excepciones.PlazoExcedidoException;
import java.time.LocalDate;

public class Portatil extends PrestamoMaterial implements Asegurable {

    private static final double MULTA_DIA = 10000;
    private static final double PORCENTAJE_SEGURO = 0.02;

    private double valorComercial;

    public Portatil(String codigo, String nombre, String documento, LocalDate prestamo,
                    LocalDate limite, double valorComercial)
            throws DatoMaterialInvalidoException, PlazoExcedidoException {
        super(codigo, nombre, documento, prestamo, limite);
        setValorComercial(valorComercial);
    }

    public void setValorComercial(double valor) throws DatoMaterialInvalidoException {
        if (valor <= 0) {
            throw new DatoMaterialInvalidoException("El valor comercial debe ser mayor que 0.");
        }
        this.valorComercial = valor;
    }

    @Override
    public Double getValorComercial() {
        return valorComercial;
    }

    @Override
    public String getTipo() {
        return "PORTATIL";
    }

    @Override
    public int getMaxDias() {
        return 3;
    }

    @Override
    public double calcularMultaBase() {
        return getDiasRetraso() * MULTA_DIA;
    }

    @Override
    public double calcularSeguro() {
        return valorComercial * PORCENTAJE_SEGURO;
    }

    @Override
    public double getSeguro() {
        return calcularSeguro();
    }
}
