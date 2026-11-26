package com.github.santiago.lablibre.modelo;

import com.github.santiago.lablibre.excepciones.DatoMaterialInvalidoException;
import com.github.santiago.lablibre.excepciones.DevolucionInvalidaException;
import com.github.santiago.lablibre.excepciones.PlazoExcedidoException;
import com.github.santiago.lablibre.patron.PoliticaMultaStrategy;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public abstract class PrestamoMaterial {

    private Integer id;
    private String codigoMaterial;
    private String nombreMaterial;
    private String documentoUsuario;
    private LocalDate fechaPrestamo;
    private LocalDate fechaLimite;
    private LocalDate fechaDevolucion;
    private String politicaNombre;
    private Double multaFinalGuardada;

    protected PrestamoMaterial(String codigo, String nombre, String documento,
                               LocalDate prestamo, LocalDate limite)
            throws DatoMaterialInvalidoException, PlazoExcedidoException {
        setCodigoMaterial(codigo);
        setNombreMaterial(nombre);
        setDocumentoUsuario(documento);
        setFechaPrestamo(prestamo);
        setFechaLimite(limite);
    }

    // ----- Comportamiento propio de cada tipo (polimorfismo) -----

    public abstract String getTipo();

    public abstract int getMaxDias();

    public abstract double calcularMultaBase();

    /** Seguro cobrado al prestar. Solo los tipos Asegurable lo sobrescriben. */
    public double getSeguro() {
        return 0;
    }

    /** Datos propios de cada tipo, para persistirlos sin preguntar por la clase. */
    public Double getValorComercial() {
        return null;
    }

    public Integer getComponentes() {
        return null;
    }

    public Integer getComponentesFaltantes() {
        return null;
    }

    // ----- Lógica común -----

    public long diasRetrasoA(LocalDate corte) {
        return Math.max(0, ChronoUnit.DAYS.between(fechaLimite, corte));
    }

    public long getDiasRetraso() {
        return fechaDevolucion == null ? 0 : diasRetrasoA(fechaDevolucion);
    }

    /** Registra la devolución y fija la multa final con la política indicada. */
    public void registrarDevolucion(LocalDate fecha, PoliticaMultaStrategy politica)
            throws DevolucionInvalidaException {
        if (fecha == null || fecha.isBefore(fechaPrestamo)) {
            throw new DevolucionInvalidaException(
                    "La fecha de devolución no puede ser anterior a la de préstamo.");
        }
        this.fechaDevolucion = fecha;
        this.politicaNombre = politica.getNombre();
        this.multaFinalGuardada = politica.calcularMultaFinal(calcularMultaBase());
    }

    /** Restaura el cobro leído de la base de datos sin recalcular la multa final. */
    public void restaurarCobro(LocalDate devolucion, String politica, Double multaFinal)
            throws DevolucionInvalidaException {
        if (devolucion != null && devolucion.isBefore(fechaPrestamo)) {
            throw new DevolucionInvalidaException("Devolución anterior al préstamo.");
        }
        this.fechaDevolucion = devolucion;
        this.politicaNombre = politica;
        this.multaFinalGuardada = multaFinal;
    }

    // ----- Getters y setters validados -----

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getCodigoMaterial() {
        return codigoMaterial;
    }

    public void setCodigoMaterial(String codigo) throws DatoMaterialInvalidoException {
        this.codigoMaterial = noVacio(codigo, "El código del material es obligatorio.").toUpperCase();
    }

    public String getNombreMaterial() {
        return nombreMaterial;
    }

    public void setNombreMaterial(String nombre) throws DatoMaterialInvalidoException {
        this.nombreMaterial = noVacio(nombre, "El nombre del material es obligatorio.");
    }

    public String getDocumentoUsuario() {
        return documentoUsuario;
    }

    public void setDocumentoUsuario(String documento) throws DatoMaterialInvalidoException {
        this.documentoUsuario = noVacio(documento, "El documento del usuario es obligatorio.");
    }

    public LocalDate getFechaPrestamo() {
        return fechaPrestamo;
    }

    public void setFechaPrestamo(LocalDate fecha) throws DatoMaterialInvalidoException {
        if (fecha == null) {
            throw new DatoMaterialInvalidoException("La fecha de préstamo es obligatoria.");
        }
        this.fechaPrestamo = fecha;
    }

    public LocalDate getFechaLimite() {
        return fechaLimite;
    }

    public void setFechaLimite(LocalDate limite) throws PlazoExcedidoException {
        if (limite == null || limite.isBefore(fechaPrestamo)) {
            throw new PlazoExcedidoException(
                    "La fecha límite no puede ser anterior a la fecha de préstamo.");
        }
        long dias = ChronoUnit.DAYS.between(fechaPrestamo, limite);
        if (dias > getMaxDias()) {
            throw new PlazoExcedidoException("El plazo de " + dias + " días supera el máximo de "
                    + getMaxDias() + " días para " + getTipo() + ".");
        }
        this.fechaLimite = limite;
    }

    public LocalDate getFechaDevolucion() {
        return fechaDevolucion;
    }

    public String getPoliticaNombre() {
        return politicaNombre;
    }

    public Double getMultaFinalGuardada() {
        return multaFinalGuardada;
    }

    protected static String noVacio(String texto, String mensaje) throws DatoMaterialInvalidoException {
        if (texto == null || texto.isBlank()) {
            throw new DatoMaterialInvalidoException(mensaje);
        }
        return texto.trim();
    }
}
