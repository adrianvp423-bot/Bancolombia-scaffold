package co.com.bancolombia.api.excepcion;

import co.com.bancolombia.api.dto.DetalleErrorResponse;
import co.com.bancolombia.model.excepcion.CorreoExistenteException;
import co.com.bancolombia.model.excepcion.DocumentoExistenteException;
import co.com.bancolombia.model.excepcion.ValidacionDominioException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.List;

@Slf4j
@RestControllerAdvice
public class ManejadorGlobalExcepciones {

    @ExceptionHandler(ValidacionDominioException.class)
    public ResponseEntity<DetalleErrorResponse> manejarValidacionDominio(ValidacionDominioException ex,
                                                                         HttpServletRequest peticion) {
        log.warn("Error de validación de dominio [{}]: {}", ex.getCodigo(), ex.getDetalles());
        return responder(HttpStatus.BAD_REQUEST, ex.getCodigo(), ex.getMessage(), ex.getDetalles(), peticion);
    }

    @ExceptionHandler(CorreoExistenteException.class)
    public ResponseEntity<DetalleErrorResponse> manejarCorreoDuplicado(CorreoExistenteException ex,
                                                                       HttpServletRequest peticion) {
        log.warn("Intento de registro con correo duplicado");
        return responder(HttpStatus.CONFLICT, "USR-003", ex.getMessage(), List.of(), peticion);
    }

    @ExceptionHandler(DocumentoExistenteException.class)
    public ResponseEntity<DetalleErrorResponse> manejarDocumentoDuplicado(DocumentoExistenteException ex,
                                                                          HttpServletRequest peticion) {
        log.warn("Intento de registro con documento de identidad duplicado");
        return responder(HttpStatus.CONFLICT, "USR-004", ex.getMessage(), List.of(), peticion);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<DetalleErrorResponse> manejarIntegridadDatos(DataIntegrityViolationException ex,
                                                                       HttpServletRequest peticion) {
        log.warn("Violación de integridad al persistir solicitante: {}", ex.getMostSpecificCause().getMessage());
        return responder(HttpStatus.CONFLICT, "USR-005", "Ya existe un usuario con los datos enviados",
                List.of(), peticion);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<DetalleErrorResponse> manejarJsonIlegible(HttpMessageNotReadableException ex,
                                                                    HttpServletRequest peticion) {
        log.warn("Cuerpo de petición inválido o mal formado: {}", ex.getMostSpecificCause().getMessage());
        return responder(HttpStatus.BAD_REQUEST, "GEN-400", "El cuerpo de la petición no es válido",
                List.of("Verifique que el JSON esté bien formado y que los tipos de datos sean correctos "
                        + "(ej. salario_base numérico y fecha_nacimiento con formato yyyy-MM-dd)"),
                peticion);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<DetalleErrorResponse> manejarExcepcionGeneral(Exception ex, HttpServletRequest peticion) {
        if (ex instanceof ErrorResponse errorHttp) {
            HttpStatusCode estado = errorHttp.getStatusCode();
            log.warn("Error HTTP {} en {}", estado.value(), peticion.getRequestURI());
            return responder(estado, "GEN-" + estado.value(), mensajeHttp(estado), List.of(), peticion);
        }
        log.error("Error inesperado procesando la solicitud", ex);
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, "GEN-500",
                "Ocurrió un error inesperado, intente nuevamente más tarde", List.of(), peticion);
    }

    private String mensajeHttp(HttpStatusCode estado) {
        return switch (estado.value()) {
            case 404 -> "El recurso solicitado no existe";
            case 405 -> "Método HTTP no permitido para este recurso";
            case 406 -> "Tipo de respuesta no soportado";
            case 415 -> "Tipo de contenido no soportado, use application/json";
            default -> "No fue posible procesar la petición";
        };
    }

    private ResponseEntity<DetalleErrorResponse> responder(HttpStatusCode estado, String codigo, String mensaje,
                                                           List<String> detalles, HttpServletRequest peticion) {
        DetalleErrorResponse cuerpo = DetalleErrorResponse.builder()
                .codigo(codigo)
                .mensaje(mensaje)
                .detalles(detalles)
                .ruta(peticion.getRequestURI())
                .timestamp(Instant.now().toString())
                .build();
        return ResponseEntity.status(estado).body(cuerpo);
    }
}
