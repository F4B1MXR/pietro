package com.pietrosantino.inventario.controller;

import com.pietrosantino.inventario.dto.ReporteExistencias;
import com.pietrosantino.inventario.dto.ReporteMovimientos;
import com.pietrosantino.inventario.exception.OperacionInvalidaException;
import com.pietrosantino.inventario.model.enums.MotivoMovimiento;
import com.pietrosantino.inventario.model.enums.TipoMovimiento;
import com.pietrosantino.inventario.service.ExcelReporteService;
import com.pietrosantino.inventario.service.ReporteService;
import com.pietrosantino.inventario.service.UsuarioActual;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.time.LocalDate;

/**
 * Reportes del administrador: movimientos por rango de fechas y existencias, con exportación
 * a Excel. Protegido por la regla de URL /reportes/** y por @PreAuthorize.
 */
@Controller
@RequestMapping("/reportes")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class ReporteController {

    private final ReporteService reporteService;
    private final ExcelReporteService excelService;
    private final UsuarioActual usuarioActual;

    @GetMapping
    public String indice() {
        return "reportes/indice";
    }

    // ---------------- Movimientos por rango de fechas ----------------

    @GetMapping("/movimientos")
    public String movimientos(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(required = false) TipoMovimiento tipo,
            @RequestParam(required = false) MotivoMovimiento motivo,
            Model model) {

        LocalDate fin = (hasta != null) ? hasta : LocalDate.now();
        LocalDate inicio = (desde != null) ? desde : fin.withDayOfMonth(1);   // por defecto: el mes en curso

        model.addAttribute("desde", inicio);
        model.addAttribute("hasta", fin);
        model.addAttribute("tipo", tipo);
        model.addAttribute("motivo", motivo);
        model.addAttribute("tipos", TipoMovimiento.values());
        model.addAttribute("motivos", MotivoMovimiento.values());

        try {
            model.addAttribute("reporte", reporteService.movimientos(inicio, fin, tipo, motivo));
        } catch (OperacionInvalidaException e) {
            model.addAttribute("error", e.getMessage());   // la pantalla muestra el filtro y el aviso
        }
        return "reportes/movimientos";
    }

    @GetMapping("/movimientos/excel")
    public ResponseEntity<byte[]> movimientosExcel(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(required = false) TipoMovimiento tipo,
            @RequestParam(required = false) MotivoMovimiento motivo,
            Principal principal) {

        LocalDate fin = (hasta != null) ? hasta : LocalDate.now();
        LocalDate inicio = (desde != null) ? desde : fin.withDayOfMonth(1);

        ReporteMovimientos reporte = reporteService.movimientos(inicio, fin, tipo, motivo);
        byte[] archivo = excelService.movimientos(reporte, usuarioActual.de(principal).getNombre());
        return descarga(archivo, "movimientos_" + inicio + "_a_" + fin + ".xlsx");
    }

    // ---------------- Existencias ----------------

    @GetMapping("/existencias")
    public String existencias(@RequestParam(required = false) String modelo,
                              @RequestParam(required = false) String talla,
                              @RequestParam(required = false) String color,
                              @RequestParam(defaultValue = "false") boolean soloBajos,
                              Model model) {
        ReporteExistencias reporte = reporteService.existencias(modelo, talla, color, soloBajos);
        model.addAttribute("reporte", reporte);
        model.addAttribute("modelo", reporte.getModelo());
        model.addAttribute("talla", reporte.getTalla());
        model.addAttribute("color", reporte.getColor());
        model.addAttribute("soloBajos", soloBajos);
        return "reportes/existencias";
    }

    @GetMapping("/existencias/excel")
    public ResponseEntity<byte[]> existenciasExcel(@RequestParam(required = false) String modelo,
                                                   @RequestParam(required = false) String talla,
                                                   @RequestParam(required = false) String color,
                                                   @RequestParam(defaultValue = "false") boolean soloBajos,
                                                   Principal principal) {
        ReporteExistencias reporte = reporteService.existencias(modelo, talla, color, soloBajos);
        byte[] archivo = excelService.existencias(reporte, usuarioActual.de(principal).getNombre());
        return descarga(archivo, "existencias_" + LocalDate.now() + ".xlsx");
    }

    private ResponseEntity<byte[]> descarga(byte[] contenido, String nombreArchivo) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(nombreArchivo, StandardCharsets.UTF_8).build().toString())
                .contentType(MediaType.parseMediaType(ExcelReporteService.CONTENT_TYPE_XLSX))
                .cacheControl(CacheControl.noStore())      // datos internos: que no queden en caché
                .contentLength(contenido.length)
                .body(contenido);
    }
}
