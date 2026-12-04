package co.com.bancolombia.model.transaccion.gateways;

import java.util.function.Supplier;

/** Puerto del dominio para ejecutar operaciones de forma atómica. */
public interface UnidadTrabajoGateway {
    <T> T ejecutarEnTransaccion(Supplier<T> operacion);
}
