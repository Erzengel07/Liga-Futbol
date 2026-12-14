package com.ligabolivar.persistencia;

import com.ligabolivar.modelo.Actuacion;
import com.ligabolivar.modelo.Equipo;
import com.ligabolivar.modelo.Fase;
import com.ligabolivar.modelo.Grupo;
import com.ligabolivar.modelo.Jugador;
import com.ligabolivar.modelo.Partido;
import com.ligabolivar.modelo.RegistroPosicion;
import com.ligabolivar.modelo.Torneo;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;

/**
 * Genera reportes PDF para tablas de posiciones de grupos y fichas técnicas individuales.
 */
public class GeneradorPdf {

    private static final Color COLOR_PRIMARIO = new Color(30, 58, 95);
    private static final Color COLOR_CLASIFICADO = new Color(232, 245, 233);
    private static final Color COLOR_FILA_ALT = new Color(245, 247, 250);

    private static final Font F_TITULO = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, COLOR_PRIMARIO);
    private static final Font F_SUBTITULO = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, Color.DARK_GRAY);
    private static final Font F_SECCION = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, COLOR_PRIMARIO);
    private static final Font F_TH = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9.5f, Color.WHITE);
    private static final Font F_TD = FontFactory.getFont(FontFactory.HELVETICA, 9.5f, Color.BLACK);
    private static final Font F_TD_BOLD = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9.5f, Color.BLACK);
    private static final Font F_NOTA = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 8.5f, Color.GRAY);

    /**
     * Exporta la tabla de posiciones ordenada de un grupo en formato PDF.
     */
    public void exportarTablaGrupo(Torneo torneo, Grupo grupo, String rutaPdf) throws IOException {
        if (torneo == null || grupo == null) {
            throw new IllegalArgumentException("El torneo y el grupo son obligatorios.");
        }
        prepararCarpeta(rutaPdf);

        Document doc = new Document(PageSize.LETTER, 36, 36, 40, 36);
        try (FileOutputStream fos = new FileOutputStream(rutaPdf)) {
            PdfWriter.getInstance(doc, fos);
            doc.open();

            Paragraph titulo = new Paragraph("Liga de Fútbol de Bolívar", F_TITULO);
            titulo.setAlignment(Element.ALIGN_CENTER);
            doc.add(titulo);

            Paragraph subtitulo = new Paragraph(
                    torneo.getNombre() + " - Tabla de Posiciones (" + grupo + ")", F_SUBTITULO);
            subtitulo.setAlignment(Element.ALIGN_CENTER);
            subtitulo.setSpacingAfter(4);
            doc.add(subtitulo);

            Paragraph fecha = new Paragraph("Fecha de generación: " + LocalDate.now(), F_NOTA);
            fecha.setAlignment(Element.ALIGN_CENTER);
            fecha.setSpacingAfter(14);
            doc.add(fecha);

            PdfPTable tabla = new PdfPTable(new float[]{1f, 4f, 1f, 1f, 1f, 1f, 1f, 1f, 1.2f, 1.2f});
            tabla.setWidthPercentage(100);
            String[] headers = {"Pos", "Equipo", "PJ", "PG", "PE", "PP", "GF", "GC", "DG", "Pts"};
            for (String h : headers) {
                tabla.addCell(celdaEncabezado(h));
            }

            List<RegistroPosicion> registros = grupo.ordenarTabla();
            for (int i = 0; i < registros.size(); i++) {
                RegistroPosicion r = registros.get(i);
                Color fondo = (i < 2) ? COLOR_CLASIFICADO : ((i % 2 == 1) ? COLOR_FILA_ALT : Color.WHITE);
                tabla.addCell(celdaDato(String.valueOf(i + 1), Element.ALIGN_CENTER, fondo, i < 2));
                tabla.addCell(celdaDato(r.getEquipo().getNombre(), Element.ALIGN_LEFT, fondo, i < 2));
                tabla.addCell(celdaDato(String.valueOf(r.getPartidosJugados()), Element.ALIGN_CENTER, fondo, false));
                tabla.addCell(celdaDato(String.valueOf(r.getVictorias()), Element.ALIGN_CENTER, fondo, false));
                tabla.addCell(celdaDato(String.valueOf(r.getEmpates()), Element.ALIGN_CENTER, fondo, false));
                tabla.addCell(celdaDato(String.valueOf(r.getDerrotas()), Element.ALIGN_CENTER, fondo, false));
                tabla.addCell(celdaDato(String.valueOf(r.getGolesFavor()), Element.ALIGN_CENTER, fondo, false));
                tabla.addCell(celdaDato(String.valueOf(r.getGolesContra()), Element.ALIGN_CENTER, fondo, false));
                tabla.addCell(celdaDato(String.valueOf(r.getDiferenciaGol()), Element.ALIGN_CENTER, fondo, false));
                tabla.addCell(celdaDato(String.valueOf(r.getPuntos()), Element.ALIGN_CENTER, fondo, true));
            }
            doc.add(tabla);

            Paragraph nota = new Paragraph(
                    "Los dos primeros equipos de la tabla clasifican a la fase eliminatoria.", F_NOTA);
            nota.setSpacingBefore(10);
            doc.add(nota);
            doc.close();
        } catch (DocumentException ex) {
            throw new IOException("Error al construir el PDF de tabla de posiciones: " + ex.getMessage(), ex);
        }
    }

    /**
     * Exporta la ficha técnica y el historial estadístico completo de un jugador en formato PDF.
     */
    public void exportarEstadisticasJugador(Torneo torneo, Equipo equipo, Jugador jugador, String rutaPdf)
            throws IOException {
        if (torneo == null || equipo == null || jugador == null) {
            throw new IllegalArgumentException("Torneo, equipo y jugador son obligatorios.");
        }
        prepararCarpeta(rutaPdf);

        Document doc = new Document(PageSize.LETTER, 36, 36, 40, 36);
        try (FileOutputStream fos = new FileOutputStream(rutaPdf)) {
            PdfWriter.getInstance(doc, fos);
            doc.open();

            Paragraph titulo = new Paragraph("Liga de Fútbol de Bolívar", F_TITULO);
            titulo.setAlignment(Element.ALIGN_CENTER);
            doc.add(titulo);

            Paragraph subtitulo = new Paragraph(
                    torneo.getNombre() + " - Ficha Técnica y Estadísticas del Jugador", F_SUBTITULO);
            subtitulo.setAlignment(Element.ALIGN_CENTER);
            subtitulo.setSpacingAfter(12);
            doc.add(subtitulo);

            doc.add(crearTablaFichaTecnica(equipo, jugador));

            Paragraph secTotales = new Paragraph("Resumen Acumulado en el Torneo", F_SECCION);
            secTotales.setSpacingBefore(12);
            secTotales.setSpacingAfter(6);
            doc.add(secTotales);

            PdfPTable tablaTotales = new PdfPTable(4);
            tablaTotales.setWidthPercentage(100);
            for (String h : new String[]{"Goles", "Asistencias", "Tarjetas Amarillas", "Tarjetas Rojas"}) {
                tablaTotales.addCell(celdaEncabezado(h));
            }
            tablaTotales.addCell(celdaDato(String.valueOf(jugador.getGolesTotales()), Element.ALIGN_CENTER, Color.WHITE, true));
            tablaTotales.addCell(celdaDato(String.valueOf(jugador.getAsistenciasTotales()), Element.ALIGN_CENTER, Color.WHITE, true));
            tablaTotales.addCell(celdaDato(String.valueOf(jugador.getAmarillasTotales()), Element.ALIGN_CENTER, Color.WHITE, true));
            tablaTotales.addCell(celdaDato(String.valueOf(jugador.getRojasTotales()), Element.ALIGN_CENTER, Color.WHITE, true));
            doc.add(tablaTotales);

            Paragraph secFases = new Paragraph("Acumulado por Fase", F_SECCION);
            secFases.setSpacingBefore(12);
            secFases.setSpacingAfter(6);
            doc.add(secFases);

            PdfPTable tablaFases = new PdfPTable(new float[]{3f, 1f, 1.2f, 1.2f, 1f});
            tablaFases.setWidthPercentage(100);
            for (String h : new String[]{"Fase", "Goles", "Asistencias", "Amarillas", "Rojas"}) {
                tablaFases.addCell(celdaEncabezado(h));
            }
            List<Fase> fases = torneo.getFases();
            if (fases.isEmpty()) {
                PdfPCell vacia = celdaDato("Sin fases registradas.", Element.ALIGN_CENTER, Color.WHITE, false);
                vacia.setColspan(5);
                tablaFases.addCell(vacia);
            } else {
                for (int i = 0; i < fases.size(); i++) {
                    Fase f = fases.get(i);
                    Actuacion acum = torneo.obtenerEstadisticasJugadorPorFase(jugador, f);
                    Color fondo = (i % 2 == 1) ? COLOR_FILA_ALT : Color.WHITE;
                    tablaFases.addCell(celdaDato(f.getNombre(), Element.ALIGN_LEFT, fondo, false));
                    tablaFases.addCell(celdaDato(String.valueOf(acum.getGoles()), Element.ALIGN_CENTER, fondo, false));
                    tablaFases.addCell(celdaDato(String.valueOf(acum.getAsistencias()), Element.ALIGN_CENTER, fondo, false));
                    tablaFases.addCell(celdaDato(String.valueOf(acum.getAmarillas()), Element.ALIGN_CENTER, fondo, false));
                    tablaFases.addCell(celdaDato(String.valueOf(acum.getRojas()), Element.ALIGN_CENTER, fondo, false));
                }
            }
            doc.add(tablaFases);

            Paragraph secPartidos = new Paragraph("Detalle Discriminado por Partido", F_SECCION);
            secPartidos.setSpacingBefore(12);
            secPartidos.setSpacingAfter(6);
            doc.add(secPartidos);

            PdfPTable tablaPartidos = new PdfPTable(new float[]{2f, 3.2f, 1f, 1.1f, 1.1f, 1f});
            tablaPartidos.setWidthPercentage(100);
            for (String h : new String[]{"Fase", "Partido", "Goles", "Asist.", "Amarillas", "Rojas"}) {
                tablaPartidos.addCell(celdaEncabezado(h));
            }

            int filas = 0;
            for (Fase f : fases) {
                for (Partido p : f.getPartidos()) {
                    if (!p.isJugado()) {
                        continue;
                    }
                    for (Actuacion a : p.getActuaciones()) {
                        if (a.getJugador().equals(jugador)) {
                            Color fondo = (filas % 2 == 1) ? COLOR_FILA_ALT : Color.WHITE;
                            tablaPartidos.addCell(celdaDato(f.getNombre(), Element.ALIGN_LEFT, fondo, false));
                            tablaPartidos.addCell(celdaDato(p.toString(), Element.ALIGN_LEFT, fondo, false));
                            tablaPartidos.addCell(celdaDato(String.valueOf(a.getGoles()), Element.ALIGN_CENTER, fondo, false));
                            tablaPartidos.addCell(celdaDato(String.valueOf(a.getAsistencias()), Element.ALIGN_CENTER, fondo, false));
                            tablaPartidos.addCell(celdaDato(String.valueOf(a.getAmarillas()), Element.ALIGN_CENTER, fondo, false));
                            tablaPartidos.addCell(celdaDato(String.valueOf(a.getRojas()), Element.ALIGN_CENTER, fondo, false));
                            filas++;
                        }
                    }
                }
            }
            if (filas == 0) {
                PdfPCell vacia = celdaDato("Sin actuaciones registradas en partidos.", Element.ALIGN_CENTER, Color.WHITE, false);
                vacia.setColspan(6);
                tablaPartidos.addCell(vacia);
            }
            doc.add(tablaPartidos);
            doc.close();
        } catch (DocumentException ex) {
            throw new IOException("Error al construir el PDF del jugador: " + ex.getMessage(), ex);
        }
    }

    private PdfPTable crearTablaFichaTecnica(Equipo equipo, Jugador jugador) {
        PdfPTable ficha = new PdfPTable(new float[]{1.4f, 3.2f, 1.2f});
        ficha.setWidthPercentage(100);

        ficha.addCell(crearCeldaImagen(jugador.getRutaFotografia(), "Sin fotografía", 72, 72));

        PdfPCell datos = new PdfPCell();
        datos.setPadding(8);
        datos.addElement(new Paragraph("Nombre: " + jugador.getNombre(), F_TD_BOLD));
        datos.addElement(new Paragraph("Cédula: " + jugador.getCedula(), F_TD));
        datos.addElement(new Paragraph("Fecha de nacimiento: " + jugador.getFechaNacimiento(), F_TD));
        datos.addElement(new Paragraph("Posición: " + jugador.getPosicion() + "  |  Camiseta: #" + jugador.getNumeroCamiseta(), F_TD));
        datos.addElement(new Paragraph("Equipo: " + equipo.getNombre(), F_TD_BOLD));
        ficha.addCell(datos);

        ficha.addCell(crearCeldaImagen(equipo.getRutaEscudo(), "Sin escudo", 64, 64));
        return ficha;
    }

    private PdfPCell crearCeldaImagen(String ruta, String textoFallback, float anchoMax, float altoMax) {
        PdfPCell celda = new PdfPCell();
        celda.setHorizontalAlignment(Element.ALIGN_CENTER);
        celda.setVerticalAlignment(Element.ALIGN_MIDDLE);
        celda.setPadding(6);

        if (ruta != null && !ruta.trim().isEmpty()) {
            File f = new File(ruta);
            if (f.exists() && f.isFile()) {
                try {
                    Image img = Image.getInstance(ruta);
                    img.scaleToFit(anchoMax, altoMax);
                    img.setAlignment(Element.ALIGN_CENTER);
                    celda.addElement(img);
                    return celda;
                } catch (Exception ignored) {
                    // Si el formato de imagen no es compatible con PDF, se muestra el texto alternativo.
                }
            }
        }
        Phrase p = new Phrase(textoFallback, F_NOTA);
        celda.setPhrase(p);
        return celda;
    }

    private PdfPCell celdaEncabezado(String texto) {
        PdfPCell c = new PdfPCell(new Phrase(texto, F_TH));
        c.setBackgroundColor(COLOR_PRIMARIO);
        c.setHorizontalAlignment(Element.ALIGN_CENTER);
        c.setVerticalAlignment(Element.ALIGN_MIDDLE);
        c.setPadding(6);
        return c;
    }

    private PdfPCell celdaDato(String texto, int alineacion, Color fondo, boolean negrita) {
        PdfPCell c = new PdfPCell(new Phrase(texto, negrita ? F_TD_BOLD : F_TD));
        c.setBackgroundColor(fondo);
        c.setHorizontalAlignment(alineacion);
        c.setVerticalAlignment(Element.ALIGN_MIDDLE);
        c.setPadding(5);
        return c;
    }

    private void prepararCarpeta(String rutaPdf) throws IOException {
        if (rutaPdf == null || rutaPdf.trim().isEmpty()) {
            throw new IllegalArgumentException("La ruta del archivo PDF es obligatoria.");
        }
        Path destino = Paths.get(rutaPdf);
        Path padre = destino.getParent();
        if (padre != null) {
            Files.createDirectories(padre);
        }
    }
}
