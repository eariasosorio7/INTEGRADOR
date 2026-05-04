package p_integrador.servicio;

import com.itextpdf.kernel.pdf.*;
import com.itextpdf.layout.*;
import com.itextpdf.layout.element.*;
import com.itextpdf.layout.properties.*;
import com.itextpdf.kernel.font.*;
import com.itextpdf.io.font.constants.StandardFonts;

public class ReporteService {

    public static String generarReporteBitacora(p_integrador.modelo.Bitacora bitacora, p_integrador.modelo.Usuario estudiante) {
        String ruta = "reportes/bitacora_" + bitacora.getIdBitacora() + 
            (estudiante != null ? "_" + estudiante.getIdUsuario() : "") + ".pdf";
        new java.io.File("reportes").mkdirs();

        try {
            PdfWriter writer = new PdfWriter(ruta);
            PdfDocument pdf = new PdfDocument(writer);
            Document doc = new Document(pdf);

            PdfFont fontBold = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
            PdfFont fontNormal = PdfFontFactory.createFont(StandardFonts.HELVETICA);

            doc.add(new Paragraph("SISTEMA BITÁCORA DIGITAL - UDI")
                .setFont(fontBold).setFontSize(18)
                .setTextAlignment(TextAlignment.CENTER)
                .setFontColor(new com.itextpdf.kernel.colors.DeviceRgb(0, 51, 102)));

            doc.add(new Paragraph("REPORTE DE BITÁCORA")
                .setFont(fontBold).setFontSize(14)
                .setTextAlignment(TextAlignment.CENTER));

            doc.add(new Paragraph("\n"));

            doc.add(new Paragraph("Bitácora: " + bitacora.getIdBitacora()).setFont(fontBold));
            doc.add(new Paragraph("Práctica: " + bitacora.getIdPractica()).setFont(fontNormal));
            doc.add(new Paragraph("Fecha límite: " + bitacora.getFechaLimite()).setFont(fontNormal));
            doc.add(new Paragraph("Estado: " + bitacora.getEstado()).setFont(fontNormal));

            if (bitacora.getIdAsesor() > 0) {
                p_integrador.dao.UsuarioDAO uDAO = new p_integrador.dao.UsuarioDAO();
                p_integrador.modelo.Usuario asesor = uDAO.buscarPorId(bitacora.getIdAsesor());
                if (asesor != null) {
                    doc.add(new Paragraph("Asesor: " + asesor.getNombre1() + " " +
                        asesor.getApellido1()).setFont(fontNormal));
                }
            }

            if (estudiante != null) {
                doc.add(new Paragraph("Estudiante: " + estudiante.getNombre1() + " " +
                    estudiante.getApellido1() + " - CC: " + estudiante.getIdUsuario())
                    .setFont(fontNormal));
            }

            doc.add(new Paragraph("\n"));

            p_integrador.dao.VisitaDAO vDAO = new p_integrador.dao.VisitaDAO();
            java.util.List<p_integrador.modelo.Visita> visitas = vDAO.listarVisitasBase(bitacora.getIdBitacora());

            for (p_integrador.modelo.Visita v : visitas) {
                doc.add(new Paragraph("VISITA N° " + v.getNumeroVisita())
                    .setFont(fontBold).setFontSize(12)
                    .setFontColor(new com.itextpdf.kernel.colors.DeviceRgb(0, 51, 102)));
                doc.add(new LineSeparator(new com.itextpdf.kernel.pdf.canvas.draw.SolidLine()));

                p_integrador.dao.PreguntaDAO pregDAO = new p_integrador.dao.PreguntaDAO();
                p_integrador.dao.RespuestaDAO respDAO = new p_integrador.dao.RespuestaDAO();
                java.util.List<p_integrador.modelo.Pregunta> preguntas = pregDAO.listarPorVisita(v.getIdVisita());

                for (p_integrador.modelo.Pregunta p : preguntas) {
                    doc.add(new Paragraph(p.getNumero() + ". " + p.getTexto())
                        .setFont(fontBold).setFontSize(11));
                    java.util.List<p_integrador.modelo.Respuesta> respuestas = estudiante != null ?
                        respDAO.listarPorPreguntaYEstudiante(p.getIdPregunta(), estudiante.getIdUsuario()) :
                        respDAO.listarPorPregunta(p.getIdPregunta());
                    String resp = respuestas.isEmpty() ? "Sin respuesta" : respuestas.get(0).getRespuesta();
                    doc.add(new Paragraph(resp).setFont(fontNormal).setFontSize(10).setMarginLeft(20));
                }

                // Retroalimentacion y nota de la visita del estudiante
                if (estudiante != null) {
                    java.util.List<p_integrador.modelo.Visita> visitasEst = vDAO.listarPorBitacora(
                        bitacora.getIdBitacora(), estudiante.getIdUsuario());
                    for (p_integrador.modelo.Visita ve : visitasEst) {
                        if (ve.getNumeroVisita() == v.getNumeroVisita()) {
                            doc.add(new Paragraph("Retroalimentación: " +
                                (ve.getRetroalimentacion() != null ? ve.getRetroalimentacion() : "Sin retroalimentación"))
                                .setFont(fontNormal));
                            doc.add(new Paragraph("Nota: " + (ve.getNota() > 0 ? ve.getNota() : "Sin calificar"))
                                .setFont(fontBold));
                            break;
                        }
                    }
                } else {
                    doc.add(new Paragraph("Retroalimentación: " +
                        (v.getRetroalimentacion() != null ? v.getRetroalimentacion() : "Sin retroalimentación"))
                        .setFont(fontNormal));
                    doc.add(new Paragraph("Nota: " + (v.getNota() > 0 ? v.getNota() : "Sin calificar"))
                        .setFont(fontBold));
                }
                doc.add(new Paragraph("\n"));
            }

            doc.close();
            return ruta;

        } catch (Exception e) {
            System.err.println("Error al generar reporte: " + e.getMessage());
            return null;
        }
    }

    public static String generarReporteEstudiante(p_integrador.modelo.Usuario estudiante) {
        String ruta = "reportes/estudiante_" + estudiante.getIdUsuario() + ".pdf";
        new java.io.File("reportes").mkdirs();

        try {
            PdfWriter writer = new PdfWriter(ruta);
            PdfDocument pdf = new PdfDocument(writer);
            Document doc = new Document(pdf);

            PdfFont fontBold = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
            PdfFont fontNormal = PdfFontFactory.createFont(StandardFonts.HELVETICA);

            doc.add(new Paragraph("SISTEMA BITÁCORA DIGITAL - UDI")
                .setFont(fontBold).setFontSize(18)
                .setTextAlignment(TextAlignment.CENTER)
                .setFontColor(new com.itextpdf.kernel.colors.DeviceRgb(0, 51, 102)));

            doc.add(new Paragraph("REPORTE DE ESTUDIANTE")
                .setFont(fontBold).setFontSize(14)
                .setTextAlignment(TextAlignment.CENTER));

            doc.add(new Paragraph("\n"));

            doc.add(new Paragraph("Estudiante: " + estudiante.getNombre1() + " " +
                estudiante.getApellido1()).setFont(fontBold));
            doc.add(new Paragraph("Cédula: " + estudiante.getIdUsuario()).setFont(fontNormal));
            doc.add(new Paragraph("Correo: " + estudiante.getCorreo()).setFont(fontNormal));
            doc.add(new Paragraph("Grupo: " + estudiante.getGrupo()).setFont(fontNormal));
            doc.add(new Paragraph("\n"));

            p_integrador.dao.VisitaDAO vDAO = new p_integrador.dao.VisitaDAO();
            java.util.List<String> idsBitacoras = vDAO.listarBitacorasDeEstudiante(estudiante.getIdUsuario());
            p_integrador.dao.BitacoraDAO bDAO = new p_integrador.dao.BitacoraDAO();

            for (String idBit : idsBitacoras) {
                p_integrador.modelo.Bitacora b = bDAO.buscarPorId(idBit);
                if (b == null) continue;

                doc.add(new Paragraph("BITÁCORA: " + b.getIdBitacora())
                    .setFont(fontBold).setFontSize(12)
                    .setFontColor(new com.itextpdf.kernel.colors.DeviceRgb(0, 51, 102)));
                doc.add(new LineSeparator(new com.itextpdf.kernel.pdf.canvas.draw.SolidLine()));
                doc.add(new Paragraph("Práctica: " + b.getIdPractica()).setFont(fontNormal));
                doc.add(new Paragraph("Estado: " + b.getEstado()).setFont(fontNormal));

                java.util.List<p_integrador.modelo.Visita> visitas = vDAO.listarPorBitacora(idBit, estudiante.getIdUsuario());
                for (p_integrador.modelo.Visita v : visitas) {
                    doc.add(new Paragraph("Visita " + v.getNumeroVisita() +
                        " - Nota: " + (v.getNota() > 0 ? v.getNota() : "Sin calificar"))
                        .setFont(fontNormal).setMarginLeft(10));
                }
                doc.add(new Paragraph("\n"));
            }

            doc.close();
            return ruta;

        } catch (Exception e) {
            System.err.println("Error al generar reporte: " + e.getMessage());
            return null;
        }
    }
}