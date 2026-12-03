package com.blocoapi.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.blocoapi.dto.FavoritarCategoria;
import com.blocoapi.dto.UsuarioLogado;
import com.blocoapi.model.Anexo;
import com.blocoapi.model.Categoria;
import com.blocoapi.repository.CategoriaRepository;
import com.blocoapi.service.AnexoService;
import com.blocoapi.service.CategoriaService;
import com.blocoapi.service.UsuarioService;

import jakarta.servlet.http.HttpServletRequest;

@Service
public class CategoriaServiceImpl implements CategoriaService {

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private AnexoService anexoService;

    @Override
    public Page<Categoria> todasCategorias(HttpServletRequest request, String busca, Pageable pageable) {
        UsuarioLogado usuarioLogado = usuarioService.dadosUsuarioLogado(request);

        String idUsuario = usuarioLogado.idUsuario();
        UUID uuid = UUID.fromString(idUsuario);

        Page<Categoria> categorias = categoriaRepository.buscarPorUsuarioComFiltro(uuid, busca, pageable);

        categorias.getContent().forEach(categoria -> {
            categoria.setPosts(new ArrayList<>());
            // a listagem só precisa da capa (primeira imagem); a ordem é a mesma de buscarPorUUID
            categoria.setAnexos(new ArrayList<>(categoria.getAnexos().stream().limit(1).toList()));
        });

        return categorias;
    }

    @Override
    public Categoria criarCategoria(Categoria categoria) {
        categoria.setFavorita(false);
        categoria.getPosts().forEach(post -> post.setCategoria(categoria));
        return categoriaRepository.save(categoria);
    }

    @Override
    public Categoria buscarPorUUID(String idCategoria) {

        UUID uuid = UUID.fromString(idCategoria);

        Optional<Categoria> categoriaOptional = categoriaRepository.findById(uuid);

        if (!categoriaOptional.isPresent()) {
            throw new RuntimeException("Não foi possivel encontrar essa categoria");
        }

        Categoria categoriaEncontrada = categoriaOptional.get();
        // categoriaEncontrada.getPosts().stream().forEach(post -> {
        //     if (post.getConteudo().length() >= 200) {
        //         post.setConteudo(post.getConteudo().substring(0, 200));
        //     }
        // });
        return categoriaEncontrada;
    }

    @Override
    public void deletarCategoria(String idCategoria) {
        UUID uuid = UUID.fromString(idCategoria);

        Optional<Categoria> categoriaOptional = categoriaRepository.findById(uuid);

        if (!categoriaOptional.isPresent()) {
            throw new RuntimeException("Não foi possivel encontrar essa categoria");
        }

        // copia a lista antes do delete para apagar os arquivos em disco só depois que o banco confirmar
        List<Anexo> anexos = new ArrayList<>(categoriaOptional.get().getAnexos());

        categoriaRepository.deleteById(uuid);

        anexoService.deletarArquivos(anexos);
    }

    @Override
    public Categoria atualizarCategoria(Categoria categoria, String idCategoria) {

        UUID uuid = UUID.fromString(idCategoria);

        Optional<Categoria> categoriaOptional = categoriaRepository.findById(uuid);

        if (!categoriaOptional.isPresent()) {
            throw new RuntimeException("Não foi possivel encontrar essa categoria");
        }

        // atualizando posts
        categoria.getPosts().forEach(post -> post.setCategoria(categoria));

        Categoria categoriaExistente = categoriaOptional.get();

        BeanUtils.copyProperties(categoria, categoriaExistente, "idCategoria", "anexos");

        return categoriaRepository.save(categoriaExistente);
    }

    @Override
    public Categoria favoritar(String idCategoria, FavoritarCategoria favoritarCategoria) {
        
        UUID uuid = UUID.fromString(idCategoria);

        Optional<Categoria> categoriaOptional = categoriaRepository.findById(uuid);

        if (!categoriaOptional.isPresent()) {
            throw new RuntimeException("Não foi possivel encontrar essa categoria");
        }

        Categoria categoria = categoriaOptional.get();
        categoria.setFavorita(favoritarCategoria.getFavoritar());
        categoria.setPosts(new ArrayList<>());

        return categoriaRepository.save(categoria);
       
    }

}
