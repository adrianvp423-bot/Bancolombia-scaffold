package co.com.bancolombia.usecase.solicitante;

import co.com.bancolombia.model.excepcion.ValidacionDominioException;
import co.com.bancolombia.model.solicitante.Solicitante;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/** Reglas de validación de registro de solicitante. Acumula errores y normaliza los datos. */
final class ValidadorSolicitante {
    private static final BigDecimal SALARIO_MINIMO = BigDecimal.ZERO;
    private static final BigDecimal SALARIO_MAXIMO = new BigDecimal("15000000");
    private static final int LONGITUD_MAX_NOMBRE = 100;
    private static final int LONGITUD_MAX_DIRECCION = 200;
    private static final int LONGITUD_MAX_CORREO = 150;
    private static final Pattern PATRON_CORREO = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PATRON_TELEFONO = Pattern.compile("^\\+?\\d{7,15}$");
    private static final Pattern PATRON_DOCUMENTO = Pattern.compile("^\\d{5,15}$");

    private ValidadorSolicitante() {
    }

    static Solicitante validarYNormalizar(Solicitante solicitante) {
        if (solicitante == null) {
            throw ValidacionDominioException.cuerpoRequerido();
        }
        String correoLimpio = limpiarTexto(solicitante.getCorreoElectronico());
        Solicitante normalizado = solicitante.toBuilder()
                .nombres(limpiarTexto(solicitante.getNombres()))
                .apellidos(limpiarTexto(solicitante.getApellidos()))
                .direccion(limpiarTexto(solicitante.getDireccion()))
                .telefono(limpiarTexto(solicitante.getTelefono()))
                .documentoIdentidad(limpiarTexto(solicitante.getDocumentoIdentidad()))
                .correoElectronico(correoLimpio == null ? null : correoLimpio.toLowerCase(Locale.ROOT))
                .build();

        List<String> errores = new ArrayList<>();
        validarTextoObligatorio(normalizado.getNombres(), "nombres", LONGITUD_MAX_NOMBRE, errores);
        validarTextoObligatorio(normalizado.getApellidos(), "apellidos", LONGITUD_MAX_NOMBRE, errores);
        validarCorreo(normalizado.getCorreoElectronico(), errores);
        validarSalario(normalizado.getSalarioBase(), errores);

        if (normalizado.getFechaNacimiento() != null && !normalizado.getFechaNacimiento().isBefore(LocalDate.now())) {
            errores.add("El campo fecha_nacimiento debe ser una fecha pasada");
        }
        validarPatronOpcional(normalizado.getTelefono(), PATRON_TELEFONO,
                "El campo telefono debe tener entre 7 y 15 dígitos (puede iniciar con +)", errores);
        validarPatronOpcional(normalizado.getDocumentoIdentidad(), PATRON_DOCUMENTO,
                "El campo documento_identidad debe tener entre 5 y 15 dígitos", errores);

        if (normalizado.getDireccion() != null && normalizado.getDireccion().length() > LONGITUD_MAX_DIRECCION) {
            errores.add("El campo direccion no puede superar 200 caracteres");
        }
        if (!errores.isEmpty()) {
            throw ValidacionDominioException.datosInvalidos(errores);
        }
        return normalizado;
    }

    private static void validarTextoObligatorio(String valor, String campo, int max, List<String> errores) {
        if (valor == null) {
            errores.add("El campo " + campo + " es obligatorio y no puede estar vacío");
        } else if (valor.length() > max) {
            errores.add("El campo " + campo + " no puede superar " + max + " caracteres");
        }
    }

    private static void validarCorreo(String valor, List<String> errores) {
        if (valor == null) {
            errores.add("El campo correo_electronico es obligatorio y no puede estar vacío");
        } else if (valor.length() > LONGITUD_MAX_CORREO || !PATRON_CORREO.matcher(valor).matches()) {
            errores.add("El campo correo_electronico no tiene un formato de email válido");
        }
    }

    private static void validarSalario(BigDecimal valor, List<String> errores) {
        if (valor == null) {
            errores.add("El campo salario_base es obligatorio");
        } else if (valor.compareTo(SALARIO_MINIMO) < 0 || valor.compareTo(SALARIO_MAXIMO) > 0) {
            errores.add("El campo salario_base debe estar entre 0 y 15000000");
        }
    }

    private static void validarPatronOpcional(String valor, Pattern patron, String mensaje, List<String> errores) {
        if (valor != null && !patron.matcher(valor).matches()) {
            errores.add(mensaje);
        }
    }

    private static String limpiarTexto(String valor) {
        if (valor == null) {
            return null;
        }
        String limpio = valor.trim();
        return limpio.isEmpty() ? null : limpio;
    }
}
