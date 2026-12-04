package co.com.bancolombia.jpa;

import co.com.bancolombia.jpa.entity.SolicitanteEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SolicitanteJpaRepository extends JpaRepository<SolicitanteEntity, Long> {
    boolean existsByCorreoElectronicoIgnoreCase(String correoElectronico);
    boolean existsByDocumentoIdentidad(String documentoIdentidad);
}
