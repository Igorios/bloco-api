package com.blocoapi.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.blocoapi.model.Categoria;

public interface CategoriaRepository extends JpaRepository<Categoria, UUID> {
    List<Categoria> findAllByUsuario_IdUsuario(UUID idUsuario);

    @Query("""
            SELECT c FROM Categoria c
            WHERE c.usuario.idUsuario = :idUsuario
            AND (
                :busca IS NULL OR :busca = ''
                OR LOWER(c.titulo) LIKE LOWER(CONCAT('%', :busca, '%'))
                OR LOWER(c.descricao) LIKE LOWER(CONCAT('%', :busca, '%'))
            )
            """)
    Page<Categoria> buscarPorUsuarioComFiltro(
            @Param("idUsuario") UUID idUsuario,
            @Param("busca") String busca,
            Pageable pageable);
}