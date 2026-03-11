package com.klef.fsad.exam;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import org.hibernate.query.Query;

import java.time.LocalDate;
import java.util.List;

public class ClientDemo {

    // Build SessionFactory from hibernate.cfg.xml
    private static SessionFactory buildSessionFactory() {
        return new Configuration().configure("hibernate.cfg.xml").buildSessionFactory();
    }

    // ─────────────────────────────────────────────
    // I. Insert records using a persistent object
    // ─────────────────────────────────────────────
    public static void insertMovies(SessionFactory factory) {
        Session session = factory.openSession();
        Transaction tx = null;

        try {
            tx = session.beginTransaction();

            // Creating persistent Movie objects and saving them
            Movie m1 = new Movie("Interstellar",   LocalDate.of(2014, 11, 7),  "Released", "Sci-Fi",  "Christopher Nolan", 8.6);
            Movie m2 = new Movie("The Dark Knight", LocalDate.of(2008, 7, 18), "Released", "Action",  "Christopher Nolan", 9.0);
            Movie m3 = new Movie("Inception",       LocalDate.of(2010, 7, 16), "Released", "Thriller","Christopher Nolan", 8.8);
            Movie m4 = new Movie("Dune",            LocalDate.of(2021, 10, 22),"Released", "Sci-Fi",  "Denis Villeneuve",  8.0);

            session.save(m1);
            session.save(m2);
            session.save(m3);
            session.save(m4);

            tx.commit();

            System.out.println("====================================");
            System.out.println("  Records inserted successfully!");
            System.out.println("====================================");

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        } finally {
            session.close();
        }
    }

    // ─────────────────────────────────────────────────────────────────────
    // II. Update Name and Status based on ID using HQL positional parameters
    // ─────────────────────────────────────────────────────────────────────
    public static void updateMovieByHQL(SessionFactory factory, int movieId, String newName, String newStatus) {
        Session session = factory.openSession();
        Transaction tx = null;

        try {
            tx = session.beginTransaction();

            // HQL update using positional parameters (?1, ?2, ?3)
            String hql = "UPDATE Movie SET name = ?1, status = ?2 WHERE id = ?3";

            Query<?> query = session.createQuery(hql);
            query.setParameter(1, newName);
            query.setParameter(2, newStatus);
            query.setParameter(3, movieId);

            int rowsUpdated = query.executeUpdate();
            tx.commit();

            System.out.println("====================================");
            System.out.println("  HQL Update — Rows affected: " + rowsUpdated);
            System.out.println("  Movie ID " + movieId + " updated:");
            System.out.println("    Name   -> " + newName);
            System.out.println("    Status -> " + newStatus);
            System.out.println("====================================");

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        } finally {
            session.close();
        }
    }

    // ─────────────────────────────────────────────
    // Helper: Display all movies using HQL SELECT
    // ─────────────────────────────────────────────
    public static void displayAllMovies(SessionFactory factory) {
        Session session = factory.openSession();

        try {
            String hql = "FROM Movie";
            Query<Movie> query = session.createQuery(hql, Movie.class);
            List<Movie> movies = query.list();

            System.out.println("\n========== All Movies in Database ==========");
            for (Movie m : movies) {
                System.out.println(m);
            }
            System.out.println("============================================\n");

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            session.close();
        }
    }

    // ─────────────────────────────────────────────
    // Main Method
    // ─────────────────────────────────────────────
    public static void main(String[] args) {
        SessionFactory factory = buildSessionFactory();

        System.out.println("\n>>> Step 1: Inserting Movie records using persistent objects...");
        insertMovies(factory);

        System.out.println("\n>>> Step 2: Displaying all movies after insert...");
        displayAllMovies(factory);

        System.out.println("\n>>> Step 3: Updating Movie (ID=1) using HQL with positional parameters...");
        updateMovieByHQL(factory, 1, "Interstellar (Director's Cut)", "Special Edition");

        System.out.println("\n>>> Step 4: Displaying all movies after update...");
        displayAllMovies(factory);

        factory.close();
        System.out.println(">>> Done. SessionFactory closed.");
    }
}
