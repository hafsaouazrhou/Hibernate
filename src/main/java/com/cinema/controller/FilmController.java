package com.cinema.controller;

import com.cinema.dao.FilmDAO;
import com.cinema.model.Film;
import com.cinema.view.film.FilmView;

import java.util.Collections;
import java.util.List;

public class FilmController {

    private final FilmDAO dao = new FilmDAO();
    private FilmView view;

    public void setView(FilmView view) { this.view = view; }

    public List<Film> getAll() {
        try {
            return dao.findAll();
        } catch (Exception e) {
            showError("Erreur chargement films : " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public List<Film> search(String query) {
        try {
            return dao.search(query);
        } catch (Exception e) {
            showError("Erreur recherche : " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public boolean save(Film f) {
        try {
            if (f.getTitre() == null || f.getTitre().isBlank()) {
                showError("Le titre est obligatoire."); return false;
            }
            if (f.getDuree() <= 0) {
                showError("La durée doit être supérieure à 0."); return false;
            }
            if (f.getId() == 0) {
                dao.save(f);
            } else {
                dao.update(f);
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
            showError("Impossible de supprimer ce film\n(des séances lui sont peut-être associées).");
            return false;
        }
    }

    private void showError(String msg) {
        if (view != null) view.showError(msg);
    }
}
