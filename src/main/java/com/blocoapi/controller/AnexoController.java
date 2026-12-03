package com.blocoapi.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.blocoapi.model.Anexo;
import com.blocoapi.service.AnexoService;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/v1/anexo")
public class AnexoController {

    @Autowired
    private AnexoService anexoService;

    @GetMapping("/{idAnexo}")
    public ResponseEntity<Resource> baixarAnexo(HttpServletRequest request, @PathVariable String idAnexo) {
        Anexo anexo = anexoService.buscarPorUUID(request, idAnexo);
        Resource arquivo = anexoService.carregarArquivo(anexo);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(anexo.getTipo()))
                .contentLength(anexo.getTamanho())
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.inline().filename(anexo.getNomeOriginal()).build().toString())
                .cacheControl(CacheControl.noStore())
                .body(arquivo);
    }

    @DeleteMapping("/{idAnexo}")
    @ResponseStatus(HttpStatus.OK)
    public void deletarAnexo(HttpServletRequest request, @PathVariable String idAnexo) {
        anexoService.deletarAnexo(request, idAnexo);
    }

}
