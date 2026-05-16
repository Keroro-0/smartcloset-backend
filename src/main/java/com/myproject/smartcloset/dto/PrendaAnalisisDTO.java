package com.myproject.smartcloset.dto;

/**
 * Este record funciona como un contenedor simple para almacenar los resultados básicos
 * obtenidos tras analizar la imagen de una prenda. Su objetivo es agrupar la categoría
 * y el color detectados en una sola estructura.
 */
public record PrendaAnalisisDTO(String categoria, String color) {}