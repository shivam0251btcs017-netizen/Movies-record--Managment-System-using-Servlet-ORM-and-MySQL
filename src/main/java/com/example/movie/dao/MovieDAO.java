package com.example.movie.dao;

import com.example.movie.Movie;
import com.example.movie.persistence.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.math.BigDecimal;
import java.util.List;

public class MovieDAO {
    public List<Movie> findAll(String nameFilter) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            if (nameFilter == null || nameFilter.isBlank()) {
                return session.createSelectionQuery(
                        "FROM Movie m ORDER BY m.id DESC", Movie.class).getResultList();
            }
            return session.createSelectionQuery(
                            "FROM Movie m WHERE LOWER(m.name) LIKE LOWER(:name) ORDER BY m.id DESC",
                            Movie.class)
                    .setParameter("name", "%" + nameFilter.trim() + "%")
                    .getResultList();
        }
    }

    public List<Movie> findRecent(int limit) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createSelectionQuery(
                            "FROM Movie m ORDER BY m.id DESC", Movie.class)
                    .setMaxResults(limit)
                    .getResultList();
        }
    }

    public List<Movie> findTopRated() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createSelectionQuery(
                            "FROM Movie m WHERE m.rating IS NOT NULL ORDER BY m.rating DESC, m.name ASC, m.id ASC",
                            Movie.class)
                    .setMaxResults(10)
                    .getResultList();
        }
    }

    public long count() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createSelectionQuery(
                    "SELECT COUNT(m) FROM Movie m", Long.class).getSingleResult();
        }
    }

    public Movie findById(long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Movie.class, id);
        }
    }

    public void create(Movie movie) {
        inTransaction(session -> session.persist(movie));
    }

    public boolean update(long id, String name, String genre, BigDecimal rating,
                          String director, Integer releaseYear, String description) {
        final boolean[] updated = {false};
        inTransaction(session -> {
            Movie movie = session.get(Movie.class, id);
            if (movie != null) {
                movie.setName(name);
                movie.setGenre(genre);
                movie.setRating(rating);
                movie.setDirector(director);
                movie.setReleaseYear(releaseYear);
                movie.setDescription(description);
                updated[0] = true;
            }
        });
        return updated[0];
    }

    public boolean delete(long id) {
        final boolean[] deleted = {false};
        inTransaction(session -> {
            Movie movie = session.get(Movie.class, id);
            if (movie != null) {
                session.remove(movie);
                deleted[0] = true;
            }
        });
        return deleted[0];
    }

    private void inTransaction(SessionWork work) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                work.apply(session);
                transaction.commit();
            } catch (RuntimeException exception) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw exception;
            }
        }
    }

    @FunctionalInterface
    private interface SessionWork {
        void apply(Session session);
    }
}
