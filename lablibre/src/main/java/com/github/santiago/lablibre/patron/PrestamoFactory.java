package com.github.santiago.lablibre.patron;

import com.github.santiago.lablibre.excepciones.DatoMaterialInvalidoException;
import com.github.santiago.lablibre.excepciones.DevolucionInvalidaException;
import com.github.santiago.lablibre.excepciones.PlazoExcedidoException;
import com.github.santiago.lablibre.modelo.KitElectronica;
import com.github.santiago.lablibre.modelo.Libro;
import com.github.santiago.lablibre.modelo.Portatil;
import com.github.santiago.lablibre.modelo.PrestamoMaterial;
import java.time.LocalDate;

/** Única clase que hace new de los tipos de préstamo (ventana y DAO la usan). */
public final class PrestamoFactory {

    public static final String[] TIPOS = {"LIBRO", "PORTATIL", "KIT"};

    private PrestamoFactory() {
    }

    public static PrestamoMaterial crear(String tipo, String codigo, String nombre, String documento,
                                         LocalDate prestamo, LocalDate limite, Double valorComercial,
                                         Integer componentes, Integer faltantes)
            throws DatoMaterialInvalidoException, PlazoExcedidoException, DevolucionInvalidaException {
        return switch (tipo) {
            case "LIBRO" -> new Libro(codigo, nombre, documento, prestamo, limite);
            case "PORTATIL" -> new Portatil(codigo, nombre, documento, prestamo, limite,
                    requerido(valorComercial, "El valor comercial es obligatorio."));
            case "KIT" -> new KitElectronica(codigo, nombre, documento, prestamo, limite,
                    requerido(componentes, "El número de componentes es obligatorio."),
                    faltantes == null ? 0 : faltantes);
            default -> throw new DatoMaterialInvalidoException("Tipo de material desconocido: " + tipo);
        };
    }

    private static <T> T requerido(T valor, String mensaje) throws DatoMaterialInvalidoException {
        if (valor == null) {
            throw new DatoMaterialInvalidoException(mensaje);
        }
        return valor;
    }
}
