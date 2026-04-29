package com.transport.entity;

import java.time.LocalTime;

import jakarta.persistence.*;

@Entity
public class Bus {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_bus", nullable = false)
    private String numero;

    private String carrosserie;
    private String marque;
    private String modele;

    @Column(name = "max_sieges", nullable = false)
    private int maxSieges = 20;

    @Column(nullable = false)
    private int capacite;

    @Column(nullable = false)
    private int roues = 6;

    @Column(nullable = false)
    private int vitres = 10;

    @Column(name = "heure_arrivee")
    private LocalTime heureArrivee = LocalTime.of(8, 0);

    @OneToOne
    private Conducteur conducteur;

    // Getters et setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }

    public String getMarque() { return marque; }
    public void setMarque(String marque) { this.marque = marque; }

    public String getModele() { return modele; }
    public void setModele(String modele) { this.modele = modele; }

    public int getMaxSieges() { return maxSieges; }
    public void setMaxSieges(int maxSieges) { this.maxSieges = maxSieges; }

    public String getCarrosserie() { return carrosserie; }
    public void setCarrosserie(String carrosserie) { this.carrosserie = carrosserie; }

    public int getCapacite() { return capacite; }
    public void setCapacite(int capacite) { this.capacite = capacite; }

    public int getRoues() { return roues; }
    public void setRoues(int roues) { this.roues = roues; }

    public int getVitres() { return vitres; }
    public void setVitres(int vitres) { this.vitres = vitres; }

    public LocalTime getHeureArrivee() { return heureArrivee; }
    public void setHeureArrivee(LocalTime heureArrivee) { this.heureArrivee = heureArrivee; }

    public Conducteur getConducteur() { return conducteur; }
    public void setConducteur(Conducteur conducteur) { this.conducteur = conducteur; }
}
