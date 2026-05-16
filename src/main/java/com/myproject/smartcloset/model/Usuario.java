package com.myproject.smartcloset.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;


/**
 * Esta es la clase Usuario esta clase es la que define como tiene que ser un usuario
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
@Table(name = "usuarios")
public class Usuario {

    /**
     * Dentro de Usuario creamos los atributos
     * @Id indicamos que ese atributo es PK en la BD
     * @Column indicamos el nombre de la Columna de la BD a la que referecia ese atributo
     */


    @Id
    @Column(name = "id_firebase", length = 128)
    private String idFirebase;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(length = 100)
    private String nombre;

    @Column(name = "fecha_registro", insertable = false, updatable = false)
    private LocalDateTime fechaRegistro;
}