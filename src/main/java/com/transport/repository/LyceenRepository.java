package com.transport.repository;

import com.transport.entity.Lyceen;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LyceenRepository extends JpaRepository<Lyceen, Long> {
}
