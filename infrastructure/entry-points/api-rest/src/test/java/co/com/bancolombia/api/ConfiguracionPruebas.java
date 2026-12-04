package co.com.bancolombia.api;

import co.com.bancolombia.api.config.CorsConfig;
import co.com.bancolombia.api.excepcion.ManejadorGlobalExcepciones;
import co.com.bancolombia.usecase.solicitante.SolicitanteUseCase;
import org.mockito.Mockito;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

@Configuration
@EnableAutoConfiguration
@EnableWebMvc
@ComponentScan(basePackages = "co.com.bancolombia.api",
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = CorsConfig.class
        ))
@Import({SolicitanteController.class, ManejadorGlobalExcepciones.class})
public class ConfiguracionPruebas {

    @Bean
    public SolicitanteUseCase solicitanteUseCase() {
        return Mockito.mock(SolicitanteUseCase.class);
    }
}
