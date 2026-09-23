package cz.doghotel.customer.controller;

import cz.doghotel.customer.service.CustomerNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.URI;
import java.time.Instant;

/**
 * Globální handler — každá chyba skončí jako RFC 9457 ProblemDetail.
 * <ul>
 *   <li>Standardní chyby Spring MVC (validace 400, 404 route, 405, 415…) řeší zděděný
 *       {@link ResponseEntityExceptionHandler} se správnými statusy.</li>
 *   <li>Doménové chyby mají vlastní handler.</li>
 *   <li>Security výjimky se propouštějí dál, aby je Spring Security přeložil na 401/403.</li>
 *   <li>Cokoli dalšího podchytí {@link #handleUnexpected} jako 500 — detail výjimky
 *       se jen loguje, klientovi se nevrací.</li>
 * </ul>
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final String ERROR_TYPE_BASE = "https://doghotel.cz/errors/";

    @ExceptionHandler(CustomerNotFoundException.class)
    public ProblemDetail handleNotFound(CustomerNotFoundException ex, HttpServletRequest request) {
        return problem(HttpStatus.NOT_FOUND, ex.getMessage(), "customer-not-found",
            "Customer Not Found", "CUSTOMER_NOT_FOUND", request);
    }

    /** Nechá Spring Security vrátit 401/403 místo toho, aby je spolkl catch-all na 500. */
    @ExceptionHandler({AccessDeniedException.class, AuthenticationException.class})
    public void rethrowSecurity(RuntimeException ex) {
        throw ex;
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex, HttpServletRequest request) {
        log.error("Neočekávaná chyba při zpracování {} {}", request.getMethod(), request.getRequestURI(), ex);
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "Došlo k neočekávané chybě.", "internal-error",
            "Internal Server Error", "INTERNAL_ERROR", request);
    }

    private static ProblemDetail problem(HttpStatus status, String detail, String type, String title,
                                         String errorCode, HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setType(URI.create(ERROR_TYPE_BASE + type));
        problem.setTitle(title);
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("errorCode", errorCode);
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }
}
