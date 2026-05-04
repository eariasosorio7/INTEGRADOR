package p_integrador.vista.estudiante;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.util.List;
import p_integrador.dao.PracticaDAO;
import p_integrador.modelo.Practica;
import p_integrador.modelo.SesionActiva;

/**
 * Interfaz de consulta para que el Estudiante visualice el estado de sus procesos de práctica.
 * Despliega información sobre el nivel de práctica actual, las horas reglamentarias 
 * exigidas por la Universidad de Investigación y Desarrollo (UDI) y el estado del registro.
 */
public class MisPracticasForm extends javax.swing.JFrame {

    // Paleta de colores institucional UDI
    private final Color AZUL_UDI = new Color(0, 51, 102);
    private final Color FONDO_CLARO = new Color(219, 240, 255);
    private final Color BLANCO = Color.WHITE;

    /**
     * Constructor de la interfaz. Inicializa la arquitectura responsiva,
     * integra la navegación lateral y sincroniza los datos del grupo del estudiante.
     */
    public MisPracticasForm() {
        initComponents();
        configurarEstetica();
        cargarPracticas();
        
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1220, 675);
        setLocationRelativeTo(null);
    }

    /**
     * Establece la disposición de los componentes mediante Layout Managers estándar.
     * Utiliza BorderLayout para garantizar que la tabla de seguimiento ocupe 
     * el espacio central de forma dinámica.
     */
    private void configurarEstetica() {
        getContentPane().setBackground(FONDO_CLARO);
        getContentPane().setLayout(new BorderLayout());

        // Sidebar lateral del Estudiante
        getContentPane().add(new p_integrador.vista.estudiante.panelMenuEstudiante(), BorderLayout.WEST);

        // Contenedor principal de información
        JPanel pnlMain = new JPanel(new BorderLayout(20, 20));
        pnlMain.setOpaque(false);
        pnlMain.setBorder(new EmptyBorder(30, 30, 30, 30));

        // Cabecera institucional
        JLabel lblTitulo = new JLabel("MI PROGRESO ACADÉMICO DE PRÁCTICAS");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitulo.setForeground(AZUL_UDI);
        pnlMain.add(lblTitulo, BorderLayout.NORTH);

        // Tabla central de registros
        jScrollPane1.setViewportView(jTable1);
        jTable1.setRowHeight(35);
        jTable1.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        jTable1.getTableHeader().setBackground(BLANCO);
        
        pnlMain.add(jScrollPane1, BorderLayout.CENTER);

        // Footer de notificaciones
        lblMensaje.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        pnlMain.add(lblMensaje, BorderLayout.SOUTH);

        getContentPane().add(pnlMain, BorderLayout.CENTER);
    }

    /**
     * Consulta al {@link PracticaDAO} para listar los procesos habilitados.
     * Filtra la búsqueda automáticamente basándose en el grupo asignado al 
     * usuario en la {@link SesionActiva}.
     */
    private void cargarPracticas() {
        try {
            String grupo = SesionActiva.getUsuario().getGrupo();
            if (grupo == null || grupo.isEmpty()) {
                lblMensaje.setText("⚠️ No se ha detectado un grupo asignado a su perfil.");
                return;
            }

            PracticaDAO dao = new PracticaDAO();
            List<Practica> lista = dao.listarPorGrupo(grupo);

            String[] columnas = {"Código de Práctica", "Nivel Académico", "Horas Requeridas", "Estado del Proceso"};
            DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {
                @Override public boolean isCellEditable(int r, int c) { return false; }
            };

            for (Practica p : lista) {
                modelo.addRow(new Object[]{
                    p.getIdPractica(),
                    "Nivel " + p.getNivel(),
                    p.getHorasRequeridas() + " Horas",
                    p.getEstado()
                });
            }
            
            jTable1.setModel(modelo);
            jTable1.getTableHeader().setReorderingAllowed(false);
            
            if (lista.isEmpty()) {
                lblMensaje.setText("ℹ️ No hay prácticas habilitadas para el grupo " + grupo + " en este momento.");
            }

        } catch (Exception e) {
            lblMensaje.setText("❌ Error al sincronizar datos con el servidor.");
        }
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {
        jScrollPane1 = new JScrollPane();
        jTable1 = new JTable();
        lblMensaje = new JLabel(" ");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
    }

    public static void main(String args[]) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception e) {}
        java.awt.EventQueue.invokeLater(() -> new MisPracticasForm().setVisible(true));
    }

    private JScrollPane jScrollPane1;
    private JTable jTable1;
    private JLabel lblMensaje;
}