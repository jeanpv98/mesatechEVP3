package cl.duoc.mesatech.bff.security;

/**
 * Matriz de acceso del BFF: cada operacion exige un SCOPE del token (lo que la app puede hacer)
 * Y un ROL de aplicacion (lo que el usuario puede hacer). Ambos deben cumplirse.
 *
 *  Cliente        crea solicitudes y ve las suyas
 *  Operador       ve todas las solicitudes, cambia su estado y consulta el seguimiento
 *  Administrador  todo lo anterior mas el mantenimiento del catalogo
 */
public final class Acceso {

    private Acceso() {
    }

    /** Leer solicitudes, categorias y prioridades. */
    public static final String LECTURA =
            "hasAuthority('SCOPE_solicitudes.read') and hasAnyRole('Cliente','Operador','Administrador')";

    /** Crear solicitudes. */
    public static final String CREAR_SOLICITUD =
            "hasAuthority('SCOPE_solicitudes.write') and hasAnyRole('Cliente','Administrador')";

    /** Cambiar el estado de una solicitud. */
    public static final String CAMBIAR_ESTADO =
            "hasAuthority('SCOPE_solicitudes.write') and hasAnyRole('Operador','Administrador')";

    /** Consultar el seguimiento Kafka (atenciones e historial). */
    public static final String OPERACION =
            "hasAuthority('SCOPE_solicitudes.read') and hasAnyRole('Operador','Administrador')";

    /** Mantener el catalogo (crear categorias, renombrar prioridades, ver revisiones). */
    public static final String CATALOGO_ADMIN =
            "hasAuthority('SCOPE_catalogo.admin') and hasRole('Administrador')";
}
