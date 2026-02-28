package com.cinema.view.reservation;

import com.cinema.controller.ReservationController;
import com.cinema.model.Reservation;
import com.cinema.util.UIConstants;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.util.List;

public class ReservationView extends JPanel {

    private final ReservationController controller;
    private JTable table;
    private DefaultTableModel tableModel;
    private List<Reservation> currentList;

    public ReservationView(ReservationController controller) {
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
        JLabel title = new JLabel("  Gestion des Réservations");
        title.setFont(UIConstants.FONT_TITLE);
        title.setForeground(UIConstants.TEXT_PRIMARY);
        header.add(title, BorderLayout.WEST);
        JButton btnRefresh = UIConstants.createButton(" Actualiser", UIConstants.PRIMARY_LIGHT);
        btnRefresh.addActionListener(e -> refresh());
        JPanel hp = new JPanel(new FlowLayout(FlowLayout.RIGHT)); hp.setOpaque(false);
        hp.add(btnRefresh);
        header.add(hp, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        String[] cols = {"ID", "Code", "Spectateur", "Film", "Séance", "Salle", "Billets", "Total €", "Statut", "Date Résa"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel) {
            @Override
            public Component prepareRenderer(TableCellRenderer renderer, int row, int col) {
                Component c = super.prepareRenderer(renderer, row, col);
                if (!isRowSelected(row) && col == 8) {
                    String val = (String) getValueAt(row, col);
                    if ("CONFIRMEE".equals(val))  c.setForeground(UIConstants.SUCCESS);
                    else if ("ANNULEE".equals(val)) c.setForeground(UIConstants.DANGER);
                    else c.setForeground(UIConstants.WARNING);
                }
                return c;
            }
        };
        UIConstants.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(6).setMaxWidth(60);
        table.getColumnModel().getColumn(7).setMaxWidth(80);
        table.getColumnModel().getColumn(8).setMaxWidth(90);
        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(UIConstants.BG_TABLE);
        scroll.setBorder(BorderFactory.createLineBorder(UIConstants.BORDER));
        add(scroll, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnPanel.setOpaque(false);
        JButton btnAdd     = UIConstants.createButton(" Nouvelle",  UIConstants.ACCENT);
        JButton btnConfirm = UIConstants.createButton(" Confirmer", UIConstants.SUCCESS);
        JButton btnCancel  = UIConstants.createButton(" Annuler",   new Color(180, 100, 0));
        JButton btnDel     = UIConstants.createButton(" Supprimer", new Color(180, 40, 40));
        btnAdd.addActionListener(e -> openNewReservation());
        btnConfirm.addActionListener(e -> confirmerSelected());
        btnCancel.addActionListener(e -> annulerSelected());
        btnDel.addActionListener(e -> deleteSelected());
        btnPanel.add(btnAdd); btnPanel.add(btnConfirm); btnPanel.add(btnCancel); btnPanel.add(btnDel);
        add(btnPanel, BorderLayout.SOUTH);
    }

    public void refresh() {
        currentList = controller.getAll();
        populate(currentList);
    }

    private void populate(List<Reservation> list) {
        tableModel.setRowCount(0);
        for (Reservation r : list) {
            tableModel.addRow(new Object[]{
                r.getId(), r.getCodeReservation(), r.getSpectateurNom(), r.getFilmTitre(),
                r.getSeanceDateHeureFormatee(), r.getSeanceSalle(),
                r.getNbBillets(), String.format("%.2f", r.getPrixTotal()),
                r.getStatut().name(), r.getDateReservationFormatee()
            });
        }
    }

    private void openNewReservation() {
        Window parent = SwingUtilities.getWindowAncestor(this);
        NouvelleReservationDialog dlg = new NouvelleReservationDialog(parent, controller);
        dlg.setVisible(true);
        if (dlg.isSaved()) refresh();
    }

    private void confirmerSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { showError("Sélectionnez une réservation."); return; }
        if (controller.confirmerReservation(currentList.get(row).getId())) refresh();
    }

    private void annulerSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { showError("Sélectionnez une réservation."); return; }
        Reservation r = currentList.get(row);
        int c = JOptionPane.showConfirmDialog(this,
            "Annuler la réservation " + r.getCodeReservation() + " ?\nLes places seront restituées.",
            "Confirmation", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (c == JOptionPane.YES_OPTION && controller.annulerReservation(r.getId())) refresh();
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { showError("Sélectionnez une réservation."); return; }
        Reservation r = currentList.get(row);
        int c = JOptionPane.showConfirmDialog(this,
            "Supprimer définitivement " + r.getCodeReservation() + " ?",
            "Confirmation", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (c == JOptionPane.YES_OPTION && controller.delete(r.getId())) refresh();
    }

    public void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}
