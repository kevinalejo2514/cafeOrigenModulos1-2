package com.rutaorigen.quindio.common.usuario;

import com.rutaorigen.quindio.common.model.EstadoRegistro;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByCorreoIgnoreCase(String correo);

    boolean existsByCorreoIgnoreCase(String correo);

    Optional<Usuario> findByIdAndRol(Long id, Rol rol);

    @Query("""
            SELECT u FROM Usuario u
            WHERE u.rol = :rol
              AND (:nombre IS NULL OR LOWER(u.nombreCompleto) LIKE LOWER(CONCAT('%', :nombre, '%')))
              AND (:correo IS NULL OR LOWER(u.correo) LIKE LOWER(CONCAT('%', :correo, '%')))
              AND (:estado IS NULL OR u.estado = :estado)
            """)
    Page<Usuario> buscarPorFiltros(
            @Param("rol") Rol rol,
            @Param("nombre") String nombre,
            @Param("correo") String correo,
            @Param("estado") EstadoRegistro estado,
            Pageable pageable);
}
