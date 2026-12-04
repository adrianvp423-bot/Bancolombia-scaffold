package co.com.bancolombia.usecase.solicitante;

import co.com.bancolombia.model.excepcion.CorreoExistenteException;
import co.com.bancolombia.model.excepcion.DocumentoExistenteException;
import co.com.bancolombia.model.excepcion.ValidacionDominioException;
import co.com.bancolombia.model.solicitante.Solicitante;
import co.com.bancolombia.model.solicitante.gateways.SolicitanteRepository;
import co.com.bancolombia.model.transaccion.gateways.UnidadTrabajoGateway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SolicitanteUseCaseTest {

    @Mock
    private SolicitanteRepository solicitanteRepository;

    @Mock
    private UnidadTrabajoGateway unidadTrabajoGateway;

    @InjectMocks
    private SolicitanteUseCase solicitanteUseCase;

    private Solicitante solicitanteValido;

    @BeforeEach
    void prepararDatos() {
        lenient().doAnswer(invocacion -> invocacion.<Supplier<Solicitante>>getArgument(0).get())
                .when(unidadTrabajoGateway).ejecutarEnTransaccion(any());
        lenient().when(solicitanteRepository.existePorDocumentoIdentidad(any())).thenReturn(false);

        solicitanteValido = Solicitante.builder()
                .nombres("Juan Carlos")
                .apellidos("Pérez Gómez")
                .documentoIdentidad("1020304050")
                .fechaNacimiento(LocalDate.of(1995, 5, 15))
                .direccion("Calle 10 # 20-30")
                .telefono("3001234567")
                .correoElectronico("juan.perez@example.com")
                .salarioBase(new BigDecimal("3500000"))
                .build();
    }

    @Test
    void deberiaRegistrarSolicitanteExitosamente() {
        when(solicitanteRepository.existePorCorreoElectronico("juan.perez@example.com")).thenReturn(false);
        when(solicitanteRepository.guardar(any(Solicitante.class))).thenAnswer(invocacion -> {
            Solicitante s = invocacion.getArgument(0);
            return s.toBuilder().id(1L).build();
        });

        Solicitante resultado = solicitanteUseCase.registrarSolicitante(solicitanteValido);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertEquals("juan.perez@example.com", resultado.getCorreoElectronico());
        verify(solicitanteRepository).guardar(any(Solicitante.class));
    }

    @Test
    void deberiaLanzarExcepcionCuandoCorreoYaExiste() {
        when(solicitanteRepository.existePorCorreoElectronico("juan.perez@example.com")).thenReturn(true);

        assertThrows(CorreoExistenteException.class, () -> solicitanteUseCase.registrarSolicitante(solicitanteValido));
        verify(solicitanteRepository, never()).guardar(any(Solicitante.class));
    }

    @Test
    void deberiaLanzarExcepcionCuandoNombresEstanVacios() {
        Solicitante invalido = solicitanteValido.toBuilder().nombres(" ").build();

        assertThrows(ValidacionDominioException.class, () -> solicitanteUseCase.registrarSolicitante(invalido));
    }

    @Test
    void deberiaLanzarExcepcionCuandoApellidosSonNulos() {
        Solicitante invalido = solicitanteValido.toBuilder().apellidos(null).build();

        assertThrows(ValidacionDominioException.class, () -> solicitanteUseCase.registrarSolicitante(invalido));
    }

    @Test
    void deberiaLanzarExcepcionCuandoFormatoCorreoEsInvalido() {
        Solicitante invalido = solicitanteValido.toBuilder().correoElectronico("correo-invalido").build();

        assertThrows(ValidacionDominioException.class, () -> solicitanteUseCase.registrarSolicitante(invalido));
    }

    @Test
    void deberiaLanzarExcepcionCuandoSalarioEstaFueraDeRango() {
        Solicitante salarioNegativo = solicitanteValido.toBuilder().salarioBase(new BigDecimal("-1")).build();
        Solicitante salarioExcesivo = solicitanteValido.toBuilder().salarioBase(new BigDecimal("15000001")).build();

        assertThrows(ValidacionDominioException.class, () -> solicitanteUseCase.registrarSolicitante(salarioNegativo));
        assertThrows(ValidacionDominioException.class, () -> solicitanteUseCase.registrarSolicitante(salarioExcesivo));
    }

    @Test
    void deberiaLanzarExcepcionCuandoDocumentoYaExiste() {
        when(solicitanteRepository.existePorCorreoElectronico("juan.perez@example.com")).thenReturn(false);
        when(solicitanteRepository.existePorDocumentoIdentidad("1020304050")).thenReturn(true);

        assertThrows(DocumentoExistenteException.class, () -> solicitanteUseCase.registrarSolicitante(solicitanteValido));
        verify(solicitanteRepository, never()).guardar(any(Solicitante.class));
    }

    @Test
    void deberiaAcumularErroresDeValidacion() {
        Solicitante invalido = solicitanteValido.toBuilder()
                .nombres(" ")
                .apellidos(" ")
                .correoElectronico("correo")
                .salarioBase(new BigDecimal("16000000"))
                .build();

        ValidacionDominioException excepcion = assertThrows(ValidacionDominioException.class,
                () -> solicitanteUseCase.registrarSolicitante(invalido));
        assertEquals(4, excepcion.getDetalles().size());
    }

    @Test
    void deberiaNormalizarCorreoAMinusculasYSinEspacios() {
        when(solicitanteRepository.existePorCorreoElectronico("juan@correo.com")).thenReturn(false);
        when(solicitanteRepository.guardar(any(Solicitante.class))).thenAnswer(i -> i.getArgument(0));

        Solicitante resultado = solicitanteUseCase.registrarSolicitante(
                solicitanteValido.toBuilder().correoElectronico("  Juan@Correo.com ").build());

        assertEquals("juan@correo.com", resultado.getCorreoElectronico());
    }

    @Test
    void deberiaAceptarSalarioEnLosLimites() {
        when(solicitanteRepository.existePorCorreoElectronico(any())).thenReturn(false);
        when(solicitanteRepository.guardar(any(Solicitante.class))).thenAnswer(i -> i.getArgument(0));

        assertEquals(new BigDecimal("15000000"), solicitanteUseCase.registrarSolicitante(
                solicitanteValido.toBuilder().salarioBase(new BigDecimal("15000000")).build()).getSalarioBase());
        assertEquals(BigDecimal.ZERO, solicitanteUseCase.registrarSolicitante(
                solicitanteValido.toBuilder().salarioBase(BigDecimal.ZERO).build()).getSalarioBase());
    }

    @Test
    void deberiaRechazarFechaFuturaYTelefonoInvalidoJuntos() {
        Solicitante invalido = solicitanteValido.toBuilder()
                .fechaNacimiento(LocalDate.now().plusDays(1))
                .telefono("abc")
                .build();

        ValidacionDominioException ex = assertThrows(ValidacionDominioException.class,
                () -> solicitanteUseCase.registrarSolicitante(invalido));

        assertEquals("USR-002", ex.getCodigo());
        assertEquals(2, ex.getDetalles().size());
    }

    @Test
    void deberiaLanzarCuerpoRequeridoCuandoSolicitanteEsNulo() {
        ValidacionDominioException ex = assertThrows(ValidacionDominioException.class,
                () -> solicitanteUseCase.registrarSolicitante(null));

        assertEquals("USR-001", ex.getCodigo());
    }
}
