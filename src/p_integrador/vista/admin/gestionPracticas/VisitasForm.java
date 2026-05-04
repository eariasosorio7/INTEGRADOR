package p_integrador.vista.admin.gestionPracticas;

public class VisitasForm extends javax.swing.JFrame {

    private String idBitacora;
    private long idEstudiante;
    private java.util.List<p_integrador.modelo.Visita> visitas;

    public VisitasForm(String idBitacora, long idEstudiante) {
        initComponents();
        this.idBitacora = idBitacora;
        this.idEstudiante = idEstudiante;
        setSize(1220, 675);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new java.awt.Color(219, 240, 255));
        getContentPane().setLayout(null);

        p_integrador.vista.admin.panelMenu menu = new p_integrador.vista.admin.panelMenu();
        menu.setBounds(0, 0, 200, 675);
        getContentPane().add(menu);

        lblBitacora.setBounds(220, 20, 700, 30);
        getContentPane().add(lblBitacora);

        lblSeleccionar.setBounds(220, 60, 120, 25);
        getContentPane().add(lblSeleccionar);

        cmbVisita.setBounds(350, 60, 200, 25);
        getContentPane().add(cmbVisita);

        scrollPanel.setBounds(210, 100, 990, 520);
        getContentPane().add(scrollPanel);

        lblBitacora.setText("BITÁCORA: " + idBitacora);
        cargarCmbVisitas();
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {
        lblBitacora = new javax.swing.JLabel();
        lblSeleccionar = new javax.swing.JLabel("Seleccionar visita:");
        cmbVisita = new javax.swing.JComboBox<>();
        panelDetalle = new javax.swing.JPanel();
        panelDetalle.setLayout(new javax.swing.BoxLayout(panelDetalle, javax.swing.BoxLayout.Y_AXIS));
        panelDetalle.setBackground(new java.awt.Color(219, 240, 255));
        scrollPanel = new javax.swing.JScrollPane(panelDetalle);

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        cmbVisita.addActionListener(this::cmbVisitaActionPerformed);
    }

    private void cmbVisitaActionPerformed(java.awt.event.ActionEvent evt) {
        int idx = cmbVisita.getSelectedIndex();
        if (idx <= 0 || visitas == null || idx > visitas.size()) return;
        mostrarVisita(visitas.get(idx - 1));
    }

    private void cargarCmbVisitas() {
        p_integrador.dao.VisitaDAO dao = new p_integrador.dao.VisitaDAO();
        visitas = dao.listarVisitasBase(idBitacora);
        cmbVisita.removeAllItems();
        cmbVisita.addItem("-- Seleccionar --");
        for (p_integrador.modelo.Visita v : visitas) {
            cmbVisita.addItem("Visita " + v.getNumeroVisita());
        }
    }

    private void mostrarVisita(p_integrador.modelo.Visita v) {
        panelDetalle.removeAll();

        p_integrador.modelo.Visita vMostrar = v;
        if (idEstudiante > 0) {
            p_integrador.dao.VisitaDAO vDAO2 = new p_integrador.dao.VisitaDAO();
            java.util.List<p_integrador.modelo.Visita> visitasEst = vDAO2.listarPorBitacora(idBitacora, idEstudiante);
            for (p_integrador.modelo.Visita ve : visitasEst) {
                if (ve.getNumeroVisita() == v.getNumeroVisita()) { vMostrar = ve; break; }
            }
        }

        final p_integrador.modelo.Visita vFinal = vMostrar;

        javax.swing.JLabel lblVisita = new javax.swing.JLabel("VISITA N° " + v.getNumeroVisita());
        lblVisita.setFont(new java.awt.Font("Leelawadee UI Semilight", java.awt.Font.BOLD, 16));
        lblVisita.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 5, 10));
        panelDetalle.add(lblVisita);

        p_integrador.dao.PreguntaDAO pregDAO = new p_integrador.dao.PreguntaDAO();
        p_integrador.dao.RespuestaDAO respDAO = new p_integrador.dao.RespuestaDAO();
        java.util.List<p_integrador.modelo.Pregunta> preguntas = pregDAO.listarPorVisita(v.getIdVisita());

        for (p_integrador.modelo.Pregunta p : preguntas) {
            javax.swing.JLabel lblPregunta = new javax.swing.JLabel("PREGUNTA: " + p.getTexto());
            lblPregunta.setFont(new java.awt.Font("Leelawadee UI Semilight", java.awt.Font.BOLD, 13));
            lblPregunta.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 10, 2, 10));
            panelDetalle.add(lblPregunta);

            java.util.List<p_integrador.modelo.Respuesta> respuestas = idEstudiante > 0 ?
                respDAO.listarPorPreguntaYEstudiante(p.getIdPregunta(), idEstudiante) :
                respDAO.listarPorPregunta(p.getIdPregunta());
            String textoResp = respuestas.isEmpty() ? "Sin respuesta" : respuestas.get(0).getRespuesta();
            javax.swing.JTextArea txtResp = new javax.swing.JTextArea(textoResp);
            txtResp.setEditable(false);
            txtResp.setLineWrap(true);
            txtResp.setWrapStyleWord(true);
            txtResp.setBackground(new java.awt.Color(219, 240, 255));
            txtResp.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createEmptyBorder(2, 10, 5, 10),
                javax.swing.BorderFactory.createLineBorder(java.awt.Color.LIGHT_GRAY)
            ));
            txtResp.setMaximumSize(new java.awt.Dimension(960, 60));
            txtResp.setPreferredSize(new java.awt.Dimension(960, 60));
            panelDetalle.add(txtResp);
        }

        panelDetalle.add(new javax.swing.JSeparator());

        // Retroalimentación
        javax.swing.JLabel lblRetro = new javax.swing.JLabel("RETROALIMENTACIÓN:");
        lblRetro.setFont(new java.awt.Font("Leelawadee UI Semilight", java.awt.Font.BOLD, 13));
        lblRetro.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 10, 2, 10));
        panelDetalle.add(lblRetro);

        javax.swing.JTextArea txtRetro = new javax.swing.JTextArea(
            vMostrar.getRetroalimentacion() != null ? vMostrar.getRetroalimentacion() : "Sin retroalimentación"
        );
        txtRetro.setEditable(false);
        txtRetro.setLineWrap(true);
        txtRetro.setWrapStyleWord(true);
        txtRetro.setBackground(new java.awt.Color(219, 240, 255));
        txtRetro.setBorder(javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createEmptyBorder(2, 10, 5, 10),
            javax.swing.BorderFactory.createLineBorder(java.awt.Color.LIGHT_GRAY)
        ));
        txtRetro.setMaximumSize(new java.awt.Dimension(960, 60));
        txtRetro.setPreferredSize(new java.awt.Dimension(960, 60));
        panelDetalle.add(txtRetro);

        // Nota
        javax.swing.JLabel lblNota = new javax.swing.JLabel("NOTA:");
        lblNota.setFont(new java.awt.Font("Leelawadee UI Semilight", java.awt.Font.BOLD, 13));
        lblNota.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 10, 2, 10));
        panelDetalle.add(lblNota);

        javax.swing.JLabel lblNotaVal = new javax.swing.JLabel(
            vMostrar.getNota() > 0 ? String.valueOf(vMostrar.getNota()) : "Sin nota"
        );
        lblNotaVal.setBorder(javax.swing.BorderFactory.createEmptyBorder(2, 10, 5, 10));
        panelDetalle.add(lblNotaVal);

        // Plantilla
        javax.swing.JPanel panelPlantilla = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));
        panelPlantilla.setBackground(new java.awt.Color(219, 240, 255));
        panelPlantilla.setMaximumSize(new java.awt.Dimension(960, 50));

        javax.swing.JLabel lblPlantilla = new javax.swing.JLabel("PLANTILLA:");
        lblPlantilla.setFont(new java.awt.Font("Leelawadee UI Semilight", java.awt.Font.BOLD, 13));
        panelPlantilla.add(lblPlantilla);

        String rutaPlantilla = vMostrar.getRutaPlantilla();
        if (rutaPlantilla != null) {
            javax.swing.JButton btnVerPlantilla = new javax.swing.JButton("Ver archivo");
            btnVerPlantilla.addActionListener(e -> {
                try { java.awt.Desktop.getDesktop().open(new java.io.File(rutaPlantilla)); }
                catch (java.io.IOException ex) { javax.swing.JOptionPane.showMessageDialog(null, "No se pudo abrir."); }
            });
            panelPlantilla.add(btnVerPlantilla);
        } else {
            panelPlantilla.add(new javax.swing.JLabel("Sin plantilla adjunta"));
        }
        panelDetalle.add(panelPlantilla);

        // Horas validadas
        javax.swing.JPanel panelHoras = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));
        panelHoras.setBackground(new java.awt.Color(219, 240, 255));
        panelHoras.setMaximumSize(new java.awt.Dimension(960, 50));

        javax.swing.JLabel lblHoras = new javax.swing.JLabel("HORAS VALIDADAS:");
        lblHoras.setFont(new java.awt.Font("Leelawadee UI Semilight", java.awt.Font.BOLD, 13));
        panelHoras.add(lblHoras);

        javax.swing.JTextField txtHoras = new javax.swing.JTextField(
            vMostrar.getHorasValidadas() > 0 ? String.valueOf(vMostrar.getHorasValidadas()) : "");
        txtHoras.setPreferredSize(new java.awt.Dimension(80, 25));
        panelHoras.add(txtHoras);

        javax.swing.JButton btnGuardarHoras = new javax.swing.JButton("Guardar");
        btnGuardarHoras.addActionListener(e -> {
            try {
                int horas = Integer.parseInt(txtHoras.getText().trim());
                p_integrador.dao.VisitaDAO vDAO = new p_integrador.dao.VisitaDAO();
                if (vDAO.validarHoras(vFinal.getIdVisita(), horas)) {
                    javax.swing.JOptionPane.showMessageDialog(null, "Horas guardadas correctamente.");
                }
            } catch (NumberFormatException ex) {
                javax.swing.JOptionPane.showMessageDialog(null, "Ingresa un número válido.");
            }
        });
        panelHoras.add(btnGuardarHoras);
        panelDetalle.add(panelHoras);

        panelDetalle.revalidate();
        panelDetalle.repaint();
    }

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new VisitasForm("TEST", 0).setVisible(true));
    }

    // Variables declaration
    private javax.swing.JComboBox<String> cmbVisita;
    private javax.swing.JLabel lblBitacora;
    private javax.swing.JLabel lblSeleccionar;
    private javax.swing.JPanel panelDetalle;
    private javax.swing.JScrollPane scrollPanel;
    // End of variables declaration
}