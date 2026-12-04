package co.com.bancolombia.usecase.solicitante;

import co.com.bancolombia.model.excepcion.CorreoExistenteException;
import co.com.bancolombia.model.excepcion.DocumentoExistenteException;
import co.com.bancolombia.model.solicitante.Solicitante;
import co.com.bancolombia.model.solicitante.gateways.SolicitanteRepository;
import co.com.bancolombia.model.transaccion.gateways.UnidadTrabajoGateway;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class SolicitanteUseCase {
    private final SolicitanteRepository solicitanteRepository;
    private final UnidadTrabajoGateway unidadTrabajoGateway;

    public Solicitante registrarSolicitante(Solicitante solicitante) {
        Solicitante solicitanteValido = ValidadorSolicitante.validarYNormalizar(solicitante);
        return unidadTrabajoGateway.ejecutarEnTransaccion(() -> {
            if (solicitanteRepository.existePorCorreoElectronico(solicitanteValido.getCorreoElectronico())) {
                throw new CorreoExistenteException(solicitanteValido.getCorreoElectronico());
            }
            if (solicitanteValido.getDocumentoIdentidad() != null
                    && solicitanteRepository.existePorDocumentoIdentidad(solicitanteValido.getDocumentoIdentidad())) {
                throw new DocumentoExistenteException();
            }
            return solicitanteRepository.guardar(solicitanteValido);
        });
    }
}
