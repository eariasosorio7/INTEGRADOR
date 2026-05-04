package p_integrador.vista.estudiante;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.util.List;
import p_integrador.dao.BitacoraDAO;
import p_integrador.dao.VisitaDAO;
import p_integrador.modelo.Bitacora;
import p_integrador.modelo.SesionActiva;
import p_integrador.modelo.Visita;

/**
 * Formulario principal para que el Estudiante gestione sus bitácoras de práctica.
 * Permite la inscripción a nuevas bitácoras mediante códigos de acceso y la
 * visualización de los seguimientos ya vinculados.
 */
public class BitacorasEstudianteForm extends javax.swing.JFrame {

    // Paleta de colores institucional UDI
    private final Color AZUL_UDI = new Color(0, 51, 102);
    private final Color FONDO_CLARO = new Color(219, 240, 255);
    private final Color BLANCO = Color.WHITE;

    /**
     * Constructor del formulario. Configura la interfaz responsiva,
     * inicializa el sidebar del estudiante y carga sus registros actuales.
     */
    public BitacorasEstudianteForm() {
        initComponents();
        configurarEstetica();
        cargarBitacoras();
        
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1220, 675);
        setLocationRelativeTo(null);
    }

    /**
     * Establece la arquitectura visual del formulario.
     * Implementa un panel de búsqueda superior y una tabla central de registros
     * utilizando Layout Managers para evitar distorsiones.
     */
    private void configurarEstetica() {
        getContentPane().setBackground(FONDO_CLARO);
        getContentPane().setLayout(new BorderLayout());

        // Sidebar del Estudiante
        getContentPane().add(new p_integrador.vista.estudiante.panelMenuEstudiante(), BorderLayout.WEST);

        // Contenedor principal
        JPanel pnlMain = new JPanel(new BorderLayout(20, 20));
        pnlMain.setOpaque(false);
        pnlMain.setBorder(new EmptyBorder(30, 30, 30, 30));

        // Cabecera: Título y Panel de Unión
        JPanel pnlHeader = new JPanel(new BorderLayout(0, 20));
        pnlHeader.setOpaque(false);

        JLabel lblTitulo = new JLabel("MI SEGUIMIENTO DE PRÁCTICAS");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitulo.setForeground(AZUL_UDI);
        pnlHeader.add(lblTitulo, BorderLayout.NORTH);

        // Panel de ingreso de código
        JPanel pnlCodigo = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        pnlCodigo.setBackground(BLANCO);
        pnlCodigo.setBorder(new LineBorder(new Color(200, 210, 225), 1));
        
        JLabel lblCodigo = new JLabel("Ingresar Código de Acceso:");
        lblCodigo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        txtCodigo.setPreferredSize(new Dimension(180, 30));
        
        estilizarBoton(btnUnirse, AZUL_UDI, BLANCO);
        
        pnlCodigo.add(lblCodigo);
        pnlCodigo.add(txtCodigo);
        pnlCodigo.add(btnUnirse);
        pnlHeader.add(pnlCodigo, BorderLayout.CENTER);

        pnlMain.add(pnlHeader, BorderLayout.NORTH);

        // Centro: Tabla de Bitácoras
        jScrollPane1.setViewportView(jTable1);
        jTable1.setRowHeight(30);
        pnlMain.add(jScrollPane1, BorderLayout.CENTER);

        // Footer: Acciones y Mensajes
        JPanel pnlFooter = new JPanel(new BorderLayout());
        pnlFooter.setOpaque(false);

        estilizarBoton(btnVerVisitas, BLANCO, AZUL_UDI);
        btnVerVisitas.setBorder(new LineBorder(AZUL_UDI, 1));
        
        pnlFooter.add(btnVerVisitas, BorderLayout.WEST);
        pnlFooter.add(lblMensaje, BorderLayout.CENTER);
        lblMensaje.setBorder(new EmptyBorder(0, 20, 0, 0));

        pnlMain.add(pnlFooter, BorderLayout.SOUTH);
        getContentPane().add(pnlMain, BorderLayout.CENTER);
    }

    private void estilizarBoton(JButton btn, Color fondo, Color texto) {
        btn.setPreferredSize(new Dimension(150, 35));
        btn.setBackground(fondo);
        btn.setForeground(texto);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    /**
     * Procesa la vinculación del estudiante a una bitácora administrativa.
     * Si el código es válido, genera instancias personalizadas de las visitas
     * asociadas a la bitácora para que el estudiante pueda responderlas.
     */
    private void unirseABitacora() {
        String codigo = txtCodigo.getText().trim().toUpperCase();
        if (codigo.isEmpty()) { 
            lblMensaje.setText("⚠️ Por favor, ingrese el código suministrado por su asesor."); 
            return; 
        }

        BitacoraDAO bDao = new BitacoraDAO();
        Bitacora b = bDao.buscarPorCodigo(codigo);

        if (b == null) { 
            lblMensaje.setText("❌ El código de bitácora no existe en el sistema."); 
            return; 
        }

        VisitaDAO vDao = new VisitaDAO();
        long idEstudiante = SesionActiva.getUsuario().getIdUsuario();

        if (vDao.estudianteYaUnido(b.getIdBitacora(), idEstudiante)) {
            lblMensaje.setText("ℹ️ Ya se encuentra vinculado a este proceso de seguimiento.");
            return;
        }

        // Clonación de la estructura de visitas para el perfil del estudiante
        List<Visita> visitasBase = vDao.listarPorBitacoraAdmin(b.getIdBitacora());
        boolean ok = true;
        for (Visita v : visitasBase) {
            String idVisitaEst = v.getIdVisita() + "_" + idEstudiante;
            Visita vEst = new Visita(
                idVisitaEst, b.getIdBitacora(), idEstudiante,
                v.getNumeroVisita(), new java.util.Date(), v.getFechaLimite(),
                0, null, "PENDIENTE", null, 0, "PENDIENTE", null, 0
            );
            if (!vDao.crear(vEst)) { ok = false; break; }
        }

        if (ok) {
            lblMensaje.setText("✅ Registro exitoso. Ahora puede acceder a sus visitas.");
            txtCodigo.setText("");
            cargarBitacoras();
        } else {
            lblMensaje.setText("❌ Error crítico al generar los registros de visita.");
        }
    }

    /**
     * Transfiere el contexto de navegación hacia el visor de visitas individual.
     */
    private void verVisitas() {
        int fila = jTable1.getSelectedRow();
        if (fila == -1) { 
            lblMensaje.setText("⚠️ Seleccione una bitácora para ver el progreso."); 
            return; 
        }
        String idBitacora = jTable1.getValueAt(fila, 0).toString();
        long idEstudiante = SesionActiva.getUsuario().getIdUsuario();
        new VisitasEstudianteForm(idBitacora, idEstudiante).setVisible(true);
        this.dispose();
    }

    /**
     * Actualiza el listado de bitácoras en las que el estudiante está inscrito.
     * Consulta el {@link VisitaDAO} para determinar la vinculación activa.
     */
    private void cargarBitacoras() {
        long idEstudiante = SesionActiva.getUsuario().getIdUsuario();
        VisitaDAO vDao = new VisitaDAO();
        List<String> idsBitacoras = vDao.listarBitacorasDeEstudiante(idEstudiante);

        BitacoraDAO bDao = new BitacoraDAO();
        String[] columnas = {"ID Bitácora", "Código de Acceso", "Fecha Límite Entrega", "Estado Actual"};
        DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        for (String id : idsBitacoras) {
            Bitacora b = bDao.buscarPorId(id);
            if (b != null) {
                modelo.addRow(new Object[]{
                    b.getIdBitacora(), b.getCodigo(), b.getFechaLimite(), b.getEstado()
                });
            }
        }
        jTable1.setModel(modelo);
        jTable1.getTableHeader().setReorderingAllowed(false);
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {
        jScrollPane1 = new JScrollPane();
        jTable1 = new JTable();
        lblMensaje = new JLabel(" ");
        txtCodigo = new JTextField();
        btnUnirse = new JButton("VINCULARSE");
        btnVerVisitas = new JButton("VER AVANCES");

        btnUnirse.addActionListener(e -> unirseABitacora());
        btnVerVisitas.addActionListener(e -> verVisitas());
    }

    public static void main(String args[]) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception e) {}
        java.awt.EventQueue.invokeLater(() -> new BitacorasEstudianteForm().setVisible(true));
    }

    private JScrollPane jScrollPane1;
    private JTable jTable1;
    private JLabel lblMensaje;
    private JTextField txtCodigo;
    private JButton btnUnirse, btnVerVisitas;
}