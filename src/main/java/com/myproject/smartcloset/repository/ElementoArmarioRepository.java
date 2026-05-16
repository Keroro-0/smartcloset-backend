package com.myproject.smartcloset.repository;

import com.myproject.smartcloset.model.ElementoArmario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Interfaz de repositorio para la entidad ElementoArmario.
 * Esta interfaz nos proporciona las operaciones CRUD bsicas
 */
@Repository
public interface ElementoArmarioRepository extends JpaRepository<ElementoArmario, Long> {

    /**
     * Busca y devuelve todos los elementos del armario que pertenecen a un usuario específico
     * basándose en su identificador único de Firebase.
     */
    List<ElementoArmario> findByUsuarioIdFirebase(String idFirebase);
}