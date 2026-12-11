package com.rutaorigen.quindio.common.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.hibernate.query.SemanticException;
import org.hibernate.query.sqm.PathElementException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.data.mapping.PropertyReferenceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

// Manejo centralizado de errores para devolver respuestas uniformes en espanol
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidation(
            MethodArgumentNotValidException ex, HttpServletRequest request) {
        Map<String, String> campos = new LinkedHashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            campos.put(fieldError.getField(), fieldError.getDefaultMessage());
        }
        return construirRespuesta(
                HttpStatus.BAD_REQUEST,
                "Error de validación",
                "Los datos enviados están incompletos o son inválidos. Revise los campos indicados.",
                request.getRequestURI(),
                campos
        );
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiErrorResponse> handleConstraintViolation(
            ConstraintViolationException ex, HttpServletRequest request) {
        Map<String, String> campos = new LinkedHashMap<>();
        ex.getConstraintViolations().forEach(v ->
                campos.put(v.getPropertyPath().toString(), v.getMessage()));
        return construirRespuesta(
                HttpStatus.BAD_REQUEST,
                "Error de validación",
                "Uno o más parámetros de la solicitud son inválidos.",
                request.getRequestURI(),
                campos
        );
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponse> handleUnreadableJson(
            HttpMessageNotReadableException ex, HttpServletRequest request) {
        return construirRespuesta(
                HttpStatus.BAD_REQUEST,
                "Cuerpo JSON inválido",
                "El cuerpo de la solicitud está malformado o contiene tipos de datos/fechas inválidos.",
                request.getRequestURI(),
                null
        );
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiErrorResponse> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        return construirRespuesta(
                HttpStatus.BAD_REQUEST,
                "Parámetro con formato inválido",
                "El parámetro '" + ex.getName() + "' tiene un valor inválido: " + ex.getValue(),
                request.getRequestURI(),
                null
        );
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiErrorResponse> handleMissingParam(
            MissingServletRequestParameterException ex, HttpServletRequest request) {
        return construirRespuesta(
                HttpStatus.BAD_REQUEST,
                "Parámetro obligatorio faltante",
                "Falta el parámetro obligatorio: '" + ex.getParameterName() + "'.",
                request.getRequestURI(),
                null
        );
    }

    @ExceptionHandler(PropertyReferenceException.class)
    public ResponseEntity<ApiErrorResponse> handleInvalidSortProperty(
            PropertyReferenceException ex, HttpServletRequest request) {
        String camposValidos = Arrays.stream(ex.getType().getType().getDeclaredFields())
                .filter(f -> !Modifier.isStatic(f.getModifiers()))
                .map(Field::getName)
                .filter(name -> !name.equalsIgnoreCase("password"))
                .collect(Collectors.joining(", "));

        return construirRespuesta(
                HttpStatus.BAD_REQUEST,
                "Parámetro de ordenamiento inválido",
                "El campo de ordenamiento '" + ex.getPropertyName()
                        + "' no es válido. Campos ordenables permitidos: " + camposValidos + ".",
                request.getRequestURI(),
                Map.of("sort", "Campo inválido '" + ex.getPropertyName() + "'. Válidos: " + camposValidos)
        );
    }

    @ExceptionHandler(InvalidDataAccessApiUsageException.class)
    public ResponseEntity<ApiErrorResponse> handleInvalidQueryUsage(
            InvalidDataAccessApiUsageException ex, HttpServletRequest request) {
        for (Throwable causa = ex; causa != null; causa = causa.getCause()) {
            if (causa instanceof PropertyReferenceException propEx) {
                return handleInvalidSortProperty(propEx, request);
            }
            if (causa instanceof SemanticException || causa instanceof PathElementException) {
                String sortParam = request.getParameter("sort");
                String detalle = (sortParam != null && !sortParam.isBlank())
                        ? "El parámetro de ordenamiento '" + sortParam + "' no corresponde a un campo válido."
                        : "Uno de los parámetros de consulta u ordenamiento no es válido.";
                return construirRespuesta(
                        HttpStatus.BAD_REQUEST,
                        "Parámetro de ordenamiento inválido",
                        detalle,
                        request.getRequestURI(),
                        sortParam != null ? Map.of("sort", detalle) : null
                );
            }
        }
        return handleUnexpected(ex, request);
    }

    @ExceptionHandler({RecursoNoEncontradoException.class, NoResourceFoundException.class, NoHandlerFoundException.class})
    public ResponseEntity<ApiErrorResponse> handleNotFound(
            Exception ex, HttpServletRequest request) {
        String mensaje = (ex instanceof RecursoNoEncontradoException)
                ? ex.getMessage()
                : "La ruta solicitada no existe en la API: " + request.getRequestURI();
        return construirRespuesta(
                HttpStatus.NOT_FOUND,
                "Recurso no encontrado",
                mensaje,
                request.getRequestURI(),
                null
        );
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiErrorResponse> handleMethodNotAllowed(
            HttpRequestMethodNotSupportedException ex, HttpServletRequest request) {
        return construirRespuesta(
                HttpStatus.METHOD_NOT_ALLOWED,
                "Método HTTP no permitido",
                "El método " + ex.getMethod() + " no está soportado para la ruta " + request.getRequestURI() + ".",
                request.getRequestURI(),
                null
        );
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ApiErrorResponse> handleUnsupportedMediaType(
            HttpMediaTypeNotSupportedException ex, HttpServletRequest request) {
        return construirRespuesta(
                HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                "Tipo de contenido no soportado",
                "El Content-Type enviado no es compatible. Utiliza 'application/json'.",
                request.getRequestURI(),
                null
        );
    }

    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity<ApiErrorResponse> handleBusinessRule(
            ReglaNegocioException ex, HttpServletRequest request) {
        return construirRespuesta(
                HttpStatus.CONFLICT,
                "Regla de negocio incumplida",
                ex.getMessage(),
                request.getRequestURI(),
                null
        );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiErrorResponse> handleDataIntegrity(
            DataIntegrityViolationException ex, HttpServletRequest request) {
        log.warn("Violación de integridad de datos en {} {}: {}",
                request.getMethod(), request.getRequestURI(), ex.getMostSpecificCause().getMessage());
        return construirRespuesta(
                HttpStatus.CONFLICT,
                "Conflicto de integridad de datos",
                "No se pudo completar la operación porque viola una restricción única o relacional en base de datos.",
                request.getRequestURI(),
                null
        );
    }

    @ExceptionHandler(CuentaBloqueadaException.class)
    public ResponseEntity<ApiErrorResponse> handleAccountLocked(
            CuentaBloqueadaException ex, HttpServletRequest request) {
        return construirRespuesta(
                HttpStatus.LOCKED,
                "Cuenta bloqueada temporalmente",
                ex.getMessage(),
                request.getRequestURI(),
                null
        );
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiErrorResponse> handleBadCredentials(
            BadCredentialsException ex, HttpServletRequest request) {
        return construirRespuesta(
                HttpStatus.UNAUTHORIZED,
                "Credenciales incorrectas",
                ex.getMessage(),
                request.getRequestURI(),
                null
        );
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiErrorResponse> handleAccessDenied(
            AccessDeniedException ex, HttpServletRequest request) {
        return construirRespuesta(
                HttpStatus.FORBIDDEN,
                "Acceso denegado",
                "No tienes permisos para realizar esta acción.",
                request.getRequestURI(),
                null
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleUnexpected(
            Exception ex, HttpServletRequest request) {
        log.error("Error inesperado procesando {} {}", request.getMethod(), request.getRequestURI(), ex);
        return construirRespuesta(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Error interno del servidor",
                "Ocurrió un error inesperado procesando la solicitud.",
                request.getRequestURI(),
                null
        );
    }

    private ResponseEntity<ApiErrorResponse> construirRespuesta(
            HttpStatus status,
            String error,
            String mensaje,
            String ruta,
            Map<String, String> campos) {
        ApiErrorResponse body = new ApiErrorResponse(
                LocalDateTime.now(),
                status.value(),
                error,
                mensaje,
                ruta,
                campos
        );
        return ResponseEntity.status(status).body(body);
    }
}
