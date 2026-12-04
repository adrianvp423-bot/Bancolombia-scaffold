package co.com.bancolombia.jpa.helper;

import co.com.bancolombia.jpa.SolicitanteJpaAdapter;
import co.com.bancolombia.jpa.SolicitanteJpaRepository;
import co.com.bancolombia.jpa.entity.SolicitanteEntity;
import co.com.bancolombia.model.solicitante.Solicitante;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.reactivecommons.utils.ObjectMapper;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class SolicitanteJpaAdapterTest {

    @Mock
    private SolicitanteJpaRepository repository;

    @Mock
    private ObjectMapper objectMapper;

    private SolicitanteJpaAdapter adapter;

    @BeforeEach
    void preparar() {
        MockitoAnnotations.openMocks(this);
        adapter = new SolicitanteJpaAdapter(repository, objectMapper);
    }

    @Test
    void deberiaGuardarSolicitante() {
        Solicitante solicitante = Solicitante.builder()
                .nombres("Ana")
                .apellidos("López")
                .correoElectronico("ana@example.com")
                .salarioBase(new BigDecimal("2500000"))
                .build();

        SolicitanteEntity entidadGuardada = SolicitanteEntity.builder()
                .id(10L)
                .nombres("Ana")
                .apellidos("López")
                .correoElectronico("ana@example.com")
                .salarioBase(new BigDecimal("2500000"))
                .build();

        when(repository.save(any(SolicitanteEntity.class))).thenReturn(entidadGuardada);

        Solicitante resultado = adapter.guardar(solicitante);
        assertNotNull(resultado);
        assertEquals(10L, resultado.getId());
        assertEquals("ana@example.com", resultado.getCorreoElectronico());
    }

    @Test
    void deberiaVerificarExistenciaPorCorreo() {
        when(repository.existsByCorreoElectronicoIgnoreCase("ana@example.com")).thenReturn(true);
        assertTrue(adapter.existePorCorreoElectronico("ana@example.com"));
    }

    @Test
    void deberiaBuscarPorId() {
        SolicitanteEntity entidad = SolicitanteEntity.builder()
                .id(10L)
                .nombres("Ana")
                .apellidos("López")
                .correoElectronico("ana@example.com")
                .salarioBase(new BigDecimal("2500000"))
                .build();
        when(repository.findById(10L)).thenReturn(Optional.of(entidad));

        Solicitante resultado = adapter.findById(10L);
        assertNotNull(resultado);
        assertEquals("Ana", resultado.getNombres());
    }
}
