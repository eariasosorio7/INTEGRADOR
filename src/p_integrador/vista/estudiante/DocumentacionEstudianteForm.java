package p_integrador.vista.estudiante;

import java.awt.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Date;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import p_integrador.dao.DocumentoDAO;
import p_integrador.modelo.Documento;
import p_integrador.modelo.SesionActiva;

/**
 * Interfaz de gestión documental para el perfil Estudiante.
 * Permite la carga de requisitos legales (Cédula, EPS, ARL, etc.) mediante 
 * un selector de archivos y gestiona la persistencia física en el servidor.
 */
public class DocumentacionEstudianteForm extends javax.swing.JFrame {

    private File archivoSeleccionado;
    private static final String[] TIPOS_DOCUMENTO = {
        "Cédula", "Carné Estudiantil", "EPS", "ARL", "Hoja de Vida"
    };

    // Colores institucionales UDI
    private final Color AZUL_UDI = new Color(0, 51, 102);
    private final Color FONDO_CLARO = new Color(219, 240, 255);
    private final Color BLANCO = Color.WHITE;

    /**
     * Constructor de la interfaz. Configura el diseño responsivo y 
     * sincroniza la tabla con los documentos previamente cargados.
     */
    public DocumentacionEstudianteForm() {
        initComponents();
        configurarEstetica();
        cargarDocumentos();
        
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1220, 675);
        setLocationRelativeTo(null);
    }

    /**
     * Establece la arquitectura visual del formulario.
     * Implementa un panel de carga superior tipo "Upload Zone" y una tabla 
     * de seguimiento de estados en la zona inferior.
     */
    private void configurarEstetica() {
        getContentPane().setBackground(FONDO_CLARO);
        getContentPane().setLayout(new BorderLayout());

        // Sidebar lateral
        getContentPane().add(new p_integrador.vista.estudiante.panelMenuEstudiante(), BorderLayout.WEST);

        // Contenedor principal
        JPanel pnlMain = new JPanel(new BorderLayout(20, 20));
        pnlMain.setOpaque(false);
        pnlMain.setBorder(new EmptyBorder(30, 30, 30, 30));

        // Cabecera y Zona de Carga
        JPanel pnlNorte = new JPanel(new BorderLayout(0, 15));
        pnlNorte.setOpaque(false);

        JLabel lblTitulo = new JLabel("MI DOCUMENTACIÓN Y REQUISITOS");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitulo.setForeground(AZUL_UDI);
        pnlNorte.add(lblTitulo, BorderLayout.NORTH);

        // Tarjeta de Carga
        JPanel pnlUpload = new JPanel(new GridBagLayout());
        pnlUpload.setBackground(BLANCO);
        pnlUpload.setBorder(new LineBorder(new Color(200, 210, 225), 1));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 15, 10, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        pnlUpload.add(new JLabel("Categoría del Documento:"), gbc);
        
        gbc.gridx = 1; cmbTipo.setPreferredSize(new Dimension(200, 30));
        pnlUpload.add(cmbTipo, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        pnlUpload.add(btnSeleccionar, gbc);

        gbc.gridx = 1; lblArchivoSeleccionado.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        pnlUpload.add(lblArchivoSeleccionado, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2; gbc.insets = new Insets(20, 15, 10, 15);
        btnSubir.setBackground(AZUL_UDI);
        btnSubir.setForeground(BLANCO);
        btnSubir.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnSubir.setPreferredSize(new Dimension(0, 40));
        pnlUpload.add(btnSubir, gbc);

        pnlNorte.add(pnlUpload, BorderLayout.CENTER);
        pnlMain.add(pnlNorte, BorderLayout.NORTH);

        // Centro: Tabla de Seguimiento
        jScrollPane1.setViewportView(jTable1);
        jTable1.setRowHeight(30);
        pnlMain.add(jScrollPane1, BorderLayout.CENTER);

        // Footer: Feedback
        lblMensaje.setFont(new Font("Segoe UI", Font.BOLD, 12));
        pnlMain.add(lblMensaje, BorderLayout.SOUTH);

        getContentPane().add(pnlMain, BorderLayout.CENTER);
    }

    /**
     * Invoca un selector de archivos filtrado por extensiones permitidas.
     * Actualiza la referencia del archivo en memoria para su posterior carga.
     */
    private void seleccionarArchivo() {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter("Documentos (PDF, PNG, JPG)", "pdf", "png", "jpg", "jpeg"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            archivoSeleccionado = fc.getSelectedFile();
            lblArchivoSeleccionado.setText("📂 " + archivoSeleccionado.getName());
            lblArchivoSeleccionado.setForeground(new Color(0, 102, 204));
        }
    }

    /**
     * Procesa la subida del documento.
     * Realiza la copia física del archivo a la carpeta del servidor y registra 
     * la metainformación en la base de datos mediante el {@link DocumentoDAO}.
     */
    private void subirDocumento() {
        if (archivoSeleccionado == null) {
            lblMensaje.setText("⚠️ Debe seleccionar un archivo de su equipo.");
            lblMensaje.setForeground(Color.RED);
            return;
        }

        long idEst = SesionActiva.getUsuario().getIdUsuario();
        String tipo = cmbTipo.getSelectedItem().toString();
        String idDoc = idEst + "_" + tipo.replace(" ", "_");

        // Gestión de directorio y copia física
        File dir = new File("documentos/");
        if (!dir.exists()) dir.mkdirs();
        
        File destino = new File("documentos/" + idDoc + "_" + archivoSeleccionado.getName());
        
        try {
            Files.copy(archivoSeleccionado.toPath(), destino.toPath(), StandardCopyOption.REPLACE_EXISTING);
            
            Documento d = new Documento(
                idDoc, idEst, tipo, destino.getAbsolutePath(), new Date(), "PENDIENTE"
            );

            if (new DocumentoDAO().crear(d)) {
                lblMensaje.setText("✅ Documento cargado exitosamente. Pendiente de revisión.");
                lblMensaje.setForeground(new Color(0, 150, 0));
                archivoSeleccionado = null;
                lblArchivoSeleccionado.setText("Ningún archivo seleccionado");
                cargarDocumentos();
            }
        } catch (Exception e) {
            lblMensaje.setText("❌ Error crítico en el sistema de archivos: " + e.getMessage());
        }
    }

    /**
     * Sincroniza la tabla de la interfaz con los registros del estudiante.
     */
    private void cargarDocumentos() {
        long idEst = SesionActiva.getUsuario().getIdUsuario();
        List<Documento> lista = new DocumentoDAO().listarPorEstudiante(idEst);

        String[] columnas = {"ID Registro", "Categoría", "Nombre de Archivo", "Fecha de Carga", "Estado"};
        DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        for (Documento d : lista) {
            modelo.addRow(new Object[]{
                d.getIdDocumento(),
                d.getTipoDocumento(),
                new File(d.getRutaArchivo()).getName(),
                d.getFechaSubida(),
                d.getEstado()
            });
        }
        jTable1.setModel(modelo);
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {
        cmbTipo = new JComboBox<>(TIPOS_DOCUMENTO);
        lblArchivoSeleccionado = new JLabel("Ningún archivo seleccionado");
        btnSeleccionar = new JButton("SELECCIONAR ARCHIVO");
        btnSubir = new JButton("SUBIR AL SISTEMA");
        jScrollPane1 = new JScrollPane();
        jTable1 = new JTable();
        lblMensaje = new JLabel(" ");

        btnSeleccionar.addActionListener(e -> seleccionarArchivo());
        btnSubir.addActionListener(e -> subirDocumento());
    }

    public static void main(String args[]) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception e) {}
        java.awt.EventQueue.invokeLater(() -> new DocumentacionEstudianteForm().setVisible(true));
    }

    private JComboBox<String> cmbTipo;
    private JLabel lblArchivoSeleccionado, lblMensaje;
    private JButton btnSeleccionar, btnSubir;
    private JScrollPane jScrollPane1;
    private JTable jTable1;
}