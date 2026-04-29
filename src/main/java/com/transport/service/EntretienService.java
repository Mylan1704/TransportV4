package com.transport.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.transport.entity.Entretien;
import com.transport.repository.EntretienRepository;

@Service
public class EntretienService {
    @Autowired
    private EntretienRepository entretienRepository;

    public List<Entretien> findAll() { return entretienRepository.findAll(); }
    public Entretien findById(Long id) { return entretienRepository.findById(id).orElse(null); }
    public Entretien save(Entretien entretien) { return entretienRepository.save(entretien); }
    public void deleteById(Long id) { entretienRepository.deleteById(id); }
}