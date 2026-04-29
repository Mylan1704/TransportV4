package com.transport.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.transport.entity.Composant;

public interface ComposantRepository extends JpaRepository<Composant, Long> {}