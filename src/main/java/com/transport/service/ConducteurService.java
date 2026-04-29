package com.transport.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.transport.entity.Conducteur;
import com.transport.repository.ConducteurRepository;

@Service
public class ConducteurService {
    @Autowired
    private ConducteurRepository conducteurRepository;

    public List<Conducteur> findAll() {
        return conducteurRepository.findAll();
    }

    public Conducteur findById(Long id) {
        return conducteurRepository.findById(id).orElse(null);
    }

    public Conducteur save(Conducteur conducteur) {
        return conducteurRepository.save(conducteur);
    }

    public void deleteById(Long id) {
        conducteurRepository.deleteById(id);
    }
}