package com.example.movie.persistence;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public final class HibernateUtil {
    private static SessionFactory sessionFactory;

    private HibernateUtil() {
    }

    public static synchronized void initialize() {
        if (sessionFactory == null) {
            sessionFactory = newConfiguration().buildSessionFactory();
        }
    }

    public static Configuration newConfiguration() {
        return new Configuration()
                .configure("hibernate.cfg.xml")
                .setProperty("hibernate.connection.url", DatabaseSettings.JDBC_URL)
                .setProperty("hibernate.connection.username", DatabaseSettings.username())
                .setProperty("hibernate.connection.password", DatabaseSettings.password());
    }

    public static SessionFactory getSessionFactory() {
        SessionFactory current = sessionFactory;
        if (current == null) {
            throw new IllegalStateException("Hibernate has not been initialized.");
        }
        return current;
    }

    public static synchronized void shutdown() {
        if (sessionFactory != null) {
            sessionFactory.close();
            sessionFactory = null;
        }
    }

}
