package com.myproject.smartcloset.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Esta es la clase AlementoArmario esta clase es la que define como tiene que ser un elemento
 * @NoArgsConstructor
 * @AllArgsConstructor
 * @Getter
 * @Setter
 *
 * Estas anotaciónes son de Lombok y generan los Getters, Setters, constructores.
 *
 * @Entity Idica que esta clase es un JPA que referecia a una tabla de la BD
 * @Table Especifica el nombre de la tabla de la BD
 */

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "elementos_armario")
public class ElementoArmario {


    /**
     * Dentro de Elemento creamos los atributos
     * @Id indicamos que ese atributo es PK en la BD
     * @Column indicamos el nombre de la Columna de la BD a la que referecia ese atributo
     * @GeneratedValue Autoincremento en la BD
     * @JsonIgnore Evita bucles al serializar la respuesta a JSON
     * @ManyToOne Relación Muchos a Uno - Muchas prendas pertenecen a un usuario
     * @JonColum indicamos que ese atributo es FK
     * @Enumerated Guarda el Enum como texto
     */


    // Enum para restringir las categorías posibles de la ropa.
    public enum Categoria {
        Camiseta, Pantalon, Calzado
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @Column(name = "url_imagen", nullable = false)
    private String urlImagen;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Categoria categoria;

    @Column(nullable = false, length = 50)
    private String color;

    @Column(name = "fecha_adicion", insertable = false, updatable = false)
    private LocalDateTime fechaAdicion;
}