package com.prisme.shared.web;

import com.prisme.shared.domain.BusinessRuleViolationException;
import com.prisme.shared.domain.OperationNotPermittedException;
import com.prisme.shared.domain.ResourceNotFoundException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Translates exceptions into RFC 9457 Problem Details responses. Controllers never build error responses themselves.
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    static final String CODE_PROPERTY = "code";
    static final String ERRORS_PROPERTY = "errors";

    @ExceptionHandler(ResourceNotFoundException.class)
    ProblemDetail handleNotFound(ResourceNotFoundException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler(BusinessRuleViolationException.class)
    ProblemDetail handleBusinessRuleViolation(BusinessRuleViolationException exception) {
        ProblemDetail problem =
                ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_CONTENT, exception.getMessage());
        problem.setTitle("Règle métier non respectée");
        problem.setProperty(CODE_PROPERTY, exception.getCode());
        return problem;
    }

    @ExceptionHandler(OperationNotPermittedException.class)
    ProblemDetail handleForbidden(OperationNotPermittedException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, exception.getMessage());
    }

    /** Spring Security only provides an English message. */
    @ExceptionHandler(AccessDeniedException.class)
    ProblemDetail handleAccessDenied() {
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.FORBIDDEN, "Vous n’êtes pas autorisé à effectuer cette action.");
    }

    @ExceptionHandler(InvalidQueryParameterException.class)
    ProblemDetail handleInvalidQueryParameter(InvalidQueryParameterException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    ProblemDetail handleConcurrentModification() {
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                "Cet élément a été modifié par une autre personne. Rechargez la page et réessayez.");
    }

    /** A database constraint rejected the change, typically because of a concurrent request. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail handleConstraintViolation() {
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT, "La demande est incompatible avec l’état actuel de cet élément.");
    }

    /** A system the request depends on (for example the identity provider) did not answer in time. */
    @ExceptionHandler(ResourceAccessException.class)
    ProblemDetail handleUnavailableDependency() {
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Un service nécessaire est momentanément indisponible. Réessayez plus tard.");
    }

    @Override
    protected ResponseEntity<Object> handleMaxUploadSizeExceededException(
            MaxUploadSizeExceededException exception, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, "Le fichier envoyé est trop volumineux.");
        return handleExceptionInternal(exception, problem, headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException exception, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError fieldError : exception.getBindingResult().getFieldErrors()) {
            errors.putIfAbsent(fieldError.getField(), fieldError.getDefaultMessage());
        }
        ProblemDetail problem = exception.getBody();
        problem.setDetail("La demande contient des champs non valides");
        problem.setProperty(ERRORS_PROPERTY, errors);
        return handleExceptionInternal(exception, problem, headers, status, request);
    }
}
