package co.com.bancolombia.jpa.transaccion;

import co.com.bancolombia.model.transaccion.gateways.UnidadTrabajoGateway;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.function.Supplier;

/** Adaptador que implementa el puerto transaccional usando Spring. */
@Slf4j
@Component
public class JpaUnidadTrabajoAdapter implements UnidadTrabajoGateway {
    @Override
    @Transactional(rollbackFor = Exception.class)
    public <T> T ejecutarEnTransaccion(Supplier<T> operacion) {
        log.debug("Iniciando transacción de registro de solicitante");
        T resultado = operacion.get();
        log.debug("Operación de registro completada dentro de la transacción");
        return resultado;
    }
}
