package com.blocoapi.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Table(name = "categoria")
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Data
public class Categoria {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id_categoria", updatable = false, nullable = false)
    private UUID idCategoria;
    
    private String titulo;
    private String descricao;
    private Boolean favorita;

    @OneToMany(mappedBy = "categoria", cascade = CascadeType.ALL)
    private List<Post> posts = new ArrayList<>();

    @OneToMany(mappedBy = "categoria", cascade = CascadeType.ALL)
    @OrderBy("dataCriada ASC")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private List<Anexo> anexos = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;
    
}
