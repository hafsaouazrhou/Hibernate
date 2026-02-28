package com.cinema.view.film;

import com.cinema.controller.FilmController;
import com.cinema.model.Film;
import com.cinema.util.UIConstants;

import javax.swing.*;
import java.awt.*;

public class FilmFormDialog extends JDialog {

    private final FilmController controller;
    private Film film;
    private boolean saved = false;

    private JTextField tfTitre, tfGenre, tfRealisateur, tfDuree, tfAge;
    private JTextArea taDescription;

    public FilmFormDialog(Window parent, FilmController controller, Film film) {
        super(parent, film == null ? "Nouveau Film" : "Modifier Film", ModalityType.APPLICATION_MODAL);
        this.controller = controller;
        this.film = film == null ? new Film() : film;
        buildUI();
        pack();
        setLocationRelativeTo(parent);
    }

    private void buildUI() {
        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBackground(UIConstants.BG_CARD);
        main.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel title = new JLabel(film.getId() == 0 ? "Nouveau Film" : "Modifier Film");
        title.setFont(UIConstants.FONT_SUBTITLE);
        title.setForeground(UIConstants.TEXT_PRIMARY);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        main.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 5, 6, 5);
        gbc.anchor = GridBagConstraints.WEST;

        tfTitre       = UIConstants.createTextField();
        tfGenre       = UIConstants.createTextField();
        tfRealisateur = UIConstants.createTextField();
        tfDuree       = UIConstants.createTextField();
        tfAge         = UIConstants.createTextField();
        taDescription = UIConstants.createTextArea();

        Dimension fs = new Dimension(300, 32);
        tfTitre.setPreferredSize(fs); tfGenre.setPreferredSize(fs);
        tfRealisateur.setPreferredSize(fs);
        tfDuree.setPreferredSize(new Dimension(100, 32));
        tfAge.setPreferredSize(new Dimension(100, 32));

        addField(form, gbc, 0, "Titre *", tfTitre);
        addField(form, gbc, 1, "Genre", tfGenre);
        addField(form, gbc, 2, "Réalisateur", tfRealisateur);
        addField(form, gbc, 3, "Durée (min) *", tfDuree);
        addField(form, gbc, 4, "Âge minimum", tfAge);

        gbc.gridx = 0; gbc.gridy = 5; gbc.anchor = GridBagConstraints.NORTHWEST;
        form.add(UIConstants.createLabel("Description"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.BOTH;
        JScrollPane sp = new JScrollPane(taDescription);
        sp.setPreferredSize(new Dimension(300, 80));
        sp.getViewport().setBackground(new Color(30, 42, 80));
        sp.setBorder(BorderFactory.createLineBorder(UIConstants.BORDER));
        form.add(sp, gbc);

        if (film.getId() != 0) {
            tfTitre.setText(film.getTitre());
            tfGenre.setText(film.getGenre() != null ? film.getGenre() : "");
            tfRealisateur.setText(film.getRealisateur() != null ? film.getRealisateur() : "");
            tfDuree.setText(String.valueOf(film.getDuree()));
            tfAge.setText(String.valueOf(film.getAgeMinimum()));
            taDescription.setText(film.getDescription() != null ? film.getDescription() : "");
        }

        main.add(form, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPanel.setOpaque(false);
        JButton btnSave   = UIConstants.createButton(" Enregistrer", UIConstants.ACCENT);
        JButton btnCancel = UIConstants.createButton("Annuler", UIConstants.PRIMARY_LIGHT);
        btnSave.addActionListener(e -> save());
        btnCancel.addActionListener(e -> dispose());
        btnPanel.add(btnCancel); btnPanel.add(btnSave);
        main.add(btnPanel, BorderLayout.SOUTH);

        setContentPane(main);
        setResizable(false);
    }

    private void addField(JPanel form, GridBagConstraints gbc, int row, String lbl, JComponent field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.fill = GridBagConstraints.NONE;
        form.add(UIConstants.createLabel(lbl), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        form.add(field, gbc);
    }

    private void save() {
        film.setTitre(tfTitre.getText().trim());
        film.setGenre(tfGenre.getText().trim());
        film.setRealisateur(tfRealisateur.getText().trim());
        film.setDescription(taDescription.getText().trim());
        try {
            film.setDuree(Integer.parseInt(tfDuree.getText().trim()));
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Durée invalide.", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            String a = tfAge.getText().trim();
            film.setAgeMinimum(a.isEmpty() ? 0 : Integer.parseInt(a));
        } catch (NumberFormatException e) { film.setAgeMinimum(0); }

        if (controller.save(film)) { saved = true; dispose(); }
    }

    public boolean isSaved() { return saved; }
}
