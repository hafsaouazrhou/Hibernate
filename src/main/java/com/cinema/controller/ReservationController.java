package com.cinema.controller;

import com.cinema.dao.ReservationDAO;
import com.cinema.dao.SeanceDAO;
import com.cinema.dao.SpectateurDAO;
import com.cinema.model.Reservation;
import com.cinema.model.Seance;
import com.cinema.model.Spectateur;
import com.cinema.view.reservation.ReservationView;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class ReservationController {

    private final ReservationDAO reservationDAO = new ReservationDAO();
    private final SeanceDAO seanceDAO = new SeanceDAO();
    private final SpectateurDAO spectateurDAO = new SpectateurDAO();
    private ReservationView view;

    public void setView(ReservationView view) { this.view = view; }

    public List<Reservation> getAll() {
        try {
            return reservationDAO.findAll();
        } catch (Exception e) {
            showError("Erreur chargement réservations : " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public boolean createReservation(int spectateurId, int seanceId, int nbBillets) {
        try {
            // 1. Charger les entités
            Spectateur spectateur = spectateurDAO.findById(spectateurId);
            Seance seance = seanceDAO.findById(seanceId);

            if (spectateur == null) { showError("Spectateur introuvable."); return false; }
            if (seance == null)     { showError("Séance introuvable."); return false; }

            // 2. Décrémenter les places (requête HQL atomique)
            int updated = seanceDAO.decrementPlaces(seanceId, nbBillets);
            if (updated == 0) {
                showError("Pas assez de places disponibles.\nPlaces restantes : " + seance.getPlacesDisponibles());
                return false;
            }

            // 3. Créer la réservation
            BigDecimal prixTotal = seance.getPrix().multiply(BigDecimal.valueOf(nbBillets));
            Reservation r = new Reservation();
            r.setSpectateur(spectateur);
            r.setSeance(seance);
            r.setNbBillets(nbBillets);
            r.setPrixTotal(prixTotal);
            r.setStatut(Reservation.Statut.CONFIRMEE);
            r.setCodeReservation(generateCode());

            reservationDAO.save(r);
            return true;

        } catch (Exception e) {
            showError("Erreur création réservation : " + e.getMessage());
            return false;
        }
    }

    public boolean annulerReservation(int reservationId) {
        try {
            Reservation r = reservationDAO.findById(reservationId);
            if (r == null) { showError("Réservation introuvable."); return false; }
            if (r.getStatut() == Reservation.Statut.ANNULEE) {
                showError("Cette réservation est déjà annulée."); return false;
            }
            // Mettre à jour le statut
            reservationDAO.updateStatut(reservationId, Reservation.Statut.ANNULEE);
            // Restituer les places
            seanceDAO.restorePlaces(r.getSeance().getId(), r.getNbBillets());
            return true;
        } catch (Exception e) {
            showError("Erreur annulation : " + e.getMessage());
            return false;
        }
    }

    public boolean confirmerReservation(int reservationId) {
        try {
            reservationDAO.updateStatut(reservationId, Reservation.Statut.CONFIRMEE);
            return true;
        } catch (Exception e) {
            showError("Erreur confirmation : " + e.getMessage());
            return false;
        }
    }

    public boolean delete(int id) {
        try {
            reservationDAO.delete(id);
            return true;
        } catch (Exception e) {
            showError("Erreur suppression : " + e.getMessage());
            return false;
        }
    }

    private String generateCode() {
        String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyMMddHHmm"));
        return "RES-" + ts + "-" + (100 + new Random().nextInt(900));
    }

    private void showError(String msg) {
        if (view != null) view.showError(msg);
    }
}
