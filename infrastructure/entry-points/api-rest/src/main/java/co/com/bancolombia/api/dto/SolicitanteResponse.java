package co.com.bancolombia.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SolicitanteResponse {

    @JsonProperty("id_usuario")
    private Long idUsuario;

    @JsonProperty("nombres")
    private String nombres;

    @JsonProperty("apellidos")
    private String apellidos;

    @JsonProperty("documento_identidad")
    private String documentoIdentidad;

    @JsonProperty("fecha_nacimiento")
    private LocalDate fechaNacimiento;

    @JsonProperty("direccion")
    private String direccion;

    @JsonProperty("telefono")
    private String telefono;

    @JsonProperty("correo_electronico")
    private String correoElectronico;

    @JsonProperty("salario_base")
    private BigDecimal salarioBase;
}
