package com.github.santiago.lablibre.patron;

public class SemanaExamenesPolitica implements PoliticaMultaStrategy {

    private static final double MAXIMO = 100000;

    @Override
    public String getNombre() {
        return "Semana de exámenes";
    }

    @Override
    public double calcularMultaFinal(double multaBase) {
        return Math.min(multaBase * 2, MAXIMO);
    }

    @Override
    public String toString() {
        return getNombre();
    }
}
