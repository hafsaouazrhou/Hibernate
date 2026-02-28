package com.cinema.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Entity
@Table(name = "reservations")
public class Reservation {

    public enum Statut { EN_ATTENTE, CONFIRMEE, ANNULEE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "spectateur_id", nullable = false)
    private Spectateur spectateur;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "seance_id", nullable = false)
    private Seance seance;

    @Column(name = "nb_billets", nullable = false)
    private int nbBillets = 1;

    @Column(name = "prix_total", nullable = false, precision = 10, scale = 2)
    private BigDecimal prixTotal;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", length = 20)
    private Statut statut = Statut.EN_ATTENTE;

    @Column(name = "date_reservation", updatable = false)
    private LocalDateTime dateReservation;

    @Column(name = "code_reservation", unique = true, length = 30)
    private String codeReservation;

    @PrePersist
    protected void onCreate() {
        if (dateReservation == null) {
            dateReservation = LocalDateTime.now();
        }
    }


    public Reservation() {}


    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Spectateur getSpectateur() { return spectateur; }
    public void setSpectateur(Spectateur spectateur) { this.spectateur = spectateur; }

    public Seance getSeance() { return seance; }
    public void setSeance(Seance seance) { this.seance = seance; }

    public int getNbBillets() { return nbBillets; }
    public void setNbBillets(int nbBillets) { this.nbBillets = nbBillets; }

    public BigDecimal getPrixTotal() { return prixTotal; }
    public void setPrixTotal(BigDecimal prixTotal) { this.prixTotal = prixTotal; }

    public Statut getStatut() { return statut; }
    public void setStatut(Statut statut) { this.statut = statut; }

    public LocalDateTime getDateReservation() { return dateReservation; }
    public void setDateReservation(LocalDateTime dateReservation) { this.dateReservation = dateReservation; }

    public String getCodeReservation() { return codeReservation; }
    public void setCodeReservation(String codeReservation) { this.codeReservation = codeReservation; }

    // ── Helpers pour les vues ──────────────────────────────────────────────────
    public String getSpectateurNom() {
        return spectateur != null ? spectateur.getNomComplet() : "";
    }

    public String getFilmTitre() {
        return seance != null ? seance.getFilmTitre() : "";
    }

    public String getSeanceDateHeureFormatee() {
        return seance != null ? seance.getDateHeureFormatee() : "";
    }

    public String getSeanceSalle() {
        return seance != null ? seance.getSalle() : "";
    }

    public String getDateReservationFormatee() {
        if (dateReservation == null) return "";
        return dateReservation.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }
}
