package com.myproject.smartcloset.repository;

import com.myproject.smartcloset.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Interfaz de repositorio para la entidad Usuario.
 * Esta interfaz nos proporciona las operaciones CRUD bsicas
 */
@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, String> {
}