package com.blocoapi.service.impl;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.PathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.blocoapi.dto.UsuarioLogado;
import com.blocoapi.model.Anexo;
import com.blocoapi.model.Categoria;
import com.blocoapi.repository.AnexoRepository;
import com.blocoapi.repository.CategoriaRepository;
import com.blocoapi.service.AnexoService;
import com.blocoapi.service.UsuarioService;

import jakarta.servlet.http.HttpServletRequest;

@Service
public class AnexoServiceImpl implements AnexoService {

    private static final Logger log = LoggerFactory.getLogger(AnexoServiceImpl.class);

    private static final int TAMANHO_NOME_ORIGINAL = 255;

    @Value("${app.upload-dir}")
    private String uploadDir;

    @Autowired
    private AnexoRepository anexoRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private UsuarioService usuarioService;

    @Override
    public Anexo enviarImagem(HttpServletRequest request, String idCategoria, MultipartFile arquivo) {

        Categoria categoria = buscarCategoriaDoUsuario(request, idCategoria);

        if (arquivo == null || arquivo.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Arquivo não informado");
        }

        TipoImagem tipoImagem = detectarTipoImagem(arquivo);

        String nomeArmazenado = UUID.randomUUID() + "." + tipoImagem.extensao();
        Path destino = resolverCaminho(nomeArmazenado);

        try {
            Files.createDirectories(destino.getParent());
            try (InputStream entrada = arquivo.getInputStream()) {
                Files.copy(entrada, destino, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            log.error("Falha ao gravar anexo em disco", e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Não foi possível salvar o arquivo");
        }

        Anexo anexo = new Anexo();
        anexo.setNomeOriginal(normalizarNomeOriginal(arquivo.getOriginalFilename()));
        anexo.setNomeArmazenado(nomeArmazenado);
        anexo.setTipo(tipoImagem.contentType());
        anexo.setTamanho(arquivo.getSize());
        anexo.setCategoria(categoria);

        try {
            return anexoRepository.save(anexo);
        } catch (RuntimeException e) {
            // evita arquivo órfão em disco se o banco falhar
            apagarArquivo(nomeArmazenado);
            throw e;
        }
    }

    @Override
    public Anexo buscarPorUUID(HttpServletRequest request, String idAnexo) {
        UUID uuid = converterUUID(idAnexo, "Anexo não encontrado");

        Anexo anexo = anexoRepository.findById(uuid)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Anexo não encontrado"));

        // o anexo herda o dono da categoria; não revelamos a existência para outros usuários
        validarDono(request, anexo.getCategoria(), "Anexo não encontrado");

        return anexo;
    }

    @Override
    public Resource carregarArquivo(Anexo anexo) {
        Path caminho = resolverCaminho(anexo.getNomeArmazenado());

        if (!Files.isReadable(caminho)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Arquivo do anexo não encontrado");
        }

        return new PathResource(caminho);
    }

    @Override
    public void deletarAnexo(HttpServletRequest request, String idAnexo) {
        Anexo anexo = buscarPorUUID(request, idAnexo);

        anexoRepository.delete(anexo);
        apagarArquivo(anexo.getNomeArmazenado());
    }

    @Override
    public void deletarArquivos(List<Anexo> anexos) {
        anexos.forEach(anexo -> apagarArquivo(anexo.getNomeArmazenado()));
    }

    private Categoria buscarCategoriaDoUsuario(HttpServletRequest request, String idCategoria) {
        UUID uuid = converterUUID(idCategoria, "Categoria não encontrada");

        Categoria categoria = categoriaRepository.findById(uuid)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoria não encontrada"));

        validarDono(request, categoria, "Categoria não encontrada");

        return categoria;
    }

    private void validarDono(HttpServletRequest request, Categoria categoria, String mensagem) {
        UsuarioLogado usuarioLogado = usuarioService.dadosUsuarioLogado(request);

        boolean dono = categoria.getUsuario() != null
                && categoria.getUsuario().getIdUsuario() != null
                && categoria.getUsuario().getIdUsuario().toString().equals(usuarioLogado.idUsuario());

        if (!dono) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, mensagem);
        }
    }

    private UUID converterUUID(String id, String mensagem) {
        try {
            return UUID.fromString(id);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, mensagem);
        }
    }

    // Só o nome gerado pelo servidor chega aqui, mas a checagem protege contra path traversal mesmo assim
    private Path resolverCaminho(String nomeArmazenado) {
        Path raiz = Paths.get(uploadDir).toAbsolutePath().normalize();
        Path caminho = raiz.resolve(nomeArmazenado).normalize();

        if (!caminho.startsWith(raiz)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nome de arquivo inválido");
        }

        return caminho;
    }

    private void apagarArquivo(String nomeArmazenado) {
        try {
            Files.deleteIfExists(resolverCaminho(nomeArmazenado));
        } catch (IOException e) {
            log.warn("Não foi possível apagar o arquivo do anexo {}", nomeArmazenado);
        }
    }

    private String normalizarNomeOriginal(String nomeOriginal) {
        if (nomeOriginal == null || nomeOriginal.isBlank()) {
            return "imagem";
        }

        // remove qualquer caminho enviado pelo cliente
        String nome = Paths.get(nomeOriginal.replace("\\", "/")).getFileName().toString().trim();

        if (nome.isEmpty()) {
            return "imagem";
        }

        return nome.length() > TAMANHO_NOME_ORIGINAL ? nome.substring(0, TAMANHO_NOME_ORIGINAL) : nome;
    }

    // Identifica a imagem pelos primeiros bytes (assinatura), ignorando content-type/extensão do cliente.
    // SVG fica de fora de propósito (pode carregar script).
    private TipoImagem detectarTipoImagem(MultipartFile arquivo) {
        byte[] cabecalho = new byte[12];
        int lidos;

        try (InputStream entrada = arquivo.getInputStream()) {
            lidos = entrada.readNBytes(cabecalho, 0, cabecalho.length);
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Não foi possível ler o arquivo");
        }

        if (lidos >= 3 && (cabecalho[0] & 0xFF) == 0xFF && (cabecalho[1] & 0xFF) == 0xD8 && (cabecalho[2] & 0xFF) == 0xFF) {
            return TipoImagem.JPEG;
        }

        if (lidos >= 8 && Arrays.equals(Arrays.copyOf(cabecalho, 8),
                new byte[] { (byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A })) {
            return TipoImagem.PNG;
        }

        if (lidos >= 6) {
            String inicio = new String(cabecalho, 0, 6, StandardCharsets.ISO_8859_1);
            if (inicio.equals("GIF87a") || inicio.equals("GIF89a")) {
                return TipoImagem.GIF;
            }
        }

        if (lidos >= 12
                && new String(cabecalho, 0, 4, StandardCharsets.ISO_8859_1).equals("RIFF")
                && new String(cabecalho, 8, 4, StandardCharsets.ISO_8859_1).equals("WEBP")) {
            return TipoImagem.WEBP;
        }

        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Apenas imagens JPEG, PNG, GIF ou WEBP são permitidas");
    }

    private enum TipoImagem {
        JPEG("jpg", "image/jpeg"),
        PNG("png", "image/png"),
        GIF("gif", "image/gif"),
        WEBP("webp", "image/webp");

        private final String extensao;
        private final String contentType;

        TipoImagem(String extensao, String contentType) {
            this.extensao = extensao;
            this.contentType = contentType;
        }

        String extensao() {
            return extensao;
        }

        String contentType() {
            return contentType;
        }
    }

}
