package com.myproject.smartcloset.service;

import com.myproject.smartcloset.dto.PrendaAnalisisDTO;
import com.myproject.smartcloset.model.ElementoArmario;
import com.myproject.smartcloset.model.Usuario;
import com.myproject.smartcloset.repository.ElementoArmarioRepository;
import com.myproject.smartcloset.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Esta clase centraliza toda la lógica operativa del armario. Su función
 * principal es orquestar las acciones entre la base de datos y los servicios externos
 * de inteligencia artificial. Se asegura de que cada prenda esté correctamente
 * asociada a un usuario y gestiona el ciclo de vida de los elementos, desde que
 * se analizan por primera vez hasta que se borran o modifican.
 */
@Service
@Transactional(readOnly = true)
public class ArmarioService {

    private final ElementoArmarioRepository armarioRepository;
    private final UsuarioRepository usuarioRepository;
    private final OutfitRecommenderService recommenderService;

    public ArmarioService(ElementoArmarioRepository armarioRepository,
                          UsuarioRepository usuarioRepository,
                          OutfitRecommenderService recommenderService) {
        this.armarioRepository = armarioRepository;
        this.usuarioRepository = usuarioRepository;
        this.recommenderService = recommenderService;
    }

    /**
     * Gestiona el proceso completo de añadir una prenda nueva. Primero verifica que
     * el usuario existe y luego utiliza el servicio de IA para
     * analizar la imagen y extraer automáticamente la categoría y el color.
     * Lo más destacable es que transforma la respuesta de la IA en datos que el
     * sistema puede entender (como el Enum de categorías) antes de persistir la
     * nueva prenda con toda su información ya rellena.
     */
    @Transactional
    public ElementoArmario anadirPrenda(String idFirebase, String urlImagen) throws Exception {
        Usuario usuario = usuarioRepository.findById(idFirebase)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));


        PrendaAnalisisDTO analisisIA = recommenderService.analizarPrendaConVision(urlImagen);

        ElementoArmario nuevaPrenda = new ElementoArmario();
        nuevaPrenda.setUsuario(usuario);
        nuevaPrenda.setUrlImagen(urlImagen);


        nuevaPrenda.setCategoria(ElementoArmario.Categoria.valueOf(analisisIA.categoria()));
        nuevaPrenda.setColor(analisisIA.color());

        return armarioRepository.save(nuevaPrenda);
    }

    /**
     * Permiten recuperar la lista completa de ropa de un usuario, eliminar registros
     * específicos tras comprobar su existencia o actualizar manualmente los detalles
     * de una prenda. En la actualización, el código es capaz de modificar solo los
     * campos que el usuario envíe, respetando el resto de la información original
     * y guardando los cambios de forma segura.
     */
    public List<ElementoArmario> obtenerArmarioPorUsuario(String idFirebase) {
        return armarioRepository.findByUsuarioIdFirebase(idFirebase);
    }

    @Transactional
    public boolean borrarPrenda(Long idPrenda) {
        if (!armarioRepository.existsById(idPrenda)) {
            return false;
        }
        armarioRepository.deleteById(idPrenda);
        return true;
    }

    @Transactional
    public Optional<ElementoArmario> actualizarPrenda(Long idPrenda, String categoria, String color) {
        return armarioRepository.findById(idPrenda).map(prendaExistente -> {
            if (categoria != null && !categoria.isBlank()) {
                prendaExistente.setCategoria(ElementoArmario.Categoria.valueOf(categoria));
            }
            if (color != null && !color.isBlank()) {
                prendaExistente.setColor(color.trim());
            }
            return armarioRepository.save(prendaExistente);
        });
    }
}