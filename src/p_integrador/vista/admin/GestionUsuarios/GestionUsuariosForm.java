package p_integrador.vista.admin.GestionUsuarios;

import java.awt.*;
import javax.swing.*;
import p_integrador.vista.admin.panelMenu;
import p_integrador.vista.admin.panelBotonesGestion;

/**
 * Clase contenedora principal para el módulo de Gestión de Usuarios.
 * Implementa una arquitectura de panel dinámico que integra el menú lateral,
 * la barra de navegación superior y un área de contenido intercambiable.
 * 
 * @author oSEEL
 */
public class GestionUsuariosForm extends javax.swing.JFrame {

    // Paleta de colores institucional UDI
    private final Color FONDO_CLARO = new Color(219, 240, 255);

    /**
     * Constructor del formulario. Configura la ventana principal y
     * establece la disposición de los componentes globales del módulo.
     */
    public GestionUsuariosForm() {
        initComponents();
        configurarEstetica();
        
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1220, 675);
        setLocationRelativeTo(null);
    }

    /**
     * Aplica la arquitectura de Layout Managers para el contenedor principal.
     * Utiliza BorderLayout para organizar la navegación y GridBagLayout para 
     * el área de trabajo dinámica.
     */
    private void configurarEstetica() {
        getContentPane().setBackground(FONDO_CLARO);
        getContentPane().setLayout(new BorderLayout());

        // 1. Sidebar lateral (Navegación Global)
        getContentPane().add(new panelMenu(), BorderLayout.WEST);

        // 2. Panel de Trabajo (Navbar Superior + Contenido Dinámico)
        JPanel pnlTrabajo = new JPanel(new BorderLayout());
        pnlTrabajo.setOpaque(false);

        // Navbar de gestión (Botones: Agregar, Modificar, Lista)
        pnlTrabajo.add(new panelBotonesGestion(), BorderLayout.NORTH);

        // Área de contenido central (Donde se cargan las sub-vistas)
        panelContenido.setBackground(FONDO_CLARO);
        pnlTrabajo.add(panelContenido, BorderLayout.CENTER);

        getContentPane().add(pnlTrabajo, BorderLayout.CENTER);
    }

    /**
     * Inicializa los componentes base definidos en el diseño de NetBeans.
     */
    @SuppressWarnings("unchecked")
    private void initComponents() {
        panelContenido = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Sistema de Gestión - Usuarios UDI");

        javax.swing.GroupLayout panelContenidoLayout = new javax.swing.GroupLayout(panelContenido);
        panelContenido.setLayout(panelContenidoLayout);
        panelContenidoLayout.setHorizontalGroup(
            panelContenidoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1020, Short.MAX_VALUE)
        );
        panelContenidoLayout.setVerticalGroup(
            panelContenidoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 595, Short.MAX_VALUE)
        );
    }

    /**
     * Método de entrada principal para el módulo de usuarios.
     * @param args Argumentos de la línea de comandos.
     */
    public static void main(String args[]) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ex) {
            java.util.logging.Logger.getLogger(GestionUsuariosForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }

        java.awt.EventQueue.invokeLater(() -> new GestionUsuariosForm().setVisible(true));
    }

    // Variables declaration
    private javax.swing.JPanel panelContenido;
}