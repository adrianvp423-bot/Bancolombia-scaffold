package co.com.bancolombia.api;

import co.com.bancolombia.model.excepcion.CorreoExistenteException;
import co.com.bancolombia.model.excepcion.DocumentoExistenteException;
import co.com.bancolombia.model.excepcion.ValidacionDominioException;
import co.com.bancolombia.model.solicitante.Solicitante;
import co.com.bancolombia.usecase.solicitante.SolicitanteUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;

@SpringBootTest(classes = ConfiguracionPruebas.class)
class SolicitanteControllerTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private SolicitanteUseCase solicitanteUseCase;

    private RestTestClient client;

    @BeforeEach
    void preparar() {
        reset(solicitanteUseCase);
        client = RestTestClient.bindToApplicationContext(context).build();
    }

    @Test
    void deberiaRegistrarSolicitanteYRetornarCreated() {
        Solicitante creado = Solicitante.builder()
                .id(1L)
                .nombres("Carlos")
                .apellidos("Ramírez")
                .fechaNacimiento(LocalDate.of(1998, 3, 20))
                .direccion("Cra 45 # 12-34")
                .telefono("3109876543")
                .correoElectronico("carlos@example.com")
                .salarioBase(new BigDecimal("4200000"))
                .build();

        when(solicitanteUseCase.registrarSolicitante(any(Solicitante.class))).thenReturn(creado);

        String payload = """
                {
                  "nombres": "Carlos",
                  "apellidos": "Ramírez",
                  "fecha_nacimiento": "1998-03-20",
                  "direccion": "Cra 45 # 12-34",
                  "telefono": "3109876543",
                  "correo_electronico": "carlos@example.com",
                  "salario_base": 4200000
                }
                """;

        client.post()
                .uri("/api/v1/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(payload)
                .exchange()
                .expectStatus().isCreated();
    }

    @Test
    void deberiaRetornarBadRequestCuandoFaltanCamposObligatorios() {
        when(solicitanteUseCase.registrarSolicitante(any(Solicitante.class)))
                .thenThrow(ValidacionDominioException.datosInvalidos(List.of("El campo nombres es obligatorio y no puede estar vacío")));

        String payloadInvalido = """
                {
                  "nombres": "",
                  "correo_electronico": "no-es-correo",
                  "salario_base": 20000000
                }
                """;

        client.post()
                .uri("/api/v1/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(payloadInvalido)
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    void deberiaRetornarConflictCuandoCorreoEstaDuplicado() {
        when(solicitanteUseCase.registrarSolicitante(any(Solicitante.class)))
                .thenThrow(new CorreoExistenteException("carlos@example.com"));

        String payload = """
                {
                  "nombres": "Carlos",
                  "apellidos": "Ramírez",
                  "correo_electronico": "carlos@example.com",
                  "salario_base": 4200000
                }
                """;

        client.post()
                .uri("/api/v1/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(payload)
                .exchange()
                .expectStatus().isConflict();
    }

    @Test
    void deberiaRetornarConflictCuandoDocumentoEstaDuplicado() {
        when(solicitanteUseCase.registrarSolicitante(any(Solicitante.class)))
                .thenThrow(new DocumentoExistenteException());

        client.post()
                .uri("/api/v1/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body("{\"nombres\":\"Carlos\",\"apellidos\":\"Ramírez\",\"correo_electronico\":\"c@example.com\",\"salario_base\":1}")
                .exchange()
                .expectStatus().isConflict();
    }

    @Test
    void deberiaRetornarBadRequestCuandoElJsonEstaMalFormado() {
        client.post()
                .uri("/api/v1/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body("{ \"nombres\": ")
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    void deberiaRetornarBadRequestCuandoNoHayCuerpo() {
        client.post()
                .uri("/api/v1/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isBadRequest();
    }
}
