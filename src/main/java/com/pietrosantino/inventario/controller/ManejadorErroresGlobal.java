package com.pietrosantino.inventario.controller;

import com.pietrosantino.inventario.exception.InventarioException;
import com.pietrosantino.inventario.exception.RecursoNoEncontradoException;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * Red de seguridad: errores de negocio que un controlador no capturó (p. ej. abrir
 * /productos/999). Los formularios gestionan sus propios errores y no llegan aquí.
 */
@ControllerAdvice
public class ManejadorErroresGlobal {

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public String noEncontrado(RecursoNoEncontradoException e, Model model, HttpServletResponse response) {
        return vista(HttpStatus.NOT_FOUND, e.getMessage(), model, response);
    }

    @ExceptionHandler(InventarioException.class)
    public String negocio(InventarioException e, Model model, HttpServletResponse response) {
        return vista(HttpStatus.BAD_REQUEST, e.getMessage(), model, response);
    }

    @ExceptionHandler(ConcurrencyFailureException.class)
    public String concurrencia(ConcurrencyFailureException e, Model model, HttpServletResponse response) {
        return vista(HttpStatus.CONFLICT,
                "El inventario está siendo modificado por otro usuario. Intente nuevamente.", model, response);
    }

    private String vista(HttpStatus estado, String mensaje, Model model, HttpServletResponse response) {
        response.setStatus(estado.value());
        model.addAttribute("estado", estado.value());
        model.addAttribute("mensaje", mensaje);
        return "error/negocio";
    }
}
