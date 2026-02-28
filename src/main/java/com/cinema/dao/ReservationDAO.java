package com.cinema.dao;

import com.cinema.config.HibernateUtil;
import com.cinema.model.Reservation;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class ReservationDAO extends GenericDAO<Reservation> {

    public ReservationDAO() {
        super(Reservation.class);
    }

    @Override
    public List<Reservation> findAll() {
        try (Session session = HibernateUtil.openSession()) {
            // JOIN FETCH pour éviter les requêtes N+1
            return session.createQuery(
                    "SELECT r FROM Reservation r " +
                    "JOIN FETCH r.spectateur " +
                    "JOIN FETCH r.seance s " +
                    "JOIN FETCH s.film " +
                    "ORDER BY r.dateReservation DESC", Reservation.class)
                    .getResultList();
        }
    }

    public List<Reservation> findBySpectateur(int spectateurId) {
        try (Session session = HibernateUtil.openSession()) {
            return session.createQuery(
                    "SELECT r FROM Reservation r " +
                    "JOIN FETCH r.seance s JOIN FETCH s.film " +
                    "WHERE r.spectateur.id = :sid ORDER BY r.dateReservation DESC",
                    Reservation.class)
                    .setParameter("sid", spectateurId)
                    .getResultList();
        }
    }

    public void updateStatut(int id, Reservation.Statut statut) {
        Transaction tx = null;
        try (Session session = HibernateUtil.openSession()) {
            tx = session.beginTransaction();
            session.createMutationQuery(
                    "UPDATE Reservation r SET r.statut = :statut WHERE r.id = :id")
                    .setParameter("statut", statut)
                    .setParameter("id", id)
                    .executeUpdate();
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        }
    }

    public long countByStatut(Reservation.Statut statut) {
        try (Session session = HibernateUtil.openSession()) {
            Long result = session.createQuery(
                    "SELECT COUNT(r) FROM Reservation r WHERE r.statut = :statut", Long.class)
                    .setParameter("statut", statut)
                    .uniqueResult();
            return result != null ? result : 0L;
        }
    }

    public long count() {
        try (Session session = HibernateUtil.openSession()) {
            return session.createQuery("SELECT COUNT(r) FROM Reservation r", Long.class)
                          .uniqueResult();
        }
    }
}
