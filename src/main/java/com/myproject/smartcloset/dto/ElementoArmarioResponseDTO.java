package com.myproject.smartcloset.dto;

import com.myproject.smartcloset.model.ElementoArmario;
import java.time.LocalDateTime;

/**
 * Este record define la estructura de los datos que se envían al cliente cuando se consulta
 * una prenda del armario. Al ser un DTO (Objeto de Transferencia de Datos), su función
 * es agrupar solo la información necesaria para la interfaz, asegurando que los datos
 * sean inmutables y lleguen al frontend de forma limpia y organizada.
 */
public record ElementoArmarioResponseDTO(
        Long id,
        String urlImagen,
        String categoria,
        String color,
        LocalDateTime fechaAdicion
) {

    /**
     * Este método estático se encarga de transformar un objeto de la base de datos
     * en este formato de respuesta específica. Durante la conversión, extrae los valores
     * principales y convierte el enumerado de la categoría en una cadena de texto, lo que
     * facilita que la aplicación cliente pueda mostrar la información sin necesidad de
     * conocer la lógica interna del backend.
     */
    public static ElementoArmarioResponseDTO fromEntity(ElementoArmario entidad) {
        return new ElementoArmarioResponseDTO(
                entidad.getId(),
                entidad.getUrlImagen(),
                entidad.getCategoria().name(), // Convertimos el Enum a String
                entidad.getColor(),
                entidad.getFechaAdicion()
        );
    }
}