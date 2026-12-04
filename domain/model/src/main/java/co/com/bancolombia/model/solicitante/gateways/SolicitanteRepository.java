package co.com.bancolombia.model.solicitante.gateways;

import co.com.bancolombia.model.solicitante.Solicitante;

public interface SolicitanteRepository {
    Solicitante guardar(Solicitante solicitante);
    boolean existePorCorreoElectronico(String correoElectronico);
    boolean existePorDocumentoIdentidad(String documentoIdentidad);
}
