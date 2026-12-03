package com.blocoapi.service;

import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import com.blocoapi.model.Anexo;

import jakarta.servlet.http.HttpServletRequest;

public interface AnexoService {
    public Anexo enviarImagem(HttpServletRequest request, String idCategoria, MultipartFile arquivo);
    public Anexo buscarPorUUID(HttpServletRequest request, String idAnexo);
    public Resource carregarArquivo(Anexo anexo);
    public void deletarAnexo(HttpServletRequest request, String idAnexo);
    public void deletarArquivos(List<Anexo> anexos);
}
