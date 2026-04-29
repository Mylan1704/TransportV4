package com.transport.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.transport.entity.Entretien;

public interface EntretienRepository extends JpaRepository<Entretien, Long> {}