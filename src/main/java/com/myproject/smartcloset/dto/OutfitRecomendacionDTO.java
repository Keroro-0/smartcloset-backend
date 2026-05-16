package com.myproject.smartcloset.dto;

/**
 * Este record se utiliza para empaquetar y enviar una propuesta de conjunto completa al usuario.
 * Su función es agrupar las tres prendas básicas (camiseta, pantalón y calzado) junto con una
 * breve explicación o "motivo" que justifica por qué se ha elegido esa combinación.
 */
public record OutfitRecomendacionDTO(String camiseta, String pantalon, String calzado, String motivo) {}