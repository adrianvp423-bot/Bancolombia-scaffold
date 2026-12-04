package co.com.bancolombia.api.excepcion;

import co.com.bancolombia.api.dto.DetalleErrorResponse;
import co.com.bancolombia.model.excepcion.CorreoExistenteException;
import co.com.bancolombia.model.excepcion.DocumentoExistenteException;
import co.com.bancolombia.model.excepcion.ValidacionDominioException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.HttpRequestMethodNotSupportedException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ManejadorGlobalExcepcionesTest {

    private ManejadorGlobalExcepciones manejador;
    private MockHttpServletRequest peticion;

    @BeforeEach
    void preparar() {
        manejador = new ManejadorGlobalExcepciones();
        peticion = new MockHttpServletRequest("POST", "/api/v1/usuarios");
    }

    private void verificar(ResponseEntity<DetalleErrorResponse> respuesta, HttpStatus estado, String codigo) {
        assertEquals(estado, respuesta.getStatusCode());
        DetalleErrorResponse cuerpo = respuesta.getBody();
        assertNotNull(cuerpo);
        assertEquals(codigo, cuerpo.getCodigo());
        assertEquals("/api/v1/usuarios", cuerpo.getRuta());
        assertNotNull(cuerpo.getTimestamp());
    }

    @Test
    void deberiaResponder400ConDetallesParaDatosInvalidos() {
        ResponseEntity<DetalleErrorResponse> respuesta = manejador.manejarValidacionDominio(
                ValidacionDominioException.datosInvalidos(List.of("El campo nombres es obligatorio y no puede estar vacío")),
                peticion);

        verificar(respuesta, HttpStatus.BAD_REQUEST, "USR-002");
        assertEquals("La información enviada no es válida", respuesta.getBody().getMensaje());
        assertEquals(1, respuesta.getBody().getDetalles().size());
    }

    @Test
    void deberiaResponder400CuandoNoHayCuerpo() {
        verificar(manejador.manejarValidacionDominio(ValidacionDominioException.cuerpoRequerido(), peticion),
                HttpStatus.BAD_REQUEST, "USR-001");
    }

    @Test
    void deberiaResponder409ParaCorreoDuplicado() {
        verificar(manejador.manejarCorreoDuplicado(new CorreoExistenteException("a@b.com"), peticion),
                HttpStatus.CONFLICT, "USR-003");
    }

    @Test
    void deberiaResponder409ParaDocumentoDuplicado() {
        verificar(manejador.manejarDocumentoDuplicado(new DocumentoExistenteException(), peticion),
                HttpStatus.CONFLICT, "USR-004");
    }

    @Test
    void deberiaResponder409ParaViolacionDeIntegridad() {
        verificar(manejador.manejarIntegridadDatos(new DataIntegrityViolationException("unique"), peticion),
                HttpStatus.CONFLICT, "USR-005");
    }

    @Test
    void deberiaResponder400ParaJsonIlegible() {
        HttpMessageNotReadableException ex = mock(HttpMessageNotReadableException.class);
        when(ex.getMostSpecificCause()).thenReturn(new RuntimeException("json roto"));

        verificar(manejador.manejarJsonIlegible(ex, peticion), HttpStatus.BAD_REQUEST, "GEN-400");
    }

    @Test
    void deberiaResponder405ParaMetodoNoPermitido() {
        verificar(manejador.manejarExcepcionGeneral(new HttpRequestMethodNotSupportedException("GET"), peticion),
                HttpStatus.METHOD_NOT_ALLOWED, "GEN-405");
    }

    @Test
    void deberiaResponder500SinExponerDetallesInternos() {
        ResponseEntity<DetalleErrorResponse> respuesta =
                manejador.manejarExcepcionGeneral(new IllegalStateException("SQL roto: tabla x"), peticion);

        verificar(respuesta, HttpStatus.INTERNAL_SERVER_ERROR, "GEN-500");
        assertEquals("Ocurrió un error inesperado, intente nuevamente más tarde", respuesta.getBody().getMensaje());
    }
}
