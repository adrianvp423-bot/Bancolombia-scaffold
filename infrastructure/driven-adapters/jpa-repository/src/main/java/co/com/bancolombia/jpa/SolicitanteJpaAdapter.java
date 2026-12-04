package co.com.bancolombia.jpa;

import co.com.bancolombia.jpa.entity.SolicitanteEntity;
import co.com.bancolombia.jpa.helper.AdapterOperations;
import co.com.bancolombia.model.solicitante.Solicitante;
import co.com.bancolombia.model.solicitante.gateways.SolicitanteRepository;
import lombok.extern.slf4j.Slf4j;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Repository
public class SolicitanteJpaAdapter extends AdapterOperations<Solicitante, SolicitanteEntity, Long, SolicitanteJpaRepository>
        implements SolicitanteRepository {

    public SolicitanteJpaAdapter(SolicitanteJpaRepository repository, ObjectMapper mapper) {
        super(repository, mapper, SolicitanteJpaAdapter::mapearADominio);
    }

    @Override
    @Transactional
    public Solicitante guardar(Solicitante solicitante) {
        log.info("Persistiendo nuevo solicitante en base de datos");
        SolicitanteEntity entidad = mapearAEntidad(solicitante);
        SolicitanteEntity guardado = repository.save(entidad);
        log.info("Solicitante guardado exitosamente con id={}", guardado.getId());
        return mapearADominio(guardado);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existePorCorreoElectronico(String correoElectronico) {
        return repository.existsByCorreoElectronicoIgnoreCase(correoElectronico);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existePorDocumentoIdentidad(String documentoIdentidad) {
        return repository.existsByDocumentoIdentidad(documentoIdentidad);
    }

    private static SolicitanteEntity mapearAEntidad(Solicitante solicitante) {
        return SolicitanteEntity.builder()
                .id(solicitante.getId())
                .nombres(solicitante.getNombres())
                .apellidos(solicitante.getApellidos())
                .documentoIdentidad(solicitante.getDocumentoIdentidad())
                .fechaNacimiento(solicitante.getFechaNacimiento())
                .direccion(solicitante.getDireccion())
                .telefono(solicitante.getTelefono())
                .correoElectronico(solicitante.getCorreoElectronico())
                .salarioBase(solicitante.getSalarioBase())
                .build();
    }

    private static Solicitante mapearADominio(SolicitanteEntity entidad) {
        if (entidad == null) {
            return null;
        }
        return Solicitante.builder()
                .id(entidad.getId())
                .nombres(entidad.getNombres())
                .apellidos(entidad.getApellidos())
                .documentoIdentidad(entidad.getDocumentoIdentidad())
                .fechaNacimiento(entidad.getFechaNacimiento())
                .direccion(entidad.getDireccion())
                .telefono(entidad.getTelefono())
                .correoElectronico(entidad.getCorreoElectronico())
                .salarioBase(entidad.getSalarioBase())
                .build();
    }
}
