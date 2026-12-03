package com.blocoapi.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.blocoapi.model.Anexo;

public interface AnexoRepository extends JpaRepository<Anexo, UUID> {
}
