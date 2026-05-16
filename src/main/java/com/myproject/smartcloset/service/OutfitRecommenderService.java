package com.myproject.smartcloset.service;

import com.myproject.smartcloset.dto.OutfitRecomendacionDTO;
import com.myproject.smartcloset.dto.PrendaAnalisisDTO;
import com.myproject.smartcloset.model.ElementoArmario;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.content.Media;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;
import org.springframework.util.MimeType;
import org.springframework.util.MimeTypeUtils;

import java.io.InputStream;
import java.net.URI;
import java.net.URL;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Este servicio se encarga de conectar nuestro sistema
 * con la IA. Su labor principal es doble: por un lado, es capaz de
 * "leer" una imagen para saber qué prenda es y de qué color, y por otro, analiza todo
 * el armario del usuario para recomendar combinaciones de ropa lógicas basándose
 * en la temperatura y el estado del tiempo actual.
 */
@Service
public class OutfitRecommenderService {

    private final ChatClient chatClient;

    public OutfitRecommenderService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    /**
     * Este método genera sugerencias de conjuntos personalizados. Primero convierte la lista
     * de prendas del usuario en un texto descriptivo y redacta una petición (prompt) muy
     * específica para la IA, indicándole el clima y las reglas que debe seguir. Lo más
     * interesante es que obliga a la IA a devolver exactamente tres combinaciones y a
     * usar solo la ropa que el usuario realmente tiene, entregando el resultado
     * directamente en una lista de objetos listos para usar en el frontend.
     */
    public List<OutfitRecomendacionDTO> generarCombinaciones(String clima, Double temperatura, List<ElementoArmario> armarioUsuario) {
        String descripcionArmario = armarioUsuario.stream()
                .map(item -> item.getCategoria().name() + " de color " + item.getColor())
                .collect(Collectors.joining(", "));


        String prompt = String.format(
                "Eres un asistente de moda experto. El clima de hoy es %s con una temperatura de %s grados Celsius. " +
                        "El usuario tiene la siguiente ropa disponible en su armario: %s. " +
                        "Tu tarea es generar EXACTAMENTE 3 combinaciones de ropa adecuadas para este clima. " +
                        "REGLAS ESTRICTAS:" +
                        "1. Solo puedes usar las prendas listadas arriba." +
                        "2. Cada combinación DEBE incluir una Camiseta, un Pantalon y un Calzado.",
                clima, temperatura, descripcionArmario
        );


        return chatClient.prompt()
                .user(prompt)
                .call()
                .entity(new ParameterizedTypeReference<List<OutfitRecomendacionDTO>>() {});
    }

    /**
     * Esta función permite al sistema "ver" la ropa que el usuario sube. Se encarga de
     * descargar la imagen desde la URL de Firebase, detectar su formato (PNG, JPEG, etc.)
     * y enviársela a la IA junto con instrucciones precisas. La parte más compleja es el
     * procesamiento de los datos binarios de la imagen para que la IA pueda analizarlos y
     * respondernos con la categoría y el color exactos, permitiendo que el registro
     * de ropa sea automático y el usuario no tenga que escribir nada.
     */
    public PrendaAnalisisDTO analizarPrendaConVision(String urlImagenFirebase) {

        String prompt = "Analiza esta prenda de ropa. " +
                "El valor de 'categoria' DEBE ser exactamente uno de estos tres valores " +
                "(respetando mayúsculas y sin cambiar nada): Camiseta, Pantalon, Calzado. " +
                "El valor de 'color' debe ser un color descriptivo en español, por ejemplo: 'Azul marino', 'Rojo'.";

        if (urlImagenFirebase == null || urlImagenFirebase.isBlank()) {
            throw new IllegalArgumentException("La URL de la imagen no puede estar vacía");
        }

        try {
            URL url = URI.create(urlImagenFirebase).toURL();
            byte[] imageBytes;
            try (InputStream is = url.openStream()) {
                imageBytes = is.readAllBytes();
            }

            MimeType mimeType;
            String urlLower = urlImagenFirebase.toLowerCase();
            if (urlLower.contains(".png")) {
                mimeType = MimeTypeUtils.IMAGE_PNG;
            } else if (urlLower.contains(".webp")) {
                mimeType = MimeTypeUtils.parseMimeType("image/webp");
            } else {
                mimeType = MimeTypeUtils.IMAGE_JPEG;
            }

            Media media = new Media(mimeType, new ByteArrayResource(imageBytes));

            return chatClient.prompt()
                    .user(u -> u.text(prompt).media(media))
                    .call()
                    .entity(PrendaAnalisisDTO.class);

        } catch (IllegalArgumentException e) {
            throw new RuntimeException("URL de imagen inválida: " + urlImagenFirebase, e);
        } catch (Exception e) {
            throw new RuntimeException("Error al analizar la imagen con la IA: " + e.getMessage(), e);
        }
    }
}