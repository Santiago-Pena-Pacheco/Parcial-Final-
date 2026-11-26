package com.github.santiago.lablibre.patron;

public class NormalPolitica implements PoliticaMultaStrategy {

    @Override
    public String getNombre() {
        return "Normal";
    }

    @Override
    public double calcularMultaFinal(double multaBase) {
        return multaBase;
    }

    @Override
    public String toString() {
        return getNombre();
    }
}
