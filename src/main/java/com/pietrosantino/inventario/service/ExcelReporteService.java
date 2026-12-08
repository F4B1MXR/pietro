package com.pietrosantino.inventario.service;

import com.pietrosantino.inventario.dto.FilaExistencia;
import com.pietrosantino.inventario.dto.FilaMovimiento;
import com.pietrosantino.inventario.dto.ReporteExistencias;
import com.pietrosantino.inventario.dto.ReporteMovimientos;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Genera los reportes en formato .xlsx.
 *
 * Los textos (incluidos los que digita el usuario, como observaciones) se escriben como celdas
 * de tipo texto: Excel nunca los interpreta como fórmulas. No se usa autoSizeColumn porque
 * depende de fuentes del sistema y falla en servidores sin entorno gráfico; los anchos son fijos.
 */
@Service
@RequiredArgsConstructor
public class ExcelReporteService {

    public static final String CONTENT_TYPE_XLSX =
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

    private static final int FILA_ENCABEZADO = 3;      // filas 0-2: título, filtros, generado por
    private static final Locale ES = Locale.forLanguageTag("es-PE");
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final MessageSource messageSource;

    // ------------------------------------------------------------------
    // Movimientos por rango de fechas
    // ------------------------------------------------------------------

    public byte[] movimientos(ReporteMovimientos r, String generadoPor) {
        try (XSSFWorkbook libro = new XSSFWorkbook(); ByteArrayOutputStream salida = new ByteArrayOutputStream()) {
            Estilos est = new Estilos(libro);
            Sheet hoja = libro.createSheet("Movimientos");

            String filtros = "Periodo: " + r.getDesde().format(FECHA) + " al " + r.getHasta().format(FECHA)
                    + "  |  Tipo: " + (r.getTipo() == null ? "Todos" : etiqueta("tipo." + r.getTipo().name()))
                    + "  |  Motivo: " + (r.getMotivo() == null ? "Todos" : etiqueta("motivo." + r.getMotivo().name()));
            cabeceraReporte(hoja, est, "Reporte de movimientos de inventario", filtros, generadoPor);

            String[] columnas = {"N.° mov.", "Fecha y hora", "Tipo", "Motivo", "Usuario", "Tienda destino",
                    "Código variación", "Modelo", "Talla", "Color", "Cantidad", "Observaciones"};
            int[] anchos = {10, 18, 11, 22, 24, 24, 24, 28, 8, 16, 11, 45};
            encabezados(hoja, est, columnas, anchos);

            int fila = FILA_ENCABEZADO + 1;
            for (FilaMovimiento f : r.getFilas()) {
                Row row = hoja.createRow(fila++);
                numero(row, 0, f.getIdMovimiento(), est.entero);
                fechaHora(row, 1, f.getFechaHora(), est.fechaHora);
                texto(row, 2, etiqueta("tipo." + f.getTipo().name()), est.texto);
                texto(row, 3, etiqueta("motivo." + f.getMotivo().name()), est.texto);
                texto(row, 4, f.getUsuario(), est.texto);
                texto(row, 5, f.getTienda(), est.texto);
                texto(row, 6, f.getCodigoVariacion(), est.texto);
                texto(row, 7, f.getModelo(), est.texto);
                texto(row, 8, f.getTalla(), est.texto);
                texto(row, 9, f.getColor(), est.texto);
                numero(row, 10, f.getCantidad(), est.entero);
                texto(row, 11, f.getObservaciones(), est.texto);
            }

            int ultimaFilaDatos = fila - 1;
            hoja.setAutoFilter(new CellRangeAddress(FILA_ENCABEZADO, Math.max(FILA_ENCABEZADO, ultimaFilaDatos),
                    0, columnas.length - 1));
            hoja.createFreezePane(0, FILA_ENCABEZADO + 1);

            fila++;   // línea en blanco antes de los totales
            fila = total(hoja, est, fila, "Movimientos distintos", r.getTotalMovimientos());
            fila = total(hoja, est, fila, "Unidades ingresadas", r.getUnidadesEntrada());
            fila = total(hoja, est, fila, "Unidades despachadas", r.getUnidadesSalida());
            total(hoja, est, fila, "Variación neta (entradas - salidas)", r.getVariacionNeta());

            libro.write(salida);
            return salida.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo generar el archivo Excel", e);
        }
    }

    // ------------------------------------------------------------------
    // Existencias
    // ------------------------------------------------------------------

    public byte[] existencias(ReporteExistencias r, String generadoPor) {
        try (XSSFWorkbook libro = new XSSFWorkbook(); ByteArrayOutputStream salida = new ByteArrayOutputStream()) {
            Estilos est = new Estilos(libro);
            Sheet hoja = libro.createSheet("Existencias");

            String filtros = "Modelo: " + (r.getModelo() == null ? "Todos" : r.getModelo())
                    + "  |  Talla: " + (r.getTalla() == null ? "Todas" : r.getTalla())
                    + "  |  Color: " + (r.getColor() == null ? "Todos" : r.getColor())
                    + "  |  " + (r.isSoloBajos() ? "Solo stock bajo" : "Todas las variantes");
            cabeceraReporte(hoja, est, "Reporte de existencias", filtros, generadoPor);

            String[] columnas = {"Código variación", "Código producto", "Modelo", "Categoría", "Talla", "Color",
                    "Stock actual", "Stock mínimo", "Estado"};
            int[] anchos = {24, 18, 28, 18, 8, 16, 13, 13, 14};
            encabezados(hoja, est, columnas, anchos);

            int fila = FILA_ENCABEZADO + 1;
            for (FilaExistencia f : r.getFilas()) {
                Row row = hoja.createRow(fila++);
                texto(row, 0, f.getCodigoVariacion(), est.texto);
                texto(row, 1, f.getCodigoProducto(), est.texto);
                texto(row, 2, f.getModelo(), est.texto);
                texto(row, 3, f.getCategoria(), est.texto);
                texto(row, 4, f.getTalla(), est.texto);
                texto(row, 5, f.getColor(), est.texto);
                numero(row, 6, f.getStockActual(), est.entero);
                numero(row, 7, f.getStockMinimo(), est.entero);
                texto(row, 8, estado(f), est.texto);
            }

            int ultimaFilaDatos = fila - 1;
            hoja.setAutoFilter(new CellRangeAddress(FILA_ENCABEZADO, Math.max(FILA_ENCABEZADO, ultimaFilaDatos),
                    0, columnas.length - 1));
            hoja.createFreezePane(0, FILA_ENCABEZADO + 1);

            fila++;
            fila = total(hoja, est, fila, "Variantes listadas", r.getTotalVariaciones());
            fila = total(hoja, est, fila, "Unidades en stock", r.getTotalUnidades());
            total(hoja, est, fila, "Variantes en alerta (stock <= mínimo)", r.getVariacionesEnAlerta());

            libro.write(salida);
            return salida.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo generar el archivo Excel", e);
        }
    }

    // ------------------------------------------------------------------
    // Utilidades
    // ------------------------------------------------------------------

    private String estado(FilaExistencia f) {
        if (f.getStockActual() == 0) return "Sin stock";
        return f.isStockBajo() ? "Stock bajo" : "OK";
    }

    private String etiqueta(String clave) {
        return messageSource.getMessage(clave, null, clave, ES);
    }

    private void cabeceraReporte(Sheet hoja, Estilos est, String titulo, String filtros, String generadoPor) {
        texto(hoja.createRow(0), 0, titulo + " - Pietro Santino", est.titulo);
        texto(hoja.createRow(1), 0, filtros, est.subtitulo);
        texto(hoja.createRow(2), 0, "Generado por " + generadoPor + " el "
                + LocalDateTime.now().format(FECHA_HORA), est.subtitulo);
    }

    private void encabezados(Sheet hoja, Estilos est, String[] columnas, int[] anchos) {
        Row row = hoja.createRow(FILA_ENCABEZADO);
        row.setHeightInPoints(22);
        for (int i = 0; i < columnas.length; i++) {
            texto(row, i, columnas[i], est.encabezado);
            hoja.setColumnWidth(i, anchos[i] * 256);   // unidades de 1/256 de carácter
        }
    }

    private int total(Sheet hoja, Estilos est, int fila, String etiqueta, double valor) {
        Row row = hoja.createRow(fila);
        texto(row, 0, etiqueta, est.totalEtiqueta);
        numero(row, 1, valor, est.totalNumero);
        return fila + 1;
    }

    private static void texto(Row row, int col, String valor, CellStyle estilo) {
        Cell c = row.createCell(col);
        c.setCellValue(valor == null ? "" : valor);   // siempre celda de texto, nunca fórmula
        c.setCellStyle(estilo);
    }

    private static void numero(Row row, int col, double valor, CellStyle estilo) {
        Cell c = row.createCell(col);
        c.setCellValue(valor);
        c.setCellStyle(estilo);
    }

    private static void fechaHora(Row row, int col, LocalDateTime valor, CellStyle estilo) {
        Cell c = row.createCell(col);
        if (valor != null) c.setCellValue(valor);
        c.setCellStyle(estilo);
    }

    /** Estilos creados una sola vez por libro (Excel limita la cantidad de estilos). */
    private static final class Estilos {
        final CellStyle titulo;
        final CellStyle subtitulo;
        final CellStyle encabezado;
        final CellStyle texto;
        final CellStyle entero;
        final CellStyle fechaHora;
        final CellStyle totalEtiqueta;
        final CellStyle totalNumero;

        Estilos(Workbook libro) {
            DataFormat formato = libro.createDataFormat();

            Font fuenteTitulo = libro.createFont();
            fuenteTitulo.setBold(true);
            fuenteTitulo.setFontHeightInPoints((short) 14);
            titulo = libro.createCellStyle();
            titulo.setFont(fuenteTitulo);

            Font fuenteSub = libro.createFont();
            fuenteSub.setItalic(true);
            fuenteSub.setColor(IndexedColors.GREY_50_PERCENT.getIndex());
            subtitulo = libro.createCellStyle();
            subtitulo.setFont(fuenteSub);

            Font fuenteEnc = libro.createFont();
            fuenteEnc.setBold(true);
            fuenteEnc.setColor(IndexedColors.WHITE.getIndex());
            encabezado = libro.createCellStyle();
            encabezado.setFont(fuenteEnc);
            encabezado.setFillForegroundColor(IndexedColors.GREY_80_PERCENT.getIndex());
            encabezado.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            encabezado.setAlignment(HorizontalAlignment.CENTER);
            encabezado.setVerticalAlignment(VerticalAlignment.CENTER);
            encabezado.setWrapText(true);

            texto = libro.createCellStyle();

            entero = libro.createCellStyle();
            entero.setDataFormat(formato.getFormat("#,##0"));

            fechaHora = libro.createCellStyle();
            fechaHora.setDataFormat(formato.getFormat("dd/mm/yyyy hh:mm"));
            fechaHora.setAlignment(HorizontalAlignment.LEFT);

            Font fuenteTotal = libro.createFont();
            fuenteTotal.setBold(true);
            totalEtiqueta = libro.createCellStyle();
            totalEtiqueta.setFont(fuenteTotal);
            totalNumero = libro.createCellStyle();
            totalNumero.setFont(fuenteTotal);
            totalNumero.setDataFormat(formato.getFormat("#,##0"));
        }
    }
}
