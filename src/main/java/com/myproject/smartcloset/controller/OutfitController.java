package com.myproject.smartcloset.controller;

import com.myproject.smartcloset.dto.OutfitRecomendacionDTO;
import com.myproject.smartcloset.exception.OutfitGenerationException;
import com.myproject.smartcloset.model.ElementoArmario;
import com.myproject.smartcloset.repository.ElementoArmarioRepository;
import com.myproject.smartcloset.service.OutfitRecommenderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Este controlador se encarga de gestionar las solicitudes de sugerencias de vestimenta.
 * Permite que la aplicación solicite combinaciones de ropa inteligentes basadas
 * en el contenido real del armario del usuario y factores externos.
 */
@RestController
@RequestMapping("/api/outfits")
@CrossOrigin(origins = "*")
public class OutfitController {

    private final OutfitRecommenderService recommenderService;
    private final ElementoArmarioRepository elementoArmarioRepository;

    public OutfitController(OutfitRecommenderService recommenderService, ElementoArmarioRepository elementoArmarioRepository) {
        this.recommenderService = recommenderService;
        this.elementoArmarioRepository = elementoArmarioRepository;
    }

    /**
     * Este método procesa la petición de recomendaciones diarias del usuario.
     * Recibe por parámetros el clima y la temperatura actual, busca en la base de datos
     * todas las prendas disponibles para ese usuario y las envía al servicio de
     * recomendación. Se encarga además de validar que el usuario tenga ropa registrada
     * antes de intentar generar el conjunto y de capturar cualquier problema que
     * pueda surgir durante el análisis de la IA para informar correctamente al cliente.
     */
    @GetMapping("/recomendaciones/{idFirebase}")
    public ResponseEntity<List<OutfitRecomendacionDTO>> obtenerRecomendacionesDiarias(
            @PathVariable String idFirebase,
            @RequestParam String clima,
            @RequestParam Double temperatura) {

        List<ElementoArmario> armarioUsuario = elementoArmarioRepository.findByUsuarioIdFirebase(idFirebase);

        if (armarioUsuario.isEmpty()) {
            throw new IllegalArgumentException("El armario está vacío. ¡Añade algunas prendas primero!");
        }

        try {

            List<OutfitRecomendacionDTO> recomendaciones = recommenderService.generarCombinaciones(clima, temperatura, armarioUsuario);
            return ResponseEntity.ok(recomendaciones);
        } catch (Exception e) {

            throw new OutfitGenerationException("Hubo un problema al generar las combinaciones con la IA.");
        }
    }
}