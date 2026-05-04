package p_integrador.vista.admin;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.util.List;
import p_integrador.dao.DocumentoDAO;
import p_integrador.dao.UsuarioDAO;
import p_integrador.modelo.Documento;
import p_integrador.modelo.Usuario;

/**
 * Formulario administrativo para la gestión y auditoría de documentación.
 * Permite al administrador revisar archivos subidos por estudiantes, 
 * validar su contenido y actualizar su estado administrativo (Aprobado/Rechazado).
 */
public class DocumentacionAdminForm extends javax.swing.JFrame {

    // Paleta de colores institucional UDI
    private final Color AZUL_UDI = new Color(0, 51, 102);
    private final Color FONDO_CLARO = new Color(219, 240, 255);
    private final Color VERDE_EXITO = new Color(40, 167, 69);
    private final Color ROJO_PELIGRO = new Color(220, 53, 69);
    private final Color BLANCO = Color.WHITE;

    /**
     * Constructor del formulario. Configura la arquitectura de la ventana,
     * inicializa el sidebar de navegación y carga el repositorio de documentos.
     */
    public DocumentacionAdminForm() {
        initComponents();
        configurarEstetica();
        cargarDocumentos();
        
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1220, 675);
        setLocationRelativeTo(null);
    }

    /**
     * Establece la disposición de los componentes mediante Layout Managers.
     * Organiza la tabla central y el panel de control inferior de forma responsiva.
     */
    private void configurarEstetica() {
        getContentPane().setBackground(FONDO_CLARO);
        getContentPane().setLayout(new BorderLayout());

        // Sidebar lateral
        getContentPane().add(new panelMenu(), BorderLayout.WEST);

        // Contenedor principal de trabajo
        JPanel pnlTrabajo = new JPanel(new BorderLayout(20, 20));
        pnlTrabajo.setOpaque(false);
        pnlTrabajo.setBorder(new EmptyBorder(30, 30, 30, 30));

        // Cabecera
        JLabel lblTitulo = new JLabel("CONTROL DE DOCUMENTACIÓN INSTITUCIONAL");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitulo.setForeground(AZUL_UDI);
        pnlTrabajo.add(lblTitulo, BorderLayout.NORTH);

        // Tabla de documentos
        jScrollPane1.setViewportView(jTable1);
        jTable1.setRowHeight(30);
        pnlTrabajo.add(jScrollPane1, BorderLayout.CENTER);

        // Panel de acciones (Sur)
        JPanel pnlSur = new JPanel(new BorderLayout());
        pnlSur.setOpaque(false);

        JPanel pnlBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        pnlBotones.setOpaque(false);

        pnlBotones.add(estilizarBoton(btnAprobar, VERDE_EXITO, BLANCO));
        pnlBotones.add(estilizarBoton(btnRechazar, ROJO_PELIGRO, BLANCO));
        pnlBotones.add(estilizarBoton(btnVerArchivo, BLANCO, AZUL_UDI));

        pnlSur.add(pnlBotones, BorderLayout.WEST);
        pnlSur.add(lblMensaje, BorderLayout.SOUTH);
        lblMensaje.setBorder(new EmptyBorder(5, 15, 0, 0));

        pnlTrabajo.add(pnlSur, BorderLayout.SOUTH);
        getContentPane().add(pnlTrabajo, BorderLayout.CENTER);
    }

    /**
     * Aplica estilos visuales estandarizados a los botones de la interfaz.
     */
    private JButton estilizarBoton(JButton btn, Color fondo, Color texto) {
        btn.setPreferredSize(new Dimension(150, 35));
        btn.setBackground(fondo);
        btn.setForeground(texto);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        if (fondo.equals(BLANCO)) btn.setBorder(BorderFactory.createLineBorder(AZUL_UDI));
        else btn.setBorder(null);
        return btn;
    }

    /**
     * Actualiza el estado de un documento seleccionado en la base de datos.
     * 
     * @param estado Nuevo estado administrativo del documento (APROBADO/RECHAZADO).
     */
    private void cambiarEstado(String estado) {
        int fila = jTable1.getSelectedRow();
        if (fila == -1) { 
            lblMensaje.setText("⚠️ Selecciona un documento de la lista."); 
            return; 
        }
        
        String idDoc = jTable1.getValueAt(fila, 0).toString();
        if (new DocumentoDAO().actualizarEstado(idDoc, estado)) {
            lblMensaje.setText("✅ Documento " + estado.toLowerCase() + " correctamente.");
            cargarDocumentos();
        } else {
            lblMensaje.setText("❌ Error al procesar la solicitud en el servidor.");
        }
    }

    /**
     * Intenta abrir el archivo físico asociado al registro seleccionado
     * utilizando el visor predeterminado del sistema operativo.
     */
    private void verArchivo() {
        int fila = jTable1.getSelectedRow();
        if (fila == -1) { 
            lblMensaje.setText("⚠️ Selecciona un registro para visualizar."); 
            return; 
        }
        
        String ruta = jTable1.getValueAt(fila, 2).toString();
        try {
            Desktop.getDesktop().open(new java.io.File(ruta));
        } catch (Exception e) {
            lblMensaje.setText("❌ Error: No se pudo localizar o abrir el archivo físico.");
        }
    }

    /**
     * Consulta el {@link DocumentoDAO} para refrescar la tabla de registros.
     * Cruza información con {@link UsuarioDAO} para mostrar nombres legibles.
     */
    private void cargarDocumentos() {
        List<Documento> lista = new DocumentoDAO().listarTodos();
        UsuarioDAO uDAO = new UsuarioDAO();

        String[] columnas = {"ID", "Estudiante", "Ruta de Acceso", "Tipo", "Fecha Subida", "Estado"};
        DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        for (Documento d : lista) {
            Usuario u = uDAO.buscarPorId(d.getIdEstudiante());
            String nombre = u != null ? u.getNombre1() + " " + u.getApellido1() : "ID: " + d.getIdEstudiante();
            modelo.addRow(new Object[]{
                d.getIdDocumento(), nombre, d.getRutaArchivo(),
                d.getTipoDocumento(), d.getFechaSubida(), d.getEstado()
            });
        }
        jTable1.setModel(modelo);
        jTable1.getTableHeader().setReorderingAllowed(false);
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {
        jScrollPane1 = new JScrollPane();
        jTable1 = new JTable();
        btnAprobar = new JButton("APROBAR");
        btnRechazar = new JButton("RECHAZAR");
        btnVerArchivo = new JButton("VER ARCHIVO");
        lblMensaje = new JLabel(" ");

        btnAprobar.addActionListener(e -> cambiarEstado("APROBADO"));
        btnRechazar.addActionListener(e -> cambiarEstado("RECHAZADO"));
        btnVerArchivo.addActionListener(e -> verArchivo());
    }

    public static void main(String args[]) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception e) {}
        java.awt.EventQueue.invokeLater(() -> new DocumentacionAdminForm().setVisible(true));
    }

    private JScrollPane jScrollPane1;
    private JTable jTable1;
    private JLabel lblMensaje;
    private JButton btnAprobar, btnRechazar, btnVerArchivo;
}