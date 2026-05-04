package p_integrador.vista.admin.gestionPracticas;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import p_integrador.vista.admin.panelMenu;

public class GestionPracticasForm extends javax.swing.JFrame {

    // Paleta de colores UDI
    private final Color COLOR_FONDO = new Color(219, 240, 255);
    private final Color COLOR_UDI_AZUL = new Color(0, 51, 102);
    private final Color COLOR_UDI_HOVER = new Color(0, 75, 150);

    public GestionPracticasForm() {
        initComponents();
        configureCustomLayout();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setTitle("Gestión de Prácticas - UDI");
        setSize(1220, 675);
        setLocationRelativeTo(null);
    }

    private void configureCustomLayout() {
        // Configuración del contenedor principal
        getContentPane().setBackground(COLOR_FONDO);
        getContentPane().setLayout(new BorderLayout());

        // 1. Sidebar (Menú Lateral existente en tu proyecto)
        panelMenu menu = new panelMenu();
        menu.setPreferredSize(new Dimension(250, 675));
        getContentPane().add(menu, BorderLayout.WEST);

        // 2. Contenedor de contenido (Derecha)
        JPanel mainContent = new JPanel(new GridBagLayout());
        mainContent.setOpaque(false);
        getContentPane().add(mainContent, BorderLayout.CENTER);

        // 3. Tarjeta blanca central
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 210, 210), 1),
                new EmptyBorder(40, 60, 40, 60)
        ));

        // Título dentro de la tarjeta
        JLabel lblTitulo = new JLabel("GESTIÓN DE PRÁCTICAS");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitulo.setForeground(COLOR_UDI_AZUL);
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        card.add(lblTitulo);
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        
        JLabel lblSubtitulo = new JLabel("Seleccione el nivel a gestionar");
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSubtitulo.setForeground(Color.GRAY);
        lblSubtitulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        card.add(lblSubtitulo);
        card.add(Box.createRigidArea(new Dimension(0, 35)));

        // Añadir botones estilizados
        card.add(estilizarBoton(btnPracticaI, "NIVEL PRÁCTICA I"));
        card.add(Box.createRigidArea(new Dimension(0, 15)));
        card.add(estilizarBoton(btnPracticaII, "NIVEL PRÁCTICA II"));
        card.add(Box.createRigidArea(new Dimension(0, 15)));
        card.add(estilizarBoton(btnPracticaIII, "NIVEL PRÁCTICA III"));

        mainContent.add(card);
    }

    private JButton estilizarBoton(JButton btn, String texto) {
        btn.setText(texto);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setForeground(Color.WHITE);
        btn.setBackground(COLOR_UDI_AZUL);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(280, 50));
        btn.setPreferredSize(new Dimension(280, 50));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Borde simple para que no se vea plano
        btn.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Efecto Hover funcional
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(COLOR_UDI_HOVER);
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(COLOR_UDI_AZUL);
            }
        });
        return btn;
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {
        btnPracticaI = new javax.swing.JButton();
        btnPracticaII = new javax.swing.JButton();
        btnPracticaIII = new javax.swing.JButton();

        btnPracticaI.addActionListener(evt -> abrirPractica("I"));
        btnPracticaII.addActionListener(evt -> abrirPractica("II"));
        btnPracticaIII.addActionListener(evt -> abrirPractica("III"));
    }

    private void abrirPractica(String nivel) {
        new p_integrador.vista.admin.gestionPracticas.PracticaForm(nivel).setVisible(true);
        this.dispose();
    }

    public static void main(String args[]) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ex) {
            java.util.logging.Logger.getLogger(GestionPracticasForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        java.awt.EventQueue.invokeLater(() -> new GestionPracticasForm().setVisible(true));
    }

    private javax.swing.JButton btnPracticaI;
    private javax.swing.JButton btnPracticaII;
    private javax.swing.JButton btnPracticaIII;
}