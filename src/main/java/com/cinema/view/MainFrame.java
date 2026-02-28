package com.cinema.view;

import com.cinema.controller.*;
import com.cinema.util.UIConstants;
import com.cinema.view.film.FilmView;
import com.cinema.view.reservation.ReservationView;
import com.cinema.view.seance.SeanceView;
import com.cinema.view.spectateur.SpectateurView;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private JPanel contentPanel;
    private CardLayout cardLayout;

    public MainFrame() {
        setTitle("  CinémaApp — Billetterie (Hibernate)");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 760);
        setMinimumSize(new Dimension(950, 620));
        setLocationRelativeTo(null);
        buildUI();
    }

    private void buildUI() {
        getContentPane().setBackground(UIConstants.BG_MAIN);
        setLayout(new BorderLayout());

        add(buildSidebar(), BorderLayout.WEST);

        cardLayout    = new CardLayout();
        contentPanel  = new JPanel(cardLayout);
        contentPanel.setBackground(UIConstants.BG_MAIN);

        contentPanel.add(new DashboardView(),                         "dashboard");
        contentPanel.add(new SpectateurView(new SpectateurController()), "spectateurs");
        contentPanel.add(new FilmView(new FilmController()),          "films");
        contentPanel.add(new SeanceView(new SeanceController()),      "seances");
        contentPanel.add(new ReservationView(new ReservationController()), "reservations");

        add(contentPanel, BorderLayout.CENTER);
        cardLayout.show(contentPanel, "dashboard");
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(UIConstants.PRIMARY);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(215, 0));

        // Logo
        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        logoPanel.setBackground(UIConstants.BG_MAIN);
        logoPanel.setMaximumSize(new Dimension(215, 90));
        logoPanel.setPreferredSize(new Dimension(215, 90));
        JLabel logo = new JLabel("  CinémaApp");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        logo.setForeground(UIConstants.ACCENT);
        logoPanel.add(logo);
        sidebar.add(logoPanel);




        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(navBtn("  Tableau de bord", "dashboard"));
        sidebar.add(navBtn("  Spectateurs",     "spectateurs"));
        sidebar.add(navBtn("  Films",            "films"));
        sidebar.add(navBtn("  Séances",          "seances"));
        sidebar.add(navBtn("  Réservations",     "reservations"));
        sidebar.add(Box.createVerticalGlue());



        return sidebar;
    }

    private JButton navBtn(String text, String card) {
        JButton btn = new JButton(text);
        btn.setBackground(UIConstants.PRIMARY);
        btn.setForeground(UIConstants.TEXT_PRIMARY);
        btn.setFont(UIConstants.FONT_BODY);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(215, 45));
        btn.setPreferredSize(new Dimension(215, 45));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { btn.setBackground(UIConstants.PRIMARY_LIGHT); }
            public void mouseExited(java.awt.event.MouseEvent e)  { btn.setBackground(UIConstants.PRIMARY); }
        });
        btn.addActionListener(e -> cardLayout.show(contentPanel, card));
        return btn;
    }
}
