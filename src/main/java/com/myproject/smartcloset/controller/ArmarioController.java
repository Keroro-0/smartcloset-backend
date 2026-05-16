package com.myproject.smartcloset.controller;

import com.myproject.smartcloset.dto.ElementoArmarioResponseDTO;
import com.myproject.smartcloset.model.ElementoArmario;
import com.myproject.smartcloset.service.ArmarioService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Este controlador es el punto de entrada para todas las operaciones relacionadas con el
 * armario. Se encarga de recibir las peticiones externas para añadir, consultar,
 * editar o eliminar prendas.
 */
@RestController
@RequestMapping("/api/armario")
@CrossOrigin(origins = "*")
public class ArmarioController {

    private final ArmarioService armarioService;

    public ArmarioController(ArmarioService armarioService) {
        this.armarioService = armarioService;
    }

    public record NuevaPrendaDTO(String idFirebase, String urlImagen) {}
    public record ActualizarPrendaDTO(String categoria, String color) {}

    /**
     * Este método gestiona el alta de nuevas piezas de ropa en el sistema. Recibe la URL de
     * la imagen y el ID del usuario, y se apoya en el servicio para realizar el análisis
     * automático de la prenda antes de guardarla. Al terminar, transforma la entidad
     * resultante en un DTO para confirmar al usuario que la prenda se ha registrado
     * correctamente con todos sus atributos detectados.
     */
    @PostMapping("/anadir")
    public ResponseEntity<ElementoArmarioResponseDTO> anadirPrendaMagica(@RequestBody NuevaPrendaDTO request) throws Exception {
        ElementoArmario prendaGuardada = armarioService.anadirPrenda(request.idFirebase(), request.urlImagen());

        return ResponseEntity.ok(ElementoArmarioResponseDTO.fromEntity(prendaGuardada));
    }

    /**
     * Se encarga de recuperar y mostrar todas las prendas que pertenecen a un usuario
     * concreto identificado por su ID de Firebase. El proceso incluye buscar la lista
     * de elementos en la base de datos y transformar cada uno de ellos al formato de
     * respuesta DTO, asegurando que el cliente reciba una lista.
     */
    @GetMapping("/{idFirebase}")
    public ResponseEntity<List<ElementoArmarioResponseDTO>> obtenerArmario(@PathVariable String idFirebase) {

        List<ElementoArmario> prendas = armarioService.obtenerArmarioPorUsuario(idFirebase);


        List<ElementoArmarioResponseDTO> prendasDTO = prendas.stream()
                .map(ElementoArmarioResponseDTO::fromEntity)
                .collect(Collectors.toList());

        return ResponseEntity.ok(prendasDTO);
    }

    /**
     * Estas funciones gestionan el mantenimiento de las prendas ya existentes. El método
     * de borrado elimina una prenda específica por su identificador único y confirma la
     * operación con un mensaje informativo. Por su parte, el método de actualización
     * permite modificar manualmente la categoría o el color de una prenda, devolviendo
     * la versión actualizada del objeto o un error en caso de que la prenda no exista
     * en el sistema.
     */
    @DeleteMapping("/borrar/{idPrenda}")
    public ResponseEntity<?> borrarPrenda(@PathVariable Long idPrenda) {
        boolean borrado = armarioService.borrarPrenda(idPrenda);
        if (!borrado) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok().body("{\"mensaje\": \"Prenda eliminada correctamente\"}");
    }

    @PutMapping("/actualizar/{idPrenda}")
    public ResponseEntity<ElementoArmarioResponseDTO> actualizarPrenda(
            @PathVariable Long idPrenda,
            @RequestBody ActualizarPrendaDTO request) {

        Optional<ElementoArmario> prendaActualizada = armarioService.actualizarPrenda(idPrenda, request.categoria(), request.color());

        if (prendaActualizada.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(ElementoArmarioResponseDTO.fromEntity(prendaActualizada.get()));
    }
}