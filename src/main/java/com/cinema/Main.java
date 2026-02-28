package com.cinema;

import com.cinema.config.HibernateUtil;
import com.cinema.view.MainFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Initialiser Hibernate au démarrage (affiche erreur claire si config incorrecte)
        try {
            HibernateUtil.getSessionFactory();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                " Impossible de se connecter à la base de données.\n\n" +
                "Vérifiez :\n" +
                "  • MySQL est démarré\n" +
                "  • La base cinema_db existe\n" +
                "  • Les identifiants dans hibernate.cfg.xml\n\n" +
                "Détail : " + e.getMessage(),
                "Erreur de connexion", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });

        // Fermer Hibernate proprement à la sortie
        Runtime.getRuntime().addShutdownHook(new Thread(HibernateUtil::shutdown));
    }
}
