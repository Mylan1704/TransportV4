package com.transport.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "lyceen")
public class Lyceen {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String nom;

    @Column(nullable = false, length = 50)
    private String prenom;

    @ManyToOne
    @JoinColumn(name = "bus_id")
    private Bus bus;

    public Lyceen() {}

    // Getters et setters...
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public Bus getBus() { return bus; }
    public void setBus(Bus bus) { this.bus = bus; }
}