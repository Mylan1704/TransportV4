package com.transport.entity;

/**
 * Statuts possibles pour une réservation
 */
public enum ReservationStatus {
    /**
     * Réservation en attente de confirmation
     */
    PENDING,
    
    /**
     * Réservation confirmée
     */
    CONFIRMED,
    
    /**
     * Réservation annulée
     */
    CANCELLED;
    
    public boolean isActive() {
        return this == CONFIRMED || this == PENDING;
    }
    
    public boolean isModifiable() {
        return this == PENDING;
    }
    
    public boolean isCancellable() {
        return this == PENDING || this == CONFIRMED;
    }
}
