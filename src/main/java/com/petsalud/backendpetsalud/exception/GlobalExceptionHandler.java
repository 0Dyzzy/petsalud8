package com.petsalud.backendpetsalud.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Locale;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> handleIllegalArgument(IllegalArgumentException ex, HttpServletRequest request) {
        String mensaje = ex.getMessage();
        String normalizado = mensaje != null ? mensaje.toLowerCase(Locale.ROOT) : "";
        boolean noEncontrado = normalizado.contains("no encontrad")
                || normalizado.contains("no fue encontrad")
                || normalizado.contains("no fueron encontrad");
        HttpStatus status = noEncontrado ? HttpStatus.NOT_FOUND : HttpStatus.BAD_REQUEST;
        return build(status, mensaje != null ? mensaje : status.getReasonPhrase(), request);
    }

    @ExceptionHandler({
            DateTimeParseException.class,
            MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class,
            HttpMessageNotReadableException.class
    })
    public ResponseEntity<ApiError> handleBadRequest(Exception ex, HttpServletRequest request) {
        String mensaje;
        if (ex instanceof DateTimeParseException) {
            mensaje = "Formato de fecha inválido. Use ISO-8601, por ejemplo 2026-12-20T10:30:00";
        } else if (ex instanceof MissingServletRequestParameterException missing) {
            mensaje = "Falta el parámetro requerido: " + missing.getParameterName();
        } else if (ex instanceof MethodArgumentTypeMismatchException mismatch) {
            mensaje = "Tipo de parámetro inválido: " + mismatch.getName();
        } else {
            mensaje = "Cuerpo de la solicitud inválido o mal formado";
        }
        return build(HttpStatus.BAD_REQUEST, mensaje, request);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> handleDataIntegrity(DataIntegrityViolationException ex, HttpServletRequest request) {
        String mensaje = "Conflicto de integridad de datos: el recurso está referenciado por otros registros o viola una restricción";
        return build(HttpStatus.CONFLICT, mensaje, request);
    }

    private ResponseEntity<ApiError> build(HttpStatus status, String message, HttpServletRequest request) {
        ApiError error = ApiError.builder()
                .timestamp(LocalDateTime.now())
                .status(status.value())
                .error(status.getReasonPhrase())
                .message(message)
                .path(request != null ? request.getRequestURI() : null)
                .build();
        return ResponseEntity.status(status).body(error);
    }
}
