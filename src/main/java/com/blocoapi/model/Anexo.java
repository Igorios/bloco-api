package com.blocoapi.model;

import java.util.Date;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// @Getter/@Setter (e não @Data) para evitar recursão de hashCode/toString com Categoria
@Table(name = "anexo")
@Entity
@NoArgsConstructor
@Getter
@Setter
public class Anexo {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id_anexo", updatable = false, nullable = false)
    private UUID idAnexo;

    @Column(name = "nome_original", nullable = false)
    private String nomeOriginal;

    @Column(name = "nome_armazenado", nullable = false, unique = true)
    @JsonIgnore
    private String nomeArmazenado;

    @Column(nullable = false)
    private String tipo;

    @Column(nullable = false)
    private Long tamanho;

    @Temporal(TemporalType.TIMESTAMP)
    @JsonFormat(pattern = "dd/MM/yyyy HH:mm:ss", timezone = "America/Sao_Paulo")
    @Column(name = "data_criada", updatable = false)
    private Date dataCriada;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_categoria", nullable = false)
    @JsonIgnore
    private Categoria categoria;

    @PrePersist
    public void preCreate() {
        this.dataCriada = new Date();
    }

}
