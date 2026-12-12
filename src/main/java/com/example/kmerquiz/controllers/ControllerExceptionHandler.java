
package com.example.kmerquiz.controllers;

import com.example.kmerquiz.services.exceptions.DuplicatedRessourceException;
import com.example.kmerquiz.services.exceptions.RessourceNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ControllerExceptionHandler {

    private static final Logger LOG =
            LoggerFactory.getLogger(ControllerExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleValidation(
            MethodArgumentNotValidException exception) {

        String detail = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .distinct()
                .collect(java.util.stream.Collectors.joining("; "));
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                detail.isBlank() ? "Validation failed" : detail
        );

        return ResponseEntity.badRequest().body(problem);
    }

    // Ressource déjà existante : HTTP 409
    @ExceptionHandler(DuplicatedRessourceException.class)
    public ResponseEntity<ProblemDetail> handleDuplicated(
            DuplicatedRessourceException exception,
            HttpServletRequest request) {

        LOG.warn("Ressource dupliquée : {} sur {}",
                exception.getMessage(),
                request.getRequestURI());

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                exception.getMessage()
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(problem);
    }

    // Ressource introuvable : HTTP 404
    @ExceptionHandler(RessourceNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleNotFound(
            RessourceNotFoundException exception,
            HttpServletRequest request) {

        LOG.warn("Ressource introuvable : {} sur {}",
                exception.getMessage(),
                request.getRequestURI());

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND,
                exception.getMessage()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(problem);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ProblemDetail> handleAccessDenied(
            AccessDeniedException exception,
            HttpServletRequest request) {

        LOG.warn("Accès refusé sur {} {}",
                request.getMethod(),
                request.getRequestURI());

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.FORBIDDEN,
                "Accès interdit"
        );

        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(problem);
    }

    // Erreur inattendue : HTTP 500
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleUnexpected(
            Exception exception,
            HttpServletRequest request) {

        String cid = MDC.get("correlationId");

        LOG.error("Erreur inattendue sur {} {}",
                request.getMethod(),
                request.getRequestURI(),
                exception);

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Erreur interne. Communiquez cet identifiant au support : " + cid
        );

        problem.setProperty("correlationId", cid);

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(problem);
    }
}
