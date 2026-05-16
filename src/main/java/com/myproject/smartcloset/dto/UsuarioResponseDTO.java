package com.myproject.smartcloset.dto;

import com.myproject.smartcloset.model.Usuario;
import java.time.LocalDateTime;

/**
 * Este record define la estructura de datos que se envía al cliente cuando se solicita
 * la información de un perfil de usuario. Su función es actuar como un filtro,
 * seleccionando únicamente los datos necesarios para la visualización en la aplicación.
 */
public record UsuarioResponseDTO(
        String idFirebase,
        String email,
        String nombre,
        LocalDateTime fechaRegistro
) {

    /**
     * Este método se encarga de convertir una entidad de usuario de la base de datos
     * directamente en este formato de respuesta. Facilita la transferencia de datos
     * al mapear automáticamente el identificador de Firebase.
     */
    public static UsuarioResponseDTO fromEntity(Usuario usuario) {
        return new UsuarioResponseDTO(
                usuario.getIdFirebase(),
                usuario.getEmail(),
                usuario.getNombre(),
                usuario.getFechaRegistro()
        );
    }
}