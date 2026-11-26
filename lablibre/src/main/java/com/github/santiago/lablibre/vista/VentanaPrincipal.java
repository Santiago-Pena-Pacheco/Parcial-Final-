package com.github.santiago.lablibre.vista;

import com.github.santiago.lablibre.modelo.PrestamoMaterial;
import com.github.santiago.lablibre.patron.PoliticaMultaStrategy;
import com.github.santiago.lablibre.patron.PrestamoFactory;
import com.github.santiago.lablibre.persistencia.PrestamoDAO;
import com.github.santiago.lablibre.persistencia.PrestamoDAOJdbc;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/** La ventana solo muestra y captura datos; las reglas viven en el modelo. */
public class VentanaPrincipal extends JFrame {

    private final PrestamoDAO dao = new PrestamoDAOJdbc();
    private List<PrestamoMaterial> prestamos = new ArrayList<>();
    private Integer idSeleccionado = null;

    private final JComboBox<PoliticaMultaStrategy> cmbPolitica =
            new JComboBox<>(PoliticaMultaStrategy.disponibles().toArray(new PoliticaMultaStrategy[0]));

    private final DefaultTableModel modeloTabla = new DefaultTableModel(new String[]{
        "ID", "Tipo", "Código", "Material", "Documento", "Préstamo", "Límite", "Devolución",
        "Política", "Seguro", "Multa base", "Multa final"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modeloTabla);

    private final JComboBox<String> cmbTipo = new JComboBox<>(PrestamoFactory.TIPOS);
    private final JTextField txtCodigo = new JTextField();
    private final JTextField txtNombre = new JTextField();
    private final JTextField txtDocumento = new JTextField();
    private final JTextField txtPrestamo = new JTextField(LocalDate.now().toString());
    private final JTextField txtLimite = new JTextField();
    private final JTextField txtDevolucion = new JTextField();
    private final JTextField txtValor = new JTextField();
    private final JTextField txtComponentes = new JTextField();
    private final JTextField txtFaltantes = new JTextField();

    private final JTextField txtFechaConsulta = new JTextField(LocalDate.now().toString(), 10);
    private final DefaultTableModel modeloResultado = new DefaultTableModel();
    private final JTable tablaResultado = new JTable(modeloResultado);

    private final JLabel lblMensaje = new JLabel(" ");

    public VentanaPrincipal() {
        super("LabLibre - Préstamos de laboratorio");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 760);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(6, 6));

        add(panelPolitica(), BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(panelInferior(), BorderLayout.SOUTH);

        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarSeleccion();
            }
        });
        cmbTipo.addActionListener(e -> habilitarCampos());
        habilitarCampos();
        refrescar();
    }

    // ----- Construcción de la interfaz -----

    private JPanel panelPolitica() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.add(new JLabel("Política de multa activa:"));
        p.add(cmbPolitica);
        p.add(new JLabel("(se aplica a las devoluciones que se guarden desde ahora)"));
        return p;
    }

    private JPanel panelInferior() {
        JPanel sur = new JPanel();
        sur.setLayout(new BoxLayout(sur, BoxLayout.Y_AXIS));

        JPanel form = new JPanel(new GridLayout(5, 4, 6, 4));
        form.setBorder(BorderFactory.createTitledBorder("Préstamo (fechas AAAA-MM-DD)"));
        form.add(new JLabel("Tipo"));
        form.add(cmbTipo);
        form.add(new JLabel("Código material"));
        form.add(txtCodigo);
        form.add(new JLabel("Nombre material"));
        form.add(txtNombre);
        form.add(new JLabel("Documento usuario"));
        form.add(txtDocumento);
        form.add(new JLabel("Fecha préstamo"));
        form.add(txtPrestamo);
        form.add(new JLabel("Fecha límite"));
        form.add(txtLimite);
        form.add(new JLabel("Fecha devolución (opcional)"));
        form.add(txtDevolucion);
        form.add(new JLabel("Valor comercial (portátil)"));
        form.add(txtValor);
        form.add(new JLabel("Componentes (kit)"));
        form.add(txtComponentes);
        form.add(new JLabel("Componentes faltantes (kit)"));
        form.add(txtFaltantes);
        sur.add(form);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botones.add(boton("Guardar nuevo", e -> guardarNuevo()));
        botones.add(boton("Guardar cambios", e -> guardarCambios()));
        botones.add(boton("Eliminar", e -> eliminar()));
        botones.add(boton("Limpiar", e -> limpiar()));
        sur.add(botones);

        JPanel consultas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        consultas.setBorder(BorderFactory.createTitledBorder("Consultas de negocio"));
        consultas.add(new JLabel("Fecha:"));
        consultas.add(txtFechaConsulta);
        consultas.add(boton("Vencidos sin devolver", e -> consultarVencidos()));
        consultas.add(boton("Multas por tipo", e -> consultarMultas()));
        sur.add(consultas);

        JScrollPane scrollResultado = new JScrollPane(tablaResultado);
        scrollResultado.setPreferredSize(new java.awt.Dimension(900, 110));
        sur.add(scrollResultado);

        lblMensaje.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        sur.add(lblMensaje);
        return sur;
    }

    private JButton boton(String texto, java.awt.event.ActionListener accion) {
        JButton b = new JButton(texto);
        b.addActionListener(accion);
        return b;
    }

    // ----- Acciones -----

    private void guardarNuevo() {
        try {
            PrestamoMaterial p = construir();
            dao.insertar(p);
            refrescar();
            limpiar();
            ok("Préstamo guardado: " + p.getCodigoMaterial());
        } catch (Exception ex) {
            error(ex);
        }
    }

    private void guardarCambios() {
        if (idSeleccionado == null) {
            error("Seleccione un registro de la tabla para editarlo.");
            return;
        }
        try {
            PrestamoMaterial p = construir();
            p.setId(idSeleccionado);
            dao.actualizar(p);
            refrescar();
            limpiar();
            ok("Cambios guardados.");
        } catch (Exception ex) {
            error(ex);
        }
    }

    private void eliminar() {
        if (idSeleccionado == null) {
            error("Seleccione un registro de la tabla para eliminarlo.");
            return;
        }
        int r = JOptionPane.showConfirmDialog(this, "¿Eliminar el préstamo seleccionado?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
        if (r != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            dao.eliminar(idSeleccionado);
            refrescar();
            limpiar();
            ok("Préstamo eliminado.");
        } catch (Exception ex) {
            error(ex);
        }
    }

    private void consultarVencidos() {
        try {
            LocalDate corte = LocalDate.parse(txtFechaConsulta.getText().trim());
            List<PrestamoMaterial> lista = dao.vencidosA(corte);
            modeloResultado.setDataVector(new Object[0][0],
                    new String[]{"Código", "Material", "Tipo", "Documento", "Fecha límite", "Días de retraso"});
            for (PrestamoMaterial p : lista) {
                modeloResultado.addRow(new Object[]{p.getCodigoMaterial(), p.getNombreMaterial(),
                    p.getTipo(), p.getDocumentoUsuario(), p.getFechaLimite(), p.diasRetrasoA(corte)});
            }
            ok(lista.size() + " préstamo(s) vencido(s) sin devolver a " + corte + ".");
        } catch (Exception ex) {
            error(ex);
        }
    }

    private void consultarMultas() {
        try {
            Map<String, Double> totales = dao.multasPorTipo();
            modeloResultado.setDataVector(new Object[0][0], new String[]{"Tipo de material", "Total multas"});
            for (Map.Entry<String, Double> e : totales.entrySet()) {
                modeloResultado.addRow(new Object[]{e.getKey(), dinero(e.getValue())});
            }
            ok("Total de multas cobradas por tipo.");
        } catch (Exception ex) {
            error(ex);
        }
    }

    // ----- Tabla y formulario -----

    private void refrescar() {
        try {
            prestamos = dao.listar();
            modeloTabla.setRowCount(0);
            for (PrestamoMaterial p : prestamos) {
                modeloTabla.addRow(new Object[]{p.getId(), p.getTipo(), p.getCodigoMaterial(),
                    p.getNombreMaterial(), p.getDocumentoUsuario(), p.getFechaPrestamo(),
                    p.getFechaLimite(), p.getFechaDevolucion() == null ? "-" : p.getFechaDevolucion(),
                    p.getPoliticaNombre() == null ? "-" : p.getPoliticaNombre(),
                    dinero(p.getSeguro()), dinero(p.calcularMultaBase()),
                    p.getMultaFinalGuardada() == null ? "-" : dinero(p.getMultaFinalGuardada())});
            }
        } catch (SQLException ex) {
            error(ex);
        }
    }

    private void cargarSeleccion() {
        int fila = tabla.getSelectedRow();
        if (fila < 0 || fila >= prestamos.size()) {
            return;
        }
        PrestamoMaterial p = prestamos.get(fila);
        idSeleccionado = p.getId();
        cmbTipo.setSelectedItem(p.getTipo());
        txtCodigo.setText(p.getCodigoMaterial());
        txtNombre.setText(p.getNombreMaterial());
        txtDocumento.setText(p.getDocumentoUsuario());
        txtPrestamo.setText(p.getFechaPrestamo().toString());
        txtLimite.setText(p.getFechaLimite().toString());
        txtDevolucion.setText(p.getFechaDevolucion() == null ? "" : p.getFechaDevolucion().toString());
        txtValor.setText(p.getValorComercial() == null ? "" : String.valueOf(p.getValorComercial().longValue()));
        txtComponentes.setText(p.getComponentes() == null ? "" : p.getComponentes().toString());
        txtFaltantes.setText(p.getComponentesFaltantes() == null ? "" : p.getComponentesFaltantes().toString());
    }

    private void limpiar() {
        idSeleccionado = null;
        tabla.clearSelection();
        for (JTextField t : new JTextField[]{txtCodigo, txtNombre, txtDocumento, txtLimite,
            txtDevolucion, txtValor, txtComponentes, txtFaltantes}) {
            t.setText("");
        }
        txtPrestamo.setText(LocalDate.now().toString());
    }

    private void habilitarCampos() {
        String tipo = (String) cmbTipo.getSelectedItem();
        boolean portatil = "PORTATIL".equals(tipo);
        boolean kit = "KIT".equals(tipo);
        txtValor.setEnabled(portatil);
        txtComponentes.setEnabled(kit);
        txtFaltantes.setEnabled(kit);
    }

    private PrestamoMaterial construir() throws Exception {
        LocalDate devolucion = txtDevolucion.getText().isBlank() ? null : fecha(txtDevolucion);
        Double valor = txtValor.isEnabled() ? Double.valueOf(txtValor.getText().trim()) : null;
        Integer componentes = txtComponentes.isEnabled() ? Integer.valueOf(txtComponentes.getText().trim()) : null;
        Integer faltantes = txtFaltantes.isEnabled() && !txtFaltantes.getText().isBlank()
                ? Integer.valueOf(txtFaltantes.getText().trim()) : null;

        PrestamoMaterial p = PrestamoFactory.crear((String) cmbTipo.getSelectedItem(),
                txtCodigo.getText(), txtNombre.getText(), txtDocumento.getText(),
                fecha(txtPrestamo), fecha(txtLimite), valor, componentes, faltantes);
        if (devolucion != null) {
            p.registrarDevolucion(devolucion, (PoliticaMultaStrategy) cmbPolitica.getSelectedItem());
        }
        return p;
    }

    private LocalDate fecha(JTextField campo) {
        return LocalDate.parse(campo.getText().trim());
    }

    // ----- Mensajes -----

    private String dinero(double valor) {
        return String.format(new Locale("es", "CO"), "$%,.0f", valor);
    }

    private void ok(String mensaje) {
        lblMensaje.setForeground(new Color(0, 120, 0));
        lblMensaje.setText(mensaje);
    }

    private void error(String mensaje) {
        lblMensaje.setForeground(Color.RED);
        lblMensaje.setText(mensaje);
    }

    private void error(Exception ex) {
        if (ex instanceof DateTimeParseException) {
            error("Fecha inválida: use el formato AAAA-MM-DD.");
        } else if (ex instanceof NumberFormatException) {
            error("Número inválido en valor comercial, componentes o faltantes.");
        } else if (ex instanceof SQLException) {
            error("Error de base de datos: " + ex.getMessage());
        } else {
            error(ex.getMessage());
        }
    }
}
