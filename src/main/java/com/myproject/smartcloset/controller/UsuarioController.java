package com.myproject.smartcloset.controller;

import com.myproject.smartcloset.dto.UsuarioResponseDTO;
import com.myproject.smartcloset.model.Usuario;
import com.myproject.smartcloset.repository.UsuarioRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Este controlador gestiona los accesos y el registro de los usuarios en el sistema.
 * Su función es recibir los datos de identidad que vienen de la aplicación y
 * asegurar que el perfil del usuario esté correctamente dado de alta en nuestra
 * propia base de datos para poder asociarle sus prendas y configuraciones.
 */
@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin(origins = "*")
public class UsuarioController {

    private final UsuarioRepository usuarioRepository;

    public UsuarioController(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Este método se encarga de dar de alta a un nuevo usuario o de recuperar sus datos
     * si ya existía previamente. Utiliza el ID de Firebase para buscar en el repositorio;
     * si no encuentra nada, registra al usuario en el sistema. Al finalizar el proceso,
     * devuelve la información del perfil utilizando un formato de respuesta (DTO) que
     * limpia los datos técnicos y entrega solo lo necesario para que la aplicación
     * reconozca la sesión del usuario.
     */
    @PostMapping("/registro")
    public ResponseEntity<UsuarioResponseDTO> registrarUsuario(@RequestBody Usuario usuario) {

        Usuario usuarioGuardado = usuarioRepository.findById(usuario.getIdFirebase())
                .orElseGet(() -> usuarioRepository.save(usuario));

        return ResponseEntity.ok(UsuarioResponseDTO.fromEntity(usuarioGuardado));
    }
}