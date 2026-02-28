package com.cinema.view.spectateur;

import com.cinema.controller.SpectateurController;
import com.cinema.model.Spectateur;
import com.cinema.util.UIConstants;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class SpectateurFormDialog extends JDialog {

    private final SpectateurController controller;
    private Spectateur spectateur;
    private boolean saved = false;

    private JTextField tfNom, tfPrenom, tfEmail, tfTel, tfDateNaissance;

    public SpectateurFormDialog(Window parent, SpectateurController controller, Spectateur spectateur) {
        super(parent, spectateur == null ? "Nouveau Spectateur" : "Modifier Spectateur",
              ModalityType.APPLICATION_MODAL);
        this.controller = controller;
        this.spectateur = spectateur == null ? new Spectateur() : spectateur;
        buildUI();
        pack();
        setLocationRelativeTo(parent);
    }

    private void buildUI() {
        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBackground(UIConstants.BG_CARD);
        main.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel title = new JLabel(spectateur.getId() == 0 ? "Nouveau Spectateur" : "Modifier Spectateur");
        title.setFont(UIConstants.FONT_SUBTITLE);
        title.setForeground(UIConstants.TEXT_PRIMARY);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        main.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 5, 6, 5);
        gbc.anchor = GridBagConstraints.WEST;

        tfNom           = UIConstants.createTextField();
        tfPrenom        = UIConstants.createTextField();
        tfEmail         = UIConstants.createTextField();
        tfTel           = UIConstants.createTextField();
        tfDateNaissance = UIConstants.createTextField();

        Dimension fs = new Dimension(280, 32);
        tfNom.setPreferredSize(fs); tfPrenom.setPreferredSize(fs);
        tfEmail.setPreferredSize(fs); tfTel.setPreferredSize(fs);
        tfDateNaissance.setPreferredSize(fs);

        addField(form, gbc, 0, "Nom *", tfNom);
        addField(form, gbc, 1, "Prénom *", tfPrenom);
        addField(form, gbc, 2, "Email *", tfEmail);
        addField(form, gbc, 3, "Téléphone", tfTel);
        addField(form, gbc, 4, "Naissance (dd/MM/yyyy)", tfDateNaissance);

        if (spectateur.getId() != 0) {
            tfNom.setText(spectateur.getNom());
            tfPrenom.setText(spectateur.getPrenom());
            tfEmail.setText(spectateur.getEmail());
            tfTel.setText(spectateur.getTelephone() != null ? spectateur.getTelephone() : "");
            if (spectateur.getDateNaissance() != null)
                tfDateNaissance.setText(spectateur.getDateNaissance()
                    .format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        }

        main.add(form, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPanel.setOpaque(false);
        JButton btnSave   = UIConstants.createButton("💾 Enregistrer", UIConstants.ACCENT);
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
        spectateur.setNom(tfNom.getText().trim());
        spectateur.setPrenom(tfPrenom.getText().trim());
        spectateur.setEmail(tfEmail.getText().trim());
        spectateur.setTelephone(tfTel.getText().trim());

        String dateStr = tfDateNaissance.getText().trim();
        if (!dateStr.isEmpty()) {
            try {
                spectateur.setDateNaissance(LocalDate.parse(dateStr,
                    DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Format date invalide (dd/MM/yyyy)", "Erreur",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        if (controller.save(spectateur)) { saved = true; dispose(); }
    }

    public boolean isSaved() { return saved; }
}
