package com.cinema.view.film;

import com.cinema.controller.FilmController;
import com.cinema.model.Film;
import com.cinema.util.UIConstants;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class FilmView extends JPanel {

    private final FilmController controller;
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField tfSearch;
    private List<Film> currentList;

    public FilmView(FilmController controller) {
        this.controller = controller;
        controller.setView(this);
        setLayout(new BorderLayout(10, 10));
        setBackground(UIConstants.BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        buildUI();
        refresh();
    }

    private void buildUI() {
        JPanel header = new JPanel(new BorderLayout(10, 0));
        header.setOpaque(false);
        JLabel title = new JLabel("  Gestion des Films");
        title.setFont(UIConstants.FONT_TITLE);
        title.setForeground(UIConstants.TEXT_PRIMARY);
        header.add(title, BorderLayout.WEST);

        JPanel sp = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        sp.setOpaque(false);
        tfSearch = UIConstants.createTextField();
        tfSearch.setPreferredSize(new Dimension(220, 34));
        JButton btnSearch  = UIConstants.createButton(" Rechercher", UIConstants.PRIMARY_LIGHT);
        JButton btnRefresh = UIConstants.createButton("Actualiser", UIConstants.PRIMARY_LIGHT);
        btnSearch.addActionListener(e -> search());
        btnRefresh.addActionListener(e -> refresh());
        sp.add(tfSearch); sp.add(btnSearch); sp.add(btnRefresh);
        header.add(sp, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        String[] cols = {"ID", "Titre", "Genre", "Réalisateur", "Durée", "Âge min."};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        UIConstants.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(4).setMaxWidth(80);
        table.getColumnModel().getColumn(5).setMaxWidth(80);
        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(UIConstants.BG_TABLE);
        scroll.setBorder(BorderFactory.createLineBorder(UIConstants.BORDER));
        add(scroll, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnPanel.setOpaque(false);
        JButton btnAdd  = UIConstants.createButton(" Ajouter", UIConstants.ACCENT);
        JButton btnEdit = UIConstants.createButton("Modifier", UIConstants.PRIMARY_LIGHT);
        JButton btnDel  = UIConstants.createButton("Supprimer", new Color(180, 40, 40));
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

    private void populate(List<Film> list) {
        tableModel.setRowCount(0);
        for (Film f : list) {
            tableModel.addRow(new Object[]{
                f.getId(), f.getTitre(), f.getGenre(), f.getRealisateur(),
                f.getDureeFormatee(), f.getAgeMinimum() + " ans"
            });
        }
    }

    private void editSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { showError("Sélectionnez un film."); return; }
        openForm(currentList.get(row));
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { showError("Sélectionnez un film."); return; }
        Film f = currentList.get(row);
        int c = JOptionPane.showConfirmDialog(this,
            "Supprimer \"" + f.getTitre() + "\" ?", "Confirmation",
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (c == JOptionPane.YES_OPTION && controller.delete(f.getId())) refresh();
    }

    private void openForm(Film f) {
        Window parent = SwingUtilities.getWindowAncestor(this);
        FilmFormDialog dlg = new FilmFormDialog(parent, controller, f);
        dlg.setVisible(true);
        if (dlg.isSaved()) refresh();
    }

    public void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}
