package cl.rinconsur.usuarios.dto;

public record UsuarioResponse(
        Long id,
        String nombre,
        String correo,
        String rut,
        String cargo,
        String telefono,
        String direccion,
        String comuna,
        boolean activo,
        Long perfilId,
        String perfilNombre,
        String avatarUrl,
        // true cuando el usuario entro con una clave temporal y tiene que elegir una propia
        boolean debeCambiarClave
) {
    // constructor de antes (sin el campo nuevo) para no romper el codigo que ya lo usaba
    public UsuarioResponse(Long id, String nombre, String correo, String rut, String cargo, String telefono,
                           String direccion, String comuna, boolean activo, Long perfilId, String perfilNombre,
                           String avatarUrl) {
        this(id, nombre, correo, rut, cargo, telefono, direccion, comuna, activo, perfilId, perfilNombre,
                avatarUrl, false);
    }
}
