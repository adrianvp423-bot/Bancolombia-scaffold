package co.com.bancolombia.api;

import co.com.bancolombia.api.dto.RegistrarSolicitanteRequest;
import co.com.bancolombia.api.dto.SolicitanteResponse;
import co.com.bancolombia.model.excepcion.ValidacionDominioException;
import co.com.bancolombia.model.solicitante.Solicitante;
import co.com.bancolombia.usecase.solicitante.SolicitanteUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@Slf4j
@RestController
@RequestMapping(value = "/api/v1/usuarios", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class SolicitanteController {

    private final SolicitanteUseCase solicitanteUseCase;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<SolicitanteResponse> crearSolicitante(@RequestBody(required = false) RegistrarSolicitanteRequest peticion) {
        log.info("Iniciando solicitud POST /api/v1/usuarios");
        if (peticion == null) {
            throw ValidacionDominioException.cuerpoRequerido();
        }

        Solicitante modeloDominio = Solicitante.builder()
                .nombres(peticion.getNombres())
                .apellidos(peticion.getApellidos())
                .documentoIdentidad(peticion.getDocumentoIdentidad())
                .fechaNacimiento(peticion.getFechaNacimiento())
                .direccion(peticion.getDireccion())
                .telefono(peticion.getTelefono())
                .correoElectronico(peticion.getCorreoElectronico())
                .salarioBase(peticion.getSalarioBase())
                .build();

        Solicitante solicitanteCreado = solicitanteUseCase.registrarSolicitante(modeloDominio);

        SolicitanteResponse respuesta = SolicitanteResponse.builder()
                .idUsuario(solicitanteCreado.getId())
                .nombres(solicitanteCreado.getNombres())
                .apellidos(solicitanteCreado.getApellidos())
                .documentoIdentidad(solicitanteCreado.getDocumentoIdentidad())
                .fechaNacimiento(solicitanteCreado.getFechaNacimiento())
                .direccion(solicitanteCreado.getDireccion())
                .telefono(solicitanteCreado.getTelefono())
                .correoElectronico(solicitanteCreado.getCorreoElectronico())
                .salarioBase(solicitanteCreado.getSalarioBase())
                .build();

        log.info("Finalizada solicitud POST /api/v1/usuarios exitosamente con id_usuario={}", respuesta.getIdUsuario());
        return ResponseEntity
                .created(URI.create("/api/v1/usuarios/" + respuesta.getIdUsuario()))
                .body(respuesta);
    }
}
