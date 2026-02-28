package com.cinema.dao;

import com.cinema.config.HibernateUtil;
import com.cinema.model.Film;
import org.hibernate.Session;

import java.util.List;

public class FilmDAO extends GenericDAO<Film> {

    public FilmDAO() {
        super(Film.class);
    }

    @Override
    public List<Film> findAll() {
        try (Session session = HibernateUtil.openSession()) {
            return session.createQuery("FROM Film f ORDER BY f.titre", Film.class)
                          .getResultList();
        }
    }

    public List<Film> search(String query) {
        try (Session session = HibernateUtil.openSession()) {
            String q = "%" + query.toLowerCase() + "%";
            return session.createQuery(
                    "FROM Film f WHERE LOWER(f.titre) LIKE :q " +
                    "OR LOWER(f.genre) LIKE :q OR LOWER(f.realisateur) LIKE :q " +
                    "ORDER BY f.titre", Film.class)
                    .setParameter("q", q)
                    .getResultList();
        }
    }

    public long count() {
        try (Session session = HibernateUtil.openSession()) {
            return session.createQuery("SELECT COUNT(f) FROM Film f", Long.class)
                          .uniqueResult();
        }
    }
}
