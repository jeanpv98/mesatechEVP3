package cl.duoc.mesatech.bff.security;

import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;

/** Datos del usuario que se leen del token. */
public final class UsuarioActual {

    private UsuarioActual() {
    }

    /** Identificador estable del usuario en Entra ID (claim oid; si falta, sub). */
    public static String id(Jwt jwt) {
        String oid = jwt.getClaimAsString("oid");
        return (oid != null && !oid.isBlank()) ? oid : jwt.getSubject();
    }

    public static boolean tieneRol(Jwt jwt, String rol) {
        List<String> roles = jwt.getClaimAsStringList("roles");
        return roles != null && roles.contains(rol);
    }

    /** Operador y Administrador ven todas las solicitudes; Cliente solo las suyas. */
    public static boolean veTodas(Jwt jwt) {
        return tieneRol(jwt, "Operador") || tieneRol(jwt, "Administrador");
    }
}
