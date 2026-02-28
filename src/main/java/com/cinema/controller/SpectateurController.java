package com.cinema.controller;

import com.cinema.dao.SpectateurDAO;
import com.cinema.model.Spectateur;
import com.cinema.view.spectateur.SpectateurView;

import java.util.Collections;
import java.util.List;

public class SpectateurController {

    private final SpectateurDAO dao = new SpectateurDAO();
    private SpectateurView view;

    public void setView(SpectateurView view) { this.view = view; }

    public List<Spectateur> getAll() {
        try {
            return dao.findAll();
        } catch (Exception e) {
            showError("Erreur chargement spectateurs : " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public List<Spectateur> search(String query) {
        try {
            return dao.search(query);
        } catch (Exception e) {
            showError("Erreur recherche : " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public boolean save(Spectateur s) {
        try {
            if (s.getNom() == null || s.getNom().isBlank()) {
                showError("Le nom est obligatoire."); return false;
            }
            if (s.getPrenom() == null || s.getPrenom().isBlank()) {
                showError("Le prénom est obligatoire."); return false;
            }
            if (s.getEmail() == null || s.getEmail().isBlank()) {
                showError("L'email est obligatoire."); return false;
            }
            if (dao.emailExists(s.getEmail(), s.getId())) {
                showError("Cet email est déjà utilisé."); return false;
            }
            if (s.getId() == 0) {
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
            showError("Impossible de supprimer ce spectateur\n(des réservations lui sont peut-être associées).");
            return false;
        }
    }

    private void showError(String msg) {
        if (view != null) view.showError(msg);
    }
}
