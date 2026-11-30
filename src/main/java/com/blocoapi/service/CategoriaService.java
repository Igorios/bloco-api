package com.blocoapi.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.blocoapi.dto.FavoritarCategoria;
import com.blocoapi.model.Categoria;

import jakarta.servlet.http.HttpServletRequest;

public interface CategoriaService {
    public Page<Categoria> todasCategorias(HttpServletRequest request, String busca, Pageable pageable);    
    public Categoria buscarPorUUID(String idCategoria);
    public Categoria criarCategoria(Categoria categoria);
    public Categoria atualizarCategoria(Categoria categoria, String idCategoria);
    public void deletarCategoria(String idCategoria);
    public Categoria favoritar(String idCategoria, FavoritarCategoria favoritarCategoria);
}
