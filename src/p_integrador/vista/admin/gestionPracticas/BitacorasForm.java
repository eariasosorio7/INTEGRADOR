package p_integrador.vista.admin.gestionPracticas;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import p_integrador.vista.admin.panelMenu;

public class BitacorasForm extends javax.swing.JFrame {

    private String idPractica;
    private long idEstudiante;
    
    // Colores UDI
    private final Color AZUL_UDI = new Color(0, 51, 102);
    private final Color FONDO_CLARO = new Color(219, 240, 255);
    private final Color BLANCO = Color.WHITE;

    public BitacorasForm(String idPractica, long idEstudiante) {
        this.idPractica = idPractica;
        this.idEstudiante = idEstudiante;
        initComponents();
        configurarEstetica();
        
        lblPractica.setText("SEGUIMIENTO DE PRÁCTICA: " + idPractica);
        cargarBitacoras();
        
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1220, 675);
        setLocationRelativeTo(null);
    }

    private void configurarEstetica() {
        getContentPane().setBackground(FONDO_CLARO);
        getContentPane().setLayout(new BorderLayout());

        // 1. Sidebar
        getContentPane().add(new panelMenu(), BorderLayout.WEST);

        // 2. Contenedor Principal
        JPanel pnlContenido = new JPanel(new BorderLayout(20, 20));
        pnlContenido.setOpaque(false);
        pnlContenido.setBorder(new EmptyBorder(30, 30, 30, 30));

        // Cabecera con el título de la práctica
        lblPractica.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblPractica.setForeground(AZUL_UDI);
        pnlContenido.add(lblPractica, BorderLayout.NORTH);

        // Centro: Tabla de bitácoras
        jScrollPane1.setViewportView(jTable1);
        jTable1.setRowHeight(25);
        pnlContenido.add(jScrollPane1, BorderLayout.CENTER);

        // Derecha: Panel de Botones (Acciones)
        JPanel pnlAcciones = new JPanel();
        pnlAcciones.setOpaque(false);
        pnlAcciones.setLayout(new BoxLayout(pnlAcciones, BoxLayout.Y_AXIS));
        pnlAcciones.setPreferredSize(new Dimension(200, 0));

        pnlAcciones.add(estilizarBoton(btnCrearBitacora, false));
        pnlAcciones.add(Box.createRigidArea(new Dimension(0, 15)));
        pnlAcciones.add(estilizarBoton(btnVerVisitas, false));
        pnlAcciones.add(Box.createRigidArea(new Dimension(0, 15)));
        
        JButton btnAsignarAsesor = new JButton("Asignar Asesor");
        btnAsignarAsesor.addActionListener(e -> asignarAsesor());
        pnlAcciones.add(estilizarBoton(btnAsignarAsesor, false));
        
        pnlAcciones.add(Box.createRigidArea(new Dimension(0, 15)));
        pnlAcciones.add(estilizarBoton(btnEliminarBitacora, true));

        pnlContenido.add(pnlAcciones, BorderLayout.EAST);

        // Inferior: Mensajes de estado
        lblMensaje.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        pnlContenido.add(lblMensaje, BorderLayout.SOUTH);

        getContentPane().add(pnlContenido, BorderLayout.CENTER);
    }

    private JButton estilizarBoton(JButton btn, boolean esPeligro) {
        btn.setMaximumSize(new Dimension(180, 40));
        btn.setPreferredSize(new Dimension(180, 40));
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        if (esPeligro) {
            btn.setBackground(BLANCO);
            btn.setForeground(new Color(180, 50, 50));
            btn.setBorder(new LineBorder(new Color(180, 50, 50)));
        } else {
            btn.setBackground(AZUL_UDI);
            btn.setForeground(BLANCO);
            btn.setBorder(BorderFactory.createEmptyBorder());
        }
        return btn;
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {
        lblPractica = new JLabel();
        jScrollPane1 = new JScrollPane();
        jTable1 = new JTable();
        btnCrearBitacora = new JButton("Crear Bitácora");
        btnVerVisitas = new JButton("Ver Visitas");
        btnEliminarBitacora = new JButton("Eliminar Bitácora");
        lblMensaje = new JLabel(" ");

        btnCrearBitacora.addActionListener(this::btnCrearBitacoraActionPerformed);
        btnVerVisitas.addActionListener(this::btnVerVisitasActionPerformed);
        btnEliminarBitacora.addActionListener(this::btnEliminarBitacoraActionPerformed);
    }

    private void btnCrearBitacoraActionPerformed(java.awt.event.ActionEvent evt) {
        new CrearBitacoraForm(idPractica).setVisible(true);
        this.dispose();
    }

    private void asignarAsesor() {
        int fila = jTable1.getSelectedRow();
        if (fila == -1) { lblMensaje.setText("Selecciona una bitácora."); return; }
        String idBitacora = jTable1.getValueAt(fila, 0).toString();

        p_integrador.dao.UsuarioDAO uDAO = new p_integrador.dao.UsuarioDAO();
        java.util.List<p_integrador.modelo.Usuario> asesores = uDAO.listarPorRol("ASESOR");

        if (asesores.isEmpty()) { lblMensaje.setText("No hay asesores registrados."); return; }

        String[] nombres = asesores.stream()
                .map(u -> u.getNombre1() + " " + u.getApellido1())
                .toArray(String[]::new);

        String seleccion = (String) JOptionPane.showInputDialog(
                this, "Selecciona un asesor:", "Asignar Asesor",
                JOptionPane.PLAIN_MESSAGE, null, nombres, nombres[0]
        );

        if (seleccion != null) {
            int idx = java.util.Arrays.asList(nombres).indexOf(seleccion);
            long idAsesor = asesores.get(idx).getIdUsuario();
            if (new p_integrador.dao.BitacoraDAO().asignarAsesor(idBitacora, idAsesor)) {
                lblMensaje.setText("Asesor asignado correctamente.");
            } else {
                lblMensaje.setText("Error al asignar asesor.");
            }
        }
    }

    private void btnVerVisitasActionPerformed(java.awt.event.ActionEvent evt) {
        int fila = jTable1.getSelectedRow();
        if (fila == -1) { lblMensaje.setText("Selecciona una bitácora."); return; }
        String idBitacora = jTable1.getValueAt(fila, 0).toString();
        new VisitasForm(idBitacora, idEstudiante).setVisible(true);
        this.dispose();
    }

    private void btnEliminarBitacoraActionPerformed(java.awt.event.ActionEvent evt) {
        int fila = jTable1.getSelectedRow();
        if (fila == -1) { lblMensaje.setText("Selecciona una bitácora."); return; }
        String idBitacora = jTable1.getValueAt(fila, 0).toString();
        
        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Eliminar bitácora " + idBitacora + "? Esta acción no se puede deshacer.",
                "Confirmar", JOptionPane.YES_NO_OPTION);
                
        if (confirm == JOptionPane.YES_OPTION) {
            if (new p_integrador.dao.BitacoraDAO().eliminar(idBitacora)) {
                lblMensaje.setText("Bitácora eliminada correctamente.");
                cargarBitacoras();
            } else {
                lblMensaje.setText("Error al eliminar.");
            }
        }
    }

    private void cargarBitacoras() {
        p_integrador.dao.BitacoraDAO dao = new p_integrador.dao.BitacoraDAO();
        java.util.List<p_integrador.modelo.Bitacora> lista = dao.listarPorPractica(idPractica);

        String[] columnas = {"ID Bitácora", "Código", "Fecha Límite", "Estado"};
        DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        for (p_integrador.modelo.Bitacora b : lista) {
            modelo.addRow(new Object[]{
                b.getIdBitacora(), b.getCodigo(), b.getFechaLimite(), b.getEstado()
            });
        }
        jTable1.setModel(modelo);
        jTable1.getTableHeader().setReorderingAllowed(false);
    }

    public static void main(String args[]) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception e) {}
        java.awt.EventQueue.invokeLater(() -> new BitacorasForm("TEST", 0).setVisible(true));
    }

    private javax.swing.JButton btnCrearBitacora, btnVerVisitas, btnEliminarBitacora;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JLabel lblPractica, lblMensaje;
}