package com.cinema.dao;

import com.cinema.config.HibernateUtil;
import com.cinema.model.Spectateur;
import org.hibernate.Session;

import java.util.List;

public class SpectateurDAO extends GenericDAO<Spectateur> {

    public SpectateurDAO() {
        super(Spectateur.class);
    }


    @Override
    public List<Spectateur> findAll() {
        try (Session session = HibernateUtil.openSession()) {
            return session.createQuery(
                    "FROM Spectateur s ORDER BY s.nom, s.prenom", Spectateur.class)
                    .getResultList();
        }
    }


    public List<Spectateur> search(String query) {
        try (Session session = HibernateUtil.openSession()) {
            String q = "%" + query.toLowerCase() + "%";
            return session.createQuery(
                    "FROM Spectateur s WHERE LOWER(s.nom) LIKE :q " +
                    "OR LOWER(s.prenom) LIKE :q OR LOWER(s.email) LIKE :q " +
                    "ORDER BY s.nom", Spectateur.class)
                    .setParameter("q", q)
                    .getResultList();
        }
    }


    public boolean emailExists(String email, int excludeId) {
        try (Session session = HibernateUtil.openSession()) {
            Long count = session.createQuery(
                    "SELECT COUNT(s) FROM Spectateur s WHERE s.email = :email AND s.id <> :id",
                    Long.class)
                    .setParameter("email", email)
                    .setParameter("id", excludeId)
                    .uniqueResult();
            return count != null && count > 0;
        }
    }

    public long count() {
        try (Session session = HibernateUtil.openSession()) {
            return session.createQuery("SELECT COUNT(s) FROM Spectateur s", Long.class)
                          .uniqueResult();
        }
    }
}
