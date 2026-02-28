package com.cinema.dao;

import com.cinema.config.HibernateUtil;
import com.cinema.model.Seance;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class SeanceDAO extends GenericDAO<Seance> {

    public SeanceDAO() {
        super(Seance.class);
    }

    @Override
    public List<Seance> findAll() {
        try (Session session = HibernateUtil.openSession()) {
            // JOIN FETCH pour charger le Film en même temps (éviter N+1)
            return session.createQuery(
                    "SELECT s FROM Seance s JOIN FETCH s.film ORDER BY s.dateHeure", Seance.class)
                    .getResultList();
        }
    }

    public List<Seance> findByFilm(int filmId) {
        try (Session session = HibernateUtil.openSession()) {
            return session.createQuery(
                    "FROM Seance s WHERE s.film.id = :filmId ORDER BY s.dateHeure", Seance.class)
                    .setParameter("filmId", filmId)
                    .getResultList();
        }
    }


    public int decrementPlaces(int seanceId, int nbPlaces) {
        Transaction tx = null;
        try (Session session = HibernateUtil.openSession()) {
            tx = session.beginTransaction();
            int updated = session.createMutationQuery(
                    "UPDATE Seance s SET s.placesDisponibles = s.placesDisponibles - :nb " +
                    "WHERE s.id = :id AND s.placesDisponibles >= :nb")
                    .setParameter("nb", nbPlaces)
                    .setParameter("id", seanceId)
                    .executeUpdate();
            tx.commit();
            return updated;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        }
    }


    public void restorePlaces(int seanceId, int nbPlaces) {
        Transaction tx = null;
        try (Session session = HibernateUtil.openSession()) {
            tx = session.beginTransaction();
            session.createMutationQuery(
                    "UPDATE Seance s SET s.placesDisponibles = s.placesDisponibles + :nb WHERE s.id = :id")
                    .setParameter("nb", nbPlaces)
                    .setParameter("id", seanceId)
                    .executeUpdate();
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        }
    }

    public long count() {
        try (Session session = HibernateUtil.openSession()) {
            return session.createQuery("SELECT COUNT(s) FROM Seance s", Long.class)
                          .uniqueResult();
        }
    }
}
