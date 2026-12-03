package com.blocoapi.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.blocoapi.dto.FavoritarCategoria;
import com.blocoapi.dto.PageResponse;
import com.blocoapi.model.Anexo;
import com.blocoapi.model.Categoria;
import com.blocoapi.service.AnexoService;
import com.blocoapi.service.CategoriaService;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/v1/categoria")
public class CategoriaController {

    @Autowired
    private CategoriaService categoriaService;

    @Autowired
    private AnexoService anexoService;

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public PageResponse<Categoria> todasCategorias(
            HttpServletRequest request,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "6") int size,
            @RequestParam(required = false) String busca) {

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Order.desc("favorita"), Sort.Order.asc("idCategoria")));

        Page<Categoria> categorias = categoriaService.todasCategorias(request, busca, pageable);

        return PageResponse.from(categorias);
    }
    
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Categoria criandoCategoria(@RequestBody Categoria categoria) {
        Categoria novaCategoria = categoriaService.criarCategoria(categoria);
        return novaCategoria;
    }

    @GetMapping("/{idCategoria}")
    @ResponseStatus(HttpStatus.OK)
    public Categoria buscarCategoriaPorUUID(@PathVariable String idCategoria) {
        return categoriaService.buscarPorUUID(idCategoria);
    }
    
    @DeleteMapping("/{idCategoria}")
    @ResponseStatus(HttpStatus.OK)  
    public void deletarCategoria(@PathVariable String idCategoria) {
        categoriaService.deletarCategoria(idCategoria);
    }
    
    @PutMapping("/{idCategoria}")
    @ResponseStatus(HttpStatus.OK)
    public Categoria atualizarCategoria(@PathVariable String idCategoria, @RequestBody Categoria categoria) {
        return categoriaService.atualizarCategoria(categoria, idCategoria);
    }
    
    @PostMapping(value = "/{idCategoria}/anexo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public Anexo enviarAnexo(HttpServletRequest request, @PathVariable String idCategoria, @RequestParam("arquivo") MultipartFile arquivo) {
        return anexoService.enviarImagem(request, idCategoria, arquivo);
    }

    @PatchMapping("/favoritar/{idCategoria}")
    @ResponseStatus(HttpStatus.OK)
    public Categoria favoritarCategoria(@PathVariable String idCategoria, @RequestBody FavoritarCategoria favoritarCategoria) {
        return categoriaService.favoritar(idCategoria, favoritarCategoria);
    }

}
