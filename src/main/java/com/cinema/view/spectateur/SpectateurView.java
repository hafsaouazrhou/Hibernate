package com.cinema.view.spectateur;

import com.cinema.controller.SpectateurController;
import com.cinema.model.Spectateur;
import com.cinema.util.UIConstants;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class SpectateurView extends JPanel {

    private final SpectateurController controller;
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField tfSearch;
    private List<Spectateur> currentList;

    public SpectateurView(SpectateurController controller) {
        this.controller = controller;
        controller.setView(this);
        setLayout(new BorderLayout(10, 10));
        setBackground(UIConstants.BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        buildUI();
        refresh();
    }

    private void buildUI() {
        // ── Header ────────────────────────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout(10, 0));
        header.setOpaque(false);
        JLabel title = new JLabel("👥  Gestion des Spectateurs");
        title.setFont(UIConstants.FONT_TITLE);
        title.setForeground(UIConstants.TEXT_PRIMARY);
        header.add(title, BorderLayout.WEST);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        searchPanel.setOpaque(false);
        tfSearch = UIConstants.createTextField();
        tfSearch.setPreferredSize(new Dimension(220, 34));
        tfSearch.setToolTipText("Nom, prénom ou email...");
        JButton btnSearch  = UIConstants.createButton("🔍 Rechercher", UIConstants.PRIMARY_LIGHT);
        JButton btnRefresh = UIConstants.createButton("↻ Actualiser", UIConstants.PRIMARY_LIGHT);
        btnSearch.addActionListener(e -> search());
        btnRefresh.addActionListener(e -> refresh());
        searchPanel.add(tfSearch); searchPanel.add(btnSearch); searchPanel.add(btnRefresh);
        header.add(searchPanel, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // ── Table ─────────────────────────────────────────────────────────────
        String[] cols = {"ID", "Nom", "Prénom", "Email", "Téléphone", "Naissance", "Inscrit le"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        UIConstants.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(UIConstants.BG_TABLE);
        scroll.setBorder(BorderFactory.createLineBorder(UIConstants.BORDER));
        add(scroll, BorderLayout.CENTER);

        // ── Buttons ───────────────────────────────────────────────────────────
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnPanel.setOpaque(false);
        JButton btnAdd  = UIConstants.createButton("➕ Ajouter", UIConstants.ACCENT);
        JButton btnEdit = UIConstants.createButton("✏ Modifier", UIConstants.PRIMARY_LIGHT);
        JButton btnDel  = UIConstants.createButton("🗑 Supprimer", new Color(180, 40, 40));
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

    private void search() {
        String q = tfSearch.getText().trim();
        currentList = q.isEmpty() ? controller.getAll() : controller.search(q);
        populate(currentList);
    }

    private void populate(List<Spectateur> list) {
        tableModel.setRowCount(0);
        DateTimeFormatter dtf   = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        DateTimeFormatter dtfTs = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        for (Spectateur s : list) {
            tableModel.addRow(new Object[]{
                s.getId(), s.getNom(), s.getPrenom(), s.getEmail(), s.getTelephone(),
                s.getDateNaissance()   != null ? s.getDateNaissance().format(dtf)   : "",
                s.getDateInscription() != null ? s.getDateInscription().format(dtfTs) : ""
            });
        }
    }

    private void editSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { showError("Sélectionnez un spectateur."); return; }
        openForm(currentList.get(row));
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { showError("Sélectionnez un spectateur."); return; }
        Spectateur s = currentList.get(row);
        int c = JOptionPane.showConfirmDialog(this,
            "Supprimer " + s.getNomComplet() + " ?", "Confirmation",
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (c == JOptionPane.YES_OPTION && controller.delete(s.getId())) refresh();
    }

    private void openForm(Spectateur s) {
        Window parent = SwingUtilities.getWindowAncestor(this);
        SpectateurFormDialog dlg = new SpectateurFormDialog(parent, controller, s);
        dlg.setVisible(true);
        if (dlg.isSaved()) refresh();
    }

    public void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}
