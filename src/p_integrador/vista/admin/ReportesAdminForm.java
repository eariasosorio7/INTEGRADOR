package p_integrador.vista.admin;

import java.awt.*;
import java.io.File;
import javax.swing.*;
import javax.swing.border.*;
import java.util.ArrayList;
import java.util.List;
import p_integrador.dao.BitacoraDAO;
import p_integrador.dao.UsuarioDAO;
import p_integrador.dao.VisitaDAO;
import p_integrador.modelo.Bitacora;
import p_integrador.modelo.Usuario;
import p_integrador.servicio.ReporteService;

/**
 * Interfaz administrativa para la generación de reportes en formato PDF.
 * Permite filtrar la información por bitácora y estudiante, delegando la 
 * construcción del documento al {@link ReporteService}.
 */
public class ReportesAdminForm extends javax.swing.JFrame {

    private List<Bitacora> bitacoras = new ArrayList<>();
    private List<Usuario> estudiantes = new ArrayList<>();
    
    // Paleta de colores institucional UDI
    private final Color AZUL_UDI = new Color(0, 51, 102);
    private final Color FONDO_CLARO = new Color(219, 240, 255);
    private final Color BLANCO = Color.WHITE;

    /**
     * Constructor del formulario. Configura la arquitectura visual responsiva
     * e inicializa la carga de datos desde el repositorio de bitácoras.
     */
    public ReportesAdminForm() {
        initComponents();
        configurarEstetica();
        cargarBitacoras();
        
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1220, 675);
        setLocationRelativeTo(null);
    }

    /**
     * Establece la disposición de los componentes mediante Layout Managers.
     * Utiliza una tarjeta central para agrupar los filtros de exportación.
     */
    private void configurarEstetica() {
        getContentPane().setBackground(FONDO_CLARO);
        getContentPane().setLayout(new BorderLayout());

        // Sidebar lateral
        getContentPane().add(new panelMenu(), BorderLayout.WEST);

        // Panel principal de trabajo
        JPanel pnlTrabajo = new JPanel(new GridBagLayout());
        pnlTrabajo.setOpaque(false);
        pnlTrabajo.setBorder(new EmptyBorder(30, 30, 30, 30));

        // Tarjeta de filtros
        JPanel pnlFiltros = new JPanel(new GridBagLayout());
        pnlFiltros.setBackground(BLANCO);
        pnlFiltros.setBorder(new CompoundBorder(
            new LineBorder(new Color(200, 210, 225), 1),
            new EmptyBorder(40, 40, 40, 40)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridx = 0;

        // Título interno
        JLabel lblTitulo = new JLabel("GENERACIÓN DE REPORTES PDF");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitulo.setForeground(AZUL_UDI);
        gbc.gridy = 0; gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 10, 30, 10);
        pnlFiltros.add(lblTitulo, gbc);

        // Campos de selección
        gbc.gridwidth = 1; gbc.insets = new Insets(10, 10, 10, 10);
        
        gbc.gridy = 1; pnlFiltros.add(new JLabel("Seleccione Bitácora:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        cmbBitacora.setPreferredSize(new Dimension(400, 35));
        pnlFiltros.add(cmbBitacora, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.0;
        pnlFiltros.add(new JLabel("Seleccione Estudiante:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        cmbEstudiante.setPreferredSize(new Dimension(400, 35));
        pnlFiltros.add(cmbEstudiante, gbc);

        // Botón de acción
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        gbc.insets = new Insets(40, 10, 10, 10);
        btnExportar.setBackground(AZUL_UDI);
        btnExportar.setForeground(BLANCO);
        btnExportar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnExportar.setPreferredSize(new Dimension(0, 45));
        btnExportar.setFocusPainted(false);
        pnlFiltros.add(btnExportar, gbc);

        // Mensajes
        gbc.gridy = 4; gbc.insets = new Insets(20, 10, 0, 10);
        lblMensaje.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        pnlFiltros.add(lblMensaje, gbc);

        pnlTrabajo.add(pnlFiltros);
        getContentPane().add(pnlTrabajo, BorderLayout.CENTER);
    }

    /**
     * Consulta el {@link BitacoraDAO} para listar todas las bitácoras activas
     * y poblar el selector principal.
     */
    private void cargarBitacoras() {
        bitacoras = new BitacoraDAO().listarTodas();
        cmbBitacora.removeAllItems();
        for (Bitacora b : bitacoras) {
            cmbBitacora.addItem(b.getIdBitacora() + " [" + b.getCodigo() + "] - " + b.getIdPractica());
        }
    }

    /**
     * Filtra los estudiantes vinculados a la bitácora seleccionada.
     * Actualiza el selector de estudiantes basado en la relación de visitas.
     */
    private void cargarEstudiantes() {
        int idx = cmbBitacora.getSelectedIndex();
        if (idx < 0) return;
        
        Bitacora b = bitacoras.get(idx);
        List<String> ids = new VisitaDAO().listarEstudiantesDebitacora(b.getIdBitacora());
        UsuarioDAO uDAO = new UsuarioDAO();

        estudiantes.clear();
        cmbEstudiante.removeAllItems();
        cmbEstudiante.addItem("-- Todos los estudiantes --");

        for (String idEst : ids) {
            try {
                Usuario u = uDAO.buscarPorId(Long.parseLong(idEst));
                if (u != null) {
                    estudiantes.add(u);
                    cmbEstudiante.addItem(u.getNombre1() + " " + u.getApellido1() + " - " + u.getIdUsuario());
                }
            } catch (Exception e) {
                // Registro de error silencioso para IDs malformados
            }
        }
    }

    /**
     * Ejecuta el proceso de exportación a PDF.
     * Utiliza el {@link ReporteService} para generar el archivo y el escritorio 
     * del sistema para abrirlo automáticamente.
     */
    private void exportar() {
        int idxBit = cmbBitacora.getSelectedIndex();
        if (idxBit < 0) { 
            lblMensaje.setText("⚠️ Por favor, seleccione una bitácora válida."); 
            return; 
        }

        Bitacora b = bitacoras.get(idxBit);
        int idxEst = cmbEstudiante.getSelectedIndex();
        Usuario estudiante = idxEst > 0 ? estudiantes.get(idxEst - 1) : null;

        lblMensaje.setText("⏳ Generando documento, por favor espere...");
        
        // Llamada al servicio de lógica de negocio para PDF
        String ruta = ReporteService.generarReporteBitacora(b, estudiante);

        if (ruta != null) {
            try {
                Desktop.getDesktop().open(new File(ruta));
                lblMensaje.setText("✅ PDF generado con éxito en: " + ruta);
            } catch (Exception ex) {
                lblMensaje.setText("❌ PDF generado, pero no se pudo abrir automáticamente.");
            }
        } else {
            lblMensaje.setText("❌ Error crítico: No se pudo construir el reporte PDF.");
        }
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {
        cmbBitacora = new JComboBox<>();
        cmbEstudiante = new JComboBox<>();
        btnExportar = new JButton("EXPORTAR DOCUMENTO PDF");
        lblMensaje = new JLabel(" ");

        cmbBitacora.addActionListener(e -> cargarEstudiantes());
        btnExportar.addActionListener(e -> exportar());
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
    }

    public static void main(String args[]) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception e) {}
        java.awt.EventQueue.invokeLater(() -> new ReportesAdminForm().setVisible(true));
    }

    private javax.swing.JComboBox<String> cmbBitacora;
    private javax.swing.JComboBox<String> cmbEstudiante;
    private javax.swing.JButton btnExportar;
    private javax.swing.JLabel lblMensaje;
}