package p_integrador.vista.admin.gestionPracticas;

import com.toedter.calendar.JDateChooser;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import p_integrador.vista.admin.panelMenu;

public class CrearBitacoraForm extends javax.swing.JFrame {

    private String idPractica;
    private java.util.List<String> idsVisitas = new java.util.ArrayList<>();
    private java.util.Map<String, java.util.List<String>> preguntas = new java.util.HashMap<>();
    
    private final Color AZUL_UDI = new Color(0, 51, 102);
    private final Color AZUL_FONDO = new Color(240, 248, 255);
    private final Color BLANCO = Color.WHITE;

    public CrearBitacoraForm(String idPractica) {
        this.idPractica = idPractica;
        initComponents();
        configurarDisenoPersonalizado();
        
        // Inicialización de la primera visita por defecto
        idsVisitas.add("VISITA1_TEMP");
        cmbVisita.addItem("Visita 1");
        
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setTitle("Configuración de Bitácora - UDI");
        setSize(1250, 720);
        setLocationRelativeTo(null);
    }
    
    private void guardarBitacora() {
        if (dateInicio.getDate() == null || dateLimite.getDate() == null) {
            lblMensaje.setText("⚠️ Selecciona las fechas de inicio y límite.");
            return;
        }
        if (dateLimite.getDate().before(dateInicio.getDate())) {
            lblMensaje.setText("⚠️ La fecha límite debe ser posterior a la fecha de inicio.");
            return;
        }
        
        try {
            p_integrador.dao.BitacoraDAO bitacoraDAO = new p_integrador.dao.BitacoraDAO();
            p_integrador.dao.VisitaDAO visitaDAO = new p_integrador.dao.VisitaDAO();
            p_integrador.dao.PreguntaDAO preguntaDAO = new p_integrador.dao.PreguntaDAO();

            String codigo = p_integrador.dao.BitacoraDAO.generarCodigo();
            int numBit = bitacoraDAO.listarPorPractica(idPractica).size() + 1;
            String idBitacora = idPractica + "_BIT" + numBit;

            // 1. Crear la Bitácora Madre
            p_integrador.modelo.Bitacora b = new p_integrador.modelo.Bitacora(
                idBitacora, codigo, idPractica, dateLimite.getDate(), "ACTIVA", null, null, null, 0, 0
            );
            
            if (!bitacoraDAO.crear(b)) { 
                lblMensaje.setText("❌ Error al registrar la bitácora en la base de datos."); 
                return; 
            }

            // 2. Procesar Visitas y Preguntas
            for (int i = 0; i < idsVisitas.size(); i++) {
                String idVisita = idBitacora + "_V" + (i + 1);
                p_integrador.modelo.Visita v = new p_integrador.modelo.Visita(
                    idVisita, idBitacora, 0L, i + 1,
                    dateInicio.getDate(), dateLimite.getDate(),
                    0, null, "PENDIENTE", null, 0, "PENDIENTE", null, 0
                );
                
                if (!visitaDAO.crear(v)) { 
                    lblMensaje.setText("❌ Error al crear visita " + (i + 1)); 
                    return; 
                }

                // 3. Insertar preguntas asociadas a esta visita
                java.util.List<String> pList = preguntas.getOrDefault(idsVisitas.get(i), new java.util.ArrayList<>());
                for (int j = 0; j < pList.size(); j++) {
                    p_integrador.modelo.Pregunta p = new p_integrador.modelo.Pregunta(
                        idVisita + "_P" + (j + 1), idVisita, j + 1, pList.get(j)
                    );
                    preguntaDAO.crear(p);
                }
            }
            lblMensaje.setText("✅ Bitácora creada exitosamente. Código: " + codigo);
            btnGuardar.setEnabled(false); // Evitar duplicados
            
        } catch (Exception e) {
            lblMensaje.setText("❌ Error técnico: " + e.getMessage());
        }
    }
    
    private void configurarDisenoPersonalizado() {
        getContentPane().setBackground(AZUL_FONDO);
        getContentPane().setLayout(new BorderLayout());

        panelMenu menu = new panelMenu();
        menu.setPreferredSize(new java.awt.Dimension(200, 675));
        getContentPane().add(menu, BorderLayout.WEST);

        JPanel pnlMain = new JPanel(new BorderLayout(20, 20));
        pnlMain.setOpaque(false);
        pnlMain.setBorder(new EmptyBorder(30, 30, 30, 30));

        JLabel lblTitulo = new JLabel("NUEVA BITÁCORA DIGITAL");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitulo.setForeground(AZUL_UDI);
        pnlMain.add(lblTitulo, BorderLayout.NORTH);

        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.BOTH;

        // PANEL DE FECHAS
        JPanel pnlFechas = crearContenedorSeccion("1. Periodo de la Bitácora");
        pnlFechas.add(new JLabel("Inicio:"));
        dateInicio = new JDateChooser();
        dateInicio.setPreferredSize(new Dimension(150, 30));
        pnlFechas.add(dateInicio);
        pnlFechas.add(Box.createRigidArea(new Dimension(20, 0)));
        pnlFechas.add(new JLabel("Límite:"));
        dateLimite = new JDateChooser();
        dateLimite.setPreferredSize(new Dimension(150, 30));
        pnlFechas.add(dateLimite);
        
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; gbc.weightx = 1.0;
        pnlForm.add(pnlFechas, gbc);

        // PANEL DE VISITAS
        JPanel pnlVisitas = crearContenedorSeccion("2. Gestión de Visitas");
        pnlVisitas.add(new JLabel("Seleccionar:"));
        cmbVisita.setPreferredSize(new Dimension(150, 30));
        pnlVisitas.add(cmbVisita);
        pnlVisitas.add(estilizarBotonSimple(btnAgregarVisita, AZUL_UDI, BLANCO));
        pnlVisitas.add(estilizarBotonSimple(btnEliminarVisita, BLANCO, new Color(180, 50, 50)));
        
        gbc.gridy = 1;
        pnlForm.add(pnlVisitas, gbc);

        // TABLA DE PREGUNTAS
        JPanel pnlTabla = new JPanel(new BorderLayout(0, 10));
        pnlTabla.setOpaque(false);
        TitledBorder tb = BorderFactory.createTitledBorder("Preguntas registradas por visita");
        tb.setTitleFont(new Font("Segoe UI", Font.BOLD, 12));
        pnlTabla.setBorder(tb);
        jScrollPane1.setViewportView(jTable1);
        pnlTabla.add(jScrollPane1, BorderLayout.CENTER);
        
        gbc.gridy = 2; gbc.gridwidth = 1; gbc.weightx = 1.0; gbc.weighty = 1.0;
        pnlForm.add(pnlTabla, gbc);

        // EDITOR LATERAL
        JPanel pnlEditor = new JPanel();
        pnlEditor.setBackground(BLANCO);
        pnlEditor.setLayout(new BoxLayout(pnlEditor, BoxLayout.Y_AXIS));
        pnlEditor.setBorder(new EmptyBorder(20, 20, 20, 20));
        pnlEditor.setPreferredSize(new Dimension(320, 400));
        
        JLabel lblEd = new JLabel("Redactar Pregunta:");
        lblEd.setFont(new Font("Segoe UI", Font.BOLD, 13));
        txtPregunta.setLineWrap(true);
        txtPregunta.setWrapStyleWord(true);
        JScrollPane spArea = new JScrollPane(txtPregunta);
        spArea.setMaximumSize(new Dimension(300, 150));

        pnlEditor.add(lblEd);
        pnlEditor.add(Box.createRigidArea(new Dimension(0, 10)));
        pnlEditor.add(spArea);
        pnlEditor.add(Box.createRigidArea(new Dimension(0, 15)));
        pnlEditor.add(estilizarBotonEditor(btnAgregarPregunta, AZUL_UDI, BLANCO));
        pnlEditor.add(Box.createRigidArea(new Dimension(0, 10)));
        pnlEditor.add(estilizarBotonEditor(btnEditarPregunta, BLANCO, AZUL_UDI));
        pnlEditor.add(Box.createRigidArea(new Dimension(0, 10)));
        pnlEditor.add(estilizarBotonEditor(btnEliminarPregunta, BLANCO, new Color(180, 50, 50)));

        gbc.gridx = 1; gbc.weightx = 0.0;
        pnlForm.add(pnlEditor, gbc);

        pnlMain.add(pnlForm, BorderLayout.CENTER);

        // FOOTER
        JPanel pnlFooter = new JPanel(new BorderLayout());
        pnlFooter.setOpaque(false);
        pnlFooter.add(lblMensaje, BorderLayout.WEST);
        
        btnGuardar.setBackground(AZUL_UDI);
        btnGuardar.setForeground(BLANCO);
        btnGuardar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnGuardar.setPreferredSize(new Dimension(280, 45));
        pnlFooter.add(btnGuardar, BorderLayout.EAST);

        pnlMain.add(pnlFooter, BorderLayout.SOUTH);
        getContentPane().add(pnlMain, BorderLayout.CENTER);
    }

    private JPanel crearContenedorSeccion(String titulo) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        p.setBackground(BLANCO);
        p.setBorder(BorderFactory.createTitledBorder(new LineBorder(new Color(230, 230, 230)), titulo));
        return p;
    }

    private JButton estilizarBotonSimple(JButton b, Color fondo, Color texto) {
        b.setBackground(fondo);
        b.setForeground(texto);
        b.setPreferredSize(new Dimension(130, 32));
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JButton estilizarBotonEditor(JButton b, Color fondo, Color texto) {
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(280, 35));
        b.setBackground(fondo);
        b.setForeground(texto);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void initComponents() {
        cmbVisita = new JComboBox<>();
        btnAgregarVisita = new JButton("+ Agregar Visita");
        btnEliminarVisita = new JButton("Eliminar Visita");
        jScrollPane1 = new JScrollPane();
        jTable1 = new JTable();
        txtPregunta = new JTextArea();
        btnAgregarPregunta = new JButton("Añadir Pregunta");
        btnEditarPregunta = new JButton("Editar Selección");
        btnEliminarPregunta = new JButton("Quitar Pregunta");
        btnGuardar = new JButton("GUARDAR BITÁCORA");
        lblMensaje = new JLabel(" ");
        
        btnGuardar.addActionListener(e -> guardarBitacora());
        cmbVisita.addActionListener(e -> cargarPreguntas());
        
        btnAgregarVisita.addActionListener(e -> {
            int num = cmbVisita.getItemCount() + 1;
            idsVisitas.add("VISITA" + num + "_TEMP");
            cmbVisita.addItem("Visita " + num);
            cmbVisita.setSelectedIndex(cmbVisita.getItemCount() - 1);
        });

        btnEliminarVisita.addActionListener(e -> {
            int idx = cmbVisita.getSelectedIndex();
            if (cmbVisita.getItemCount() > 1 && idx != -1) {
                preguntas.remove(idsVisitas.get(idx));
                idsVisitas.remove(idx);
                cmbVisita.removeItemAt(idx);
            }
        });

        btnAgregarPregunta.addActionListener(e -> {
            String texto = txtPregunta.getText().trim();
            if (!texto.isEmpty() && cmbVisita.getSelectedIndex() != -1) {
                preguntas.computeIfAbsent(idsVisitas.get(cmbVisita.getSelectedIndex()), k -> new java.util.ArrayList<>()).add(texto);
                txtPregunta.setText("");
                cargarPreguntas();
            }
        });

        btnEditarPregunta.addActionListener(e -> {
            int fila = jTable1.getSelectedRow();
            if (fila != -1) {
                String idTemp = idsVisitas.get(cmbVisita.getSelectedIndex());
                txtPregunta.setText(preguntas.get(idTemp).remove(fila));
                cargarPreguntas();
            }
        });

        btnEliminarPregunta.addActionListener(e -> {
            int fila = jTable1.getSelectedRow();
            if (fila != -1) {
                preguntas.get(idsVisitas.get(cmbVisita.getSelectedIndex())).remove(fila);
                cargarPreguntas();
            }
        });
    }

    private void cargarPreguntas() {
        int idx = cmbVisita.getSelectedIndex();
        if (idx < 0 || idx >= idsVisitas.size()) return;
        
        java.util.List<String> pList = preguntas.getOrDefault(idsVisitas.get(idx), new java.util.ArrayList<>());
        DefaultTableModel modelo = new DefaultTableModel(new String[]{"N°", "Pregunta"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        for (int i = 0; i < pList.size(); i++) modelo.addRow(new Object[]{i + 1, pList.get(i)});
        jTable1.setModel(modelo);
        jTable1.setRowHeight(25);
        jTable1.getColumnModel().getColumn(0).setMaxWidth(40);
    }

    public static void main(String args[]) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception e) {}
        java.awt.EventQueue.invokeLater(() -> new CrearBitacoraForm("TEST_PRACTICA").setVisible(true));
    }

    private JButton btnAgregarPregunta, btnAgregarVisita, btnEliminarVisita, btnEditarPregunta, btnEliminarPregunta, btnGuardar;
    private JComboBox<String> cmbVisita;
    private JScrollPane jScrollPane1;
    private JTable jTable1;
    private JLabel lblMensaje;
    private JTextArea txtPregunta;
    private JDateChooser dateInicio, dateLimite;
}