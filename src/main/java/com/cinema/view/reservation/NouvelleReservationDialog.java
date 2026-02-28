package com.cinema.view.reservation;

import com.cinema.controller.ReservationController;
import com.cinema.controller.SeanceController;
import com.cinema.controller.SpectateurController;
import com.cinema.model.Seance;
import com.cinema.model.Spectateur;
import com.cinema.util.UIConstants;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

public class NouvelleReservationDialog extends JDialog {

    private final ReservationController controller;
    private boolean saved = false;

    private JComboBox<Spectateur> cbSpectateur;
    private JComboBox<Seance> cbSeance;
    private JSpinner spBillets;
    private JLabel lblTotal, lblDispo;

    public NouvelleReservationDialog(Window parent, ReservationController controller) {
        super(parent, "Nouvelle Réservation", ModalityType.APPLICATION_MODAL);
        this.controller = controller;
        buildUI();
        pack();
        setLocationRelativeTo(parent);
    }

    private void buildUI() {
        JPanel main = new JPanel(new BorderLayout(10, 15));
        main.setBackground(UIConstants.BG_CARD);
        main.setBorder(BorderFactory.createEmptyBorder(25, 30, 20, 30));

        JLabel title = new JLabel("  Nouvelle Réservation");
        title.setFont(UIConstants.FONT_SUBTITLE);
        title.setForeground(UIConstants.TEXT_PRIMARY);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        main.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.anchor = GridBagConstraints.WEST;

        List<Spectateur> spectateurs = new SpectateurController().getAll();
        cbSpectateur = new JComboBox<>(spectateurs.toArray(new Spectateur[0]));
        UIConstants.styleCombo(cbSpectateur);
        cbSpectateur.setPreferredSize(new Dimension(370, 34));

        List<Seance> seances = new SeanceController().getAll();
        cbSeance = new JComboBox<>(seances.toArray(new Seance[0]));
        UIConstants.styleCombo(cbSeance);
        cbSeance.setPreferredSize(new Dimension(370, 34));

        spBillets = new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));
        spBillets.setPreferredSize(new Dimension(80, 34));
        spBillets.setFont(UIConstants.FONT_BODY);

        lblDispo  = new JLabel("Disponibles : -");
        lblDispo.setFont(UIConstants.FONT_SMALL);
        lblDispo.setForeground(UIConstants.SUCCESS);

        lblTotal = new JLabel("0.00 €");
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTotal.setForeground(UIConstants.ACCENT);

        cbSeance.addActionListener(e -> updateInfo());
        spBillets.addChangeListener(e -> updateInfo());

        addField(form, gbc, 0, "Spectateur *", cbSpectateur);
        addField(form, gbc, 1, "Séance *", cbSeance);

        gbc.gridx = 0; gbc.gridy = 2;
        form.add(UIConstants.createLabel("Nb. Billets *"), gbc);
        gbc.gridx = 1;
        JPanel billPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        billPanel.setOpaque(false);
        billPanel.add(spBillets); billPanel.add(lblDispo);
        form.add(billPanel, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        form.add(UIConstants.createLabel("Prix total"), gbc);
        gbc.gridx = 1;
        form.add(lblTotal, gbc);

        main.add(form, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPanel.setOpaque(false);
        JButton btnSave   = UIConstants.createButton("✔ Réserver", UIConstants.ACCENT);
        JButton btnCancel = UIConstants.createButton("Annuler", UIConstants.PRIMARY_LIGHT);
        btnSave.setPreferredSize(new Dimension(130, 36));
        btnSave.addActionListener(e -> save());
        btnCancel.addActionListener(e -> dispose());
        btnPanel.add(btnCancel); btnPanel.add(btnSave);
        main.add(btnPanel, BorderLayout.SOUTH);

        setContentPane(main);
        setResizable(false);
        updateInfo();
    }

    private void updateInfo() {
        Seance s = (Seance) cbSeance.getSelectedItem();
        if (s == null) return;
        lblDispo.setText("Disponibles : " + s.getPlacesDisponibles());
        lblDispo.setForeground(s.getPlacesDisponibles() > 5 ? UIConstants.SUCCESS : UIConstants.DANGER);
        int nb = (int) spBillets.getValue();
        if (s.getPrix() != null) {
            lblTotal.setText(String.format("%.2f €", s.getPrix().multiply(BigDecimal.valueOf(nb))));
        }
    }

    private void addField(JPanel form, GridBagConstraints gbc, int row, String lbl, JComponent field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.fill = GridBagConstraints.NONE;
        form.add(UIConstants.createLabel(lbl), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        form.add(field, gbc);
    }

    private void save() {
        Spectateur spectateur = (Spectateur) cbSpectateur.getSelectedItem();
        Seance seance = (Seance) cbSeance.getSelectedItem();
        if (spectateur == null || seance == null) {
            JOptionPane.showMessageDialog(this, "Spectateur et séance sont requis.", "Erreur",
                JOptionPane.ERROR_MESSAGE); return;
        }
        int nb = (int) spBillets.getValue();
        if (controller.createReservation(spectateur.getId(), seance.getId(), nb)) {
            JOptionPane.showMessageDialog(this, " Réservation créée avec succès !", "Succès",
                JOptionPane.INFORMATION_MESSAGE);
            saved = true;
            dispose();
        }
    }

    public boolean isSaved() { return saved; }
}
