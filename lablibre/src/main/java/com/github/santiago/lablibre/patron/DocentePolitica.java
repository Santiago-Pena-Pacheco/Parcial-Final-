package com.github.santiago.lablibre.patron;

public class DocentePolitica implements PoliticaMultaStrategy {

    @Override
    public String getNombre() {
        return "Docente";
    }

    @Override
    public double calcularMultaFinal(double multaBase) {
        return multaBase * 0.5;
    }

    @Override
    public String toString() {
        return getNombre();
    }
}
