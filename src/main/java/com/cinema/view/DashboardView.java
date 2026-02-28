package com.cinema.view;

import com.cinema.dao.FilmDAO;
import com.cinema.dao.ReservationDAO;
import com.cinema.dao.SeanceDAO;
import com.cinema.dao.SpectateurDAO;
import com.cinema.model.Reservation;
import com.cinema.util.UIConstants;

import javax.swing.*;
import java.awt.*;

public class DashboardView extends JPanel {

    public DashboardView() {
        setLayout(new BorderLayout(20, 20));
        setBackground(UIConstants.BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        buildUI();
    }

    private void buildUI() {
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titlePanel.setOpaque(false);
        JLabel title = new JLabel("  CinémaApp — Tableau de bord");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(UIConstants.TEXT_PRIMARY);
        titlePanel.add(title);
        add(titlePanel, BorderLayout.NORTH);

        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 15, 0));
        statsPanel.setOpaque(false);


        JPanel center = new JPanel(new BorderLayout(0, 20));
        center.setOpaque(false);
        center.add(statsPanel, BorderLayout.NORTH);


    }
}
