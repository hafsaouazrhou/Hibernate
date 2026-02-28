package com.cinema.view.seance;

import com.cinema.controller.FilmController;
import com.cinema.controller.SeanceController;
import com.cinema.model.Film;
import com.cinema.model.Seance;
import com.cinema.util.UIConstants;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public class SeanceFormDialog extends JDialog {

    private final SeanceController controller;
    private final FilmController filmController = new FilmController();
    private Seance seance;
    private boolean saved = false;

    private JComboBox<Film> cbFilm;
    private JTextField tfDateHeure, tfSalle, tfCapacite, tfPrix;
    private JComboBox<Seance.TypeSeance> cbType;

    public SeanceFormDialog(Window parent, SeanceController controller, Seance seance) {
        super(parent, seance == null ? "Nouvelle Séance" : "Modifier Séance", ModalityType.APPLICATION_MODAL);
        this.controller = controller;
        this.seance = seance == null ? new Seance() : seance;
        buildUI();
        pack();
        setLocationRelativeTo(parent);
    }

    private void buildUI() {
        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBackground(UIConstants.BG_CARD);
        main.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel title = new JLabel(seance.getId() == 0 ? "Nouvelle Séance" : "Modifier Séance");
        title.setFont(UIConstants.FONT_SUBTITLE);
        title.setForeground(UIConstants.TEXT_PRIMARY);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        main.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 5, 6, 5);
        gbc.anchor = GridBagConstraints.WEST;

        List<Film> films = filmController.getAll();
        cbFilm = new JComboBox<>(films.toArray(new Film[0]));
        UIConstants.styleCombo(cbFilm);
        cbFilm.setPreferredSize(new Dimension(320, 32));

        cbType = new JComboBox<>(Seance.TypeSeance.values());
        UIConstants.styleCombo(cbType);

        tfDateHeure = UIConstants.createTextField();
        tfSalle     = UIConstants.createTextField();
        tfCapacite  = UIConstants.createTextField();
        tfPrix      = UIConstants.createTextField();

        Dimension fs = new Dimension(320, 32);
        tfDateHeure.setPreferredSize(fs);
        tfSalle.setPreferredSize(new Dimension(200, 32));
        tfCapacite.setPreferredSize(new Dimension(100, 32));
        tfPrix.setPreferredSize(new Dimension(100, 32));

        addField(form, gbc, 0, "Film *", cbFilm);
        addField(form, gbc, 1, "Date/Heure * (dd/MM/yyyy HH:mm)", tfDateHeure);
        addField(form, gbc, 2, "Salle *", tfSalle);
        addField(form, gbc, 3, "Type", cbType);
        addField(form, gbc, 4, "Capacité", tfCapacite);
        addField(form, gbc, 5, "Prix (€) *", tfPrix);

        if (seance.getId() != 0) {
            for (int i = 0; i < films.size(); i++) {
                if (films.get(i).getId() == seance.getFilm().getId()) {
                    cbFilm.setSelectedIndex(i); break;
                }
            }
            if (seance.getDateHeure() != null)
                tfDateHeure.setText(seance.getDateHeure()
                    .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
            tfSalle.setText(seance.getSalle());
            if (seance.getTypeSeance() != null) cbType.setSelectedItem(seance.getTypeSeance());
            tfCapacite.setText(String.valueOf(seance.getCapacite()));
            tfPrix.setText(seance.getPrix() != null ? seance.getPrix().toPlainString() : "");
        } else {
            tfCapacite.setText("100");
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
        Film selectedFilm = (Film) cbFilm.getSelectedItem();
        if (selectedFilm == null) { error("Sélectionnez un film."); return; }
        seance.setFilm(selectedFilm);
        seance.setSalle(tfSalle.getText().trim());
        seance.setTypeSeance((Seance.TypeSeance) cbType.getSelectedItem());

        try {
            seance.setDateHeure(LocalDateTime.parse(tfDateHeure.getText().trim(),
                DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
        } catch (DateTimeParseException e) { error("Format date invalide (dd/MM/yyyy HH:mm)"); return; }

        try {
            seance.setCapacite(Integer.parseInt(tfCapacite.getText().trim()));
        } catch (NumberFormatException e) { error("Capacité invalide."); return; }

        try {
            seance.setPrix(new BigDecimal(tfPrix.getText().trim().replace(",", ".")));
        } catch (NumberFormatException e) { error("Prix invalide."); return; }

        if (controller.save(seance)) { saved = true; dispose(); }
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    public boolean isSaved() { return saved; }
}
