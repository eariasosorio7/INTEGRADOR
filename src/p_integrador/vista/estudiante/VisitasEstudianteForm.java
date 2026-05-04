package p_integrador.vista.estudiante;

import java.awt.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import p_integrador.dao.PreguntaDAO;
import p_integrador.dao.RespuestaDAO;
import p_integrador.dao.VisitaDAO;
import p_integrador.modelo.Pregunta;
import p_integrador.modelo.Respuesta;
import p_integrador.modelo.Visita;

/**
 * Interfaz interactiva para que el Estudiante responda los cuestionarios de visita.
 * Gestiona la persistencia de respuestas, el adjunto de evidencias (plantillas)
 * y la visualización de la retroalimentación emitida por el asesor.
 */
public class VisitasEstudianteForm extends javax.swing.JFrame {

    private String idBitacora;
    private long idEstudiante;
    private List<Visita> visitas;
    private List<JTextArea> camposRespuesta = new ArrayList<>();
    
    // Paleta de colores institucional UDI
    private final Color AZUL_UDI = new Color(0, 51, 102);
    private final Color FONDO_CLARO = new Color(219, 240, 255);
    private final Color BLANCO = Color.WHITE;

    /**
     * Constructor del formulario. Configura el entorno de trabajo dinámico
     * y carga las visitas vinculadas a la bitácora del estudiante.
     * 
     * @param idBitacora Identificador de la bitácora administrativa.
     * @param idEstudiante Identificador único del estudiante en sesión.
     */
    public VisitasEstudianteForm(String idBitacora, long idEstudiante) {
        this.idBitacora = idBitacora;
        this.idEstudiante = idEstudiante;
        initComponents();
        configurarEstetica();
        cargarVisitas();
        
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1220, 675);
        setLocationRelativeTo(null);
    }

    /**
     * Configura la arquitectura visual utilizando BorderLayout y BoxLayout.
     * Organiza el área de cuestionarios en un scroll central responsivo.
     */
    private void configurarEstetica() {
        getContentPane().setBackground(FONDO_CLARO);
        getContentPane().setLayout(new BorderLayout());

        // Sidebar del Estudiante
        getContentPane().add(new p_integrador.vista.estudiante.panelMenuEstudiante(), BorderLayout.WEST);

        // Panel Principal
        JPanel pnlMain = new JPanel(new BorderLayout(20, 20));
        pnlMain.setOpaque(false);
        pnlMain.setBorder(new EmptyBorder(30, 30, 30, 30));

        // Cabecera: Info y Selector
        JPanel pnlHeader = new JPanel(new GridLayout(2, 1, 0, 10));
        pnlHeader.setOpaque(false);

        lblBitacora.setText("SEGUIMIENTO DE BITÁCORA: " + idBitacora);
        lblBitacora.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblBitacora.setForeground(AZUL_UDI);
        
        JPanel pnlSelector = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pnlSelector.setOpaque(false);
        pnlSelector.add(new JLabel("Seleccionar Visita Técnica: "));
        cmbVisita.setPreferredSize(new Dimension(250, 30));
        pnlSelector.add(cmbVisita);

        pnlHeader.add(lblBitacora);
        pnlHeader.add(pnlSelector);
        pnlMain.add(pnlHeader, BorderLayout.NORTH);

        // Área de Cuestionario (Scroll)
        scrollPanel.setBorder(new LineBorder(new Color(200, 210, 225), 1));
        scrollPanel.getVerticalScrollBar().setUnitIncrement(16);
        pnlMain.add(scrollPanel, BorderLayout.CENTER);

        getContentPane().add(pnlMain, BorderLayout.CENTER);
    }

    /**
     * Consulta al {@link VisitaDAO} las visitas personalizadas del estudiante.
     */
    private void cargarVisitas() {
        visitas = new VisitaDAO().listarPorBitacora(idBitacora, idEstudiante);
        cmbVisita.removeAllItems();
        cmbVisita.addItem("-- Seleccionar Visita --");
        for (Visita v : visitas) {
            cmbVisita.addItem("Visita N° " + v.getNumeroVisita());
        }
    }

    /**
     * Renderiza dinámicamente el cuestionario de la visita seleccionada.
     * Implementa validación de fecha límite para habilitar o bloquear la edición.
     */
    private void mostrarVisita() {
        int idx = cmbVisita.getSelectedIndex();
        if (idx <= 0 || visitas == null) return;
        
        Visita v = visitas.get(idx - 1);
        panelDetalle.removeAll();
        camposRespuesta.clear();
        panelDetalle.setBorder(new EmptyBorder(20, 25, 20, 25));

        // Validación de Vigencia
        boolean esVencida = v.getFechaLimite() != null && new Date().after(v.getFechaLimite());

        if (esVencida) {
            JLabel lblAlerta = new JLabel("⚠️ VISITA VENCIDA: El plazo de entrega ha finalizado. Solo lectura habilitada.");
            lblAlerta.setForeground(new Color(180, 50, 50));
            lblAlerta.setFont(new Font("Segoe UI", Font.BOLD, 13));
            panelDetalle.add(lblAlerta);
            panelDetalle.add(Box.createRigidArea(new Dimension(0, 15)));
        }

        // Carga de Preguntas y Respuestas existentes
        PreguntaDAO pregDAO = new PreguntaDAO();
        RespuestaDAO respDAO = new RespuestaDAO();
        String idVisitaBase = v.getIdVisita().replace("_" + idEstudiante, "");
        List<Pregunta> preguntas = pregDAO.listarPorVisita(idVisitaBase);

        for (Pregunta p : preguntas) {
            panelDetalle.add(crearCardPregunta(p, idEstudiante, respDAO, esVencida));
            panelDetalle.add(Box.createRigidArea(new Dimension(0, 15)));
        }

        // Sección de Evidencias (Plantilla)
        panelDetalle.add(new JSeparator());
        panelDetalle.add(crearSeccionAdjuntos(v, esVencida));

        // Sección de Evaluación (Asesor)
        panelDetalle.add(new JSeparator());
        panelDetalle.add(crearSeccionRetroalimentacion(v));

        // Botón de Guardado
        if (!esVencida) {
            JButton btnGuardar = new JButton("GUARDAR MIS RESPUESTAS");
            btnGuardar.setBackground(AZUL_UDI);
            btnGuardar.setForeground(BLANCO);
            btnGuardar.setFont(new Font("Segoe UI", Font.BOLD, 13));
            btnGuardar.setPreferredSize(new Dimension(250, 45));
            btnGuardar.addActionListener(e -> guardarRespuestas(v));
            panelDetalle.add(Box.createRigidArea(new Dimension(0, 20)));
            panelDetalle.add(btnGuardar);
        }

        panelDetalle.revalidate();
        panelDetalle.repaint();
    }

    private JPanel crearCardPregunta(Pregunta p, long idEst, RespuestaDAO dao, boolean bloqueado) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(BLANCO);
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(230, 230, 230), 1),
            new EmptyBorder(15, 20, 15, 20)
        ));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblP = new JLabel(p.getNumero() + ". " + p.getTexto());
        lblP.setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        List<Respuesta> rList = dao.listarPorPreguntaYEstudiante(p.getIdPregunta(), idEst);
        String texto = rList.isEmpty() ? "" : rList.get(0).getRespuesta();
        
        JTextArea area = new JTextArea(texto);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(!bloqueado);
        area.setBackground(bloqueado ? new Color(245, 245, 245) : BLANCO);
        area.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(Color.LIGHT_GRAY), new EmptyBorder(10, 10, 10, 10)
        ));
        area.setPreferredSize(new Dimension(900, 80));
        area.putClientProperty("idPregunta", p.getIdPregunta());
        area.putClientProperty("idRespuesta", rList.isEmpty() ? null : rList.get(0).getIdRespuesta());

        card.add(lblP);
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(area);
        camposRespuesta.add(area);
        return card;
    }

    private JPanel crearSeccionAdjuntos(Visita v, boolean bloqueado) {
        JPanel pnl = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 15));
        pnl.setOpaque(false);
        pnl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lbl = new JLabel("EVIDENCIA ADJUNTA:");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        String nombreArch = v.getRutaPlantilla() != null ? new File(v.getRutaPlantilla()).getName() : "Sin archivo adjunto";
        JLabel lblRuta = new JLabel(nombreArch);
        
        JButton btn = new JButton("ADJUNTAR ARCHIVO (PDF/JPG)");
        btn.setEnabled(!bloqueado);
        btn.addActionListener(e -> adjuntarArchivo(v, lblRuta));

        pnl.add(lbl);
        pnl.add(lblRuta);
        pnl.add(btn);
        return pnl;
    }

    private JPanel crearSeccionRetroalimentacion(Visita v) {
        JPanel pnl = new JPanel();
        pnl.setLayout(new BoxLayout(pnl, BoxLayout.Y_AXIS));
        pnl.setOpaque(false);
        pnl.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnl.setBorder(new EmptyBorder(15, 0, 15, 0));

        JLabel lblR = new JLabel("RETROALIMENTACIÓN DEL ASESOR:");
        lblR.setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        JTextArea areaR = new JTextArea(v.getRetroalimentacion() != null ? v.getRetroalimentacion() : "Sin observaciones aún.");
        areaR.setEditable(false);
        areaR.setLineWrap(true);
        areaR.setOpaque(false);
        areaR.setFont(new Font("Segoe UI", Font.ITALIC, 12));

        JLabel lblN = new JLabel("CALIFICACIÓN: " + (v.getNota() > 0 ? v.getNota() : "Pendiente"));
        lblN.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblN.setForeground(AZUL_UDI);

        pnl.add(lblR);
        pnl.add(Box.createRigidArea(new Dimension(0, 10)));
        pnl.add(areaR);
        pnl.add(Box.createRigidArea(new Dimension(0, 10)));
        pnl.add(lblN);
        return pnl;
    }

    private void adjuntarArchivo(Visita v, JLabel lblRuta) {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter("Evidencias (PDF, Imágenes)", "pdf", "png", "jpg", "jpeg"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File fuente = fc.getSelectedFile();
            File destino = new File("plantillas/" + v.getIdVisita() + "_" + fuente.getName());
            destino.getParentFile().mkdirs();
            try {
                Files.copy(fuente.toPath(), destino.toPath(), StandardCopyOption.REPLACE_EXISTING);
                if (new VisitaDAO().actualizarPlantilla(v.getIdVisita(), destino.getAbsolutePath())) {
                    lblRuta.setText(fuente.getName());
                    JOptionPane.showMessageDialog(this, "Archivo de evidencia cargado.");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error al copiar archivo.");
            }
        }
    }

    private void guardarRespuestas(Visita v) {
        RespuestaDAO dao = new RespuestaDAO();
        int exito = 0;
        for (JTextArea campo : camposRespuesta) {
            String idPreg = (String) campo.getClientProperty("idPregunta");
            String idResp = (String) campo.getClientProperty("idRespuesta");
            String texto = campo.getText().trim();

            if (idResp != null) {
                if (dao.actualizar(new Respuesta(idResp, idPreg, idEstudiante, texto))) exito++;
            } else {
                String nuevoId = idPreg + "_" + idEstudiante;
                if (dao.crear(new Respuesta(nuevoId, idPreg, idEstudiante, texto))) {
                    campo.putClientProperty("idRespuesta", nuevoId);
                    exito++;
                }
            }
        }
        JOptionPane.showMessageDialog(this, "Se han guardado " + exito + " respuestas correctamente.");
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {
        cmbVisita = new JComboBox<>();
        lblBitacora = new JLabel();
        panelDetalle = new JPanel();
        panelDetalle.setLayout(new BoxLayout(panelDetalle, BoxLayout.Y_AXIS));
        panelDetalle.setBackground(FONDO_CLARO);
        scrollPanel = new JScrollPane(panelDetalle);
        cmbVisita.addActionListener(e -> mostrarVisita());
    }

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new VisitasEstudianteForm("BIT-001", 1005).setVisible(true));
    }

    private JComboBox<String> cmbVisita;
    private JLabel lblBitacora;
    private JPanel panelDetalle;
    private JScrollPane scrollPanel;
}