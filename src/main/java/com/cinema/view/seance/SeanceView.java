package com.cinema.view.seance;

import com.cinema.controller.SeanceController;
import com.cinema.model.Seance;
import com.cinema.util.UIConstants;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class SeanceView extends JPanel {

    private final SeanceController controller;
    private JTable table;
    private DefaultTableModel tableModel;
    private List<Seance> currentList;

    public SeanceView(SeanceController controller) {
        this.controller = controller;
        controller.setView(this);
        setLayout(new BorderLayout(10, 10));
        setBackground(UIConstants.BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        buildUI();
        refresh();
    }

    private void buildUI() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("  Gestion des Séances");
        title.setFont(UIConstants.FONT_TITLE);
        title.setForeground(UIConstants.TEXT_PRIMARY);
        header.add(title, BorderLayout.WEST);
        JButton btnRefresh = UIConstants.createButton(" Actualiser", UIConstants.PRIMARY_LIGHT);
        btnRefresh.addActionListener(e -> refresh());
        JPanel hp = new JPanel(new FlowLayout(FlowLayout.RIGHT)); hp.setOpaque(false);
        hp.add(btnRefresh);
        header.add(hp, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        String[] cols = {"ID", "Film", "Date/Heure", "Salle", "Type", "Capacité", "Disponibles", "Prix (€)"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        UIConstants.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(4).setMaxWidth(70);
        table.getColumnModel().getColumn(5).setMaxWidth(80);
        table.getColumnModel().getColumn(6).setMaxWidth(90);
        table.getColumnModel().getColumn(7).setMaxWidth(80);
        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(UIConstants.BG_TABLE);
        scroll.setBorder(BorderFactory.createLineBorder(UIConstants.BORDER));
        add(scroll, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnPanel.setOpaque(false);
        JButton btnAdd  = UIConstants.createButton(" Ajouter", UIConstants.ACCENT);
        JButton btnEdit = UIConstants.createButton(" Modifier", UIConstants.PRIMARY_LIGHT);
        JButton btnDel  = UIConstants.createButton(" Supprimer", new Color(180, 40, 40));
        btnAdd.addActionListener(e -> openForm(null));
        btnEdit.addActionListener(e -> editSelected());
        btnDel.addActionListener(e -> deleteSelected());
        btnPanel.add(btnAdd); btnPanel.add(btnEdit); btnPanel.add(btnDel);
        add(btnPanel, BorderLayout.SOUTH);
    }

    public void refresh() {
        currentList = controller.getAll();
        populate(currentList);
    }

    private void populate(List<Seance> list) {
        tableModel.setRowCount(0);
        for (Seance s : list) {
            tableModel.addRow(new Object[]{
                s.getId(), s.getFilmTitre(), s.getDateHeureFormatee(), s.getSalle(),
                s.getTypeSeance() != null ? s.getTypeSeance().getLabel() : "",
                s.getCapacite(), s.getPlacesDisponibles(),
                String.format("%.2f", s.getPrix())
            });
        }
    }

    private void editSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { showError("Sélectionnez une séance."); return; }
        openForm(currentList.get(row));
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { showError("Sélectionnez une séance."); return; }
        Seance s = currentList.get(row);
        int c = JOptionPane.showConfirmDialog(this,
            "Supprimer la séance de \"" + s.getFilmTitre() + "\" ?", "Confirmation",
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (c == JOptionPane.YES_OPTION && controller.delete(s.getId())) refresh();
    }

    private void openForm(Seance s) {
        Window parent = SwingUtilities.getWindowAncestor(this);
        SeanceFormDialog dlg = new SeanceFormDialog(parent, controller, s);
        dlg.setVisible(true);
        if (dlg.isSaved()) refresh();
    }

    public void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}
