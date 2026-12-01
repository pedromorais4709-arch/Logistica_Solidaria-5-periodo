package com.logisticasolidaria.Config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.UUID;

/**
 * Trata erros: registra o detalhe completo no log (com um código de rastreio)
 * e mostra ao usuário apenas uma mensagem genérica + o código.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(NoResourceFoundException.class)
    public String naoEncontrado(HttpServletRequest request, HttpServletResponse response) {
        log.warn("Recurso não encontrado: {} {}", request.getMethod(), request.getRequestURI());
        response.setStatus(HttpStatus.NOT_FOUND.value());
        return "error/404";
    }

    @ExceptionHandler(Exception.class)
    public String erro(Exception ex, HttpServletRequest request, HttpServletResponse response, Model model) {
        // Erros do cliente (400, 405, 415...) mantêm o status correto e não viram 500
        if (ex instanceof ErrorResponse er && er.getStatusCode().is4xxClientError()) {
            log.warn("Requisição inválida ({}): {} {} - {}", er.getStatusCode().value(),
                    request.getMethod(), request.getRequestURI(), ex.getClass().getSimpleName());
            response.setStatus(er.getStatusCode().value());
            return "error";
        }
        String codigo = UUID.randomUUID().toString().substring(0, 8);
        log.error("Erro inesperado [codigo={}] em {} {}", codigo,
                request.getMethod(), request.getRequestURI(), ex);
        response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
        model.addAttribute("codigo", codigo);
        return "error/500";
    }
}
