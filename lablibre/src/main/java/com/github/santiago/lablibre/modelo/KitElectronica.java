package com.github.santiago.lablibre.modelo;

import com.github.santiago.lablibre.excepciones.DatoMaterialInvalidoException;
import com.github.santiago.lablibre.excepciones.DevolucionInvalidaException;
import com.github.santiago.lablibre.excepciones.PlazoExcedidoException;
import java.time.LocalDate;

public class KitElectronica extends PrestamoMaterial implements Asegurable {

    private static final double MULTA_DIA = 3000;
    private static final double MULTA_FALTANTE = 5000;
    private static final double SEGURO_FIJO = 2000;

    private int componentes;
    private int componentesFaltantes;

    public KitElectronica(String codigo, String nombre, String documento, LocalDate prestamo,
                          LocalDate limite, int componentes, int componentesFaltantes)
            throws DatoMaterialInvalidoException, PlazoExcedidoException, DevolucionInvalidaException {
        super(codigo, nombre, documento, prestamo, limite);
        setComponentes(componentes);
        setComponentesFaltantes(componentesFaltantes);
    }

    public void setComponentes(int componentes) throws DatoMaterialInvalidoException {
        if (componentes < 1 || componentes > 50) {
            throw new DatoMaterialInvalidoException("El kit debe tener entre 1 y 50 componentes.");
        }
        this.componentes = componentes;
    }

    public void setComponentesFaltantes(int faltantes) throws DevolucionInvalidaException {
        if (faltantes < 0 || faltantes > componentes) {
            throw new DevolucionInvalidaException("Los componentes faltantes (" + faltantes
                    + ") no pueden ser negativos ni mayores a los " + componentes + " del kit.");
        }
        this.componentesFaltantes = faltantes;
    }

    @Override
    public Integer getComponentes() {
        return componentes;
    }

    @Override
    public Integer getComponentesFaltantes() {
        return componentesFaltantes;
    }

    @Override
    public String getTipo() {
        return "KIT";
    }

    @Override
    public int getMaxDias() {
        return 7;
    }

    @Override
    public double calcularMultaBase() {
        return getDiasRetraso() * MULTA_DIA + componentesFaltantes * MULTA_FALTANTE;
    }

    @Override
    public double calcularSeguro() {
        return SEGURO_FIJO;
    }

    @Override
    public double getSeguro() {
        return calcularSeguro();
    }
}
