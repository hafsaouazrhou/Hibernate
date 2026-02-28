package com.cinema.controller;

import com.cinema.dao.SeanceDAO;
import com.cinema.model.Seance;
import com.cinema.view.seance.SeanceView;

import java.util.Collections;
import java.util.List;

public class SeanceController {

    private final SeanceDAO dao = new SeanceDAO();
    private SeanceView view;

    public void setView(SeanceView view) { this.view = view; }

    public List<Seance> getAll() {
        try {
            return dao.findAll();
        } catch (Exception e) {
            showError("Erreur chargement séances : " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public List<Seance> getByFilm(int filmId) {
        try {
            return dao.findByFilm(filmId);
        } catch (Exception e) {
            showError("Erreur : " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public boolean save(Seance s) {
        try {
            if (s.getFilm() == null) {
                showError("Veuillez sélectionner un film."); return false;
            }
            if (s.getSalle() == null || s.getSalle().isBlank()) {
                showError("La salle est obligatoire."); return false;
            }
            if (s.getPrix() == null || s.getPrix().doubleValue() <= 0) {
                showError("Le prix doit être supérieur à 0."); return false;
            }
            if (s.getDateHeure() == null) {
                showError("La date/heure est obligatoire."); return false;
            }
            if (s.getId() == 0) {
                s.setPlacesDisponibles(s.getCapacite()); // initialisation
                dao.save(s);
            } else {
                dao.update(s);
            }
            return true;
        } catch (Exception e) {
            showError("Erreur sauvegarde : " + e.getMessage());
            return false;
        }
    }

    public boolean delete(int id) {
        try {
            dao.delete(id);
            return true;
        } catch (Exception e) {
            showError("Impossible de supprimer cette séance\n(des réservations lui sont peut-être associées).");
            return false;
        }
    }

    private void showError(String msg) {
        if (view != null) view.showError(msg);
    }
}
