package com.github.santiago.lablibre.patron;

import java.util.List;

public interface PoliticaMultaStrategy {

    String getNombre();

    double calcularMultaFinal(double multaBase);

    static List<PoliticaMultaStrategy> disponibles() {
        return List.of(new NormalPolitica(), new DocentePolitica(), new SemanaExamenesPolitica());
    }
}
