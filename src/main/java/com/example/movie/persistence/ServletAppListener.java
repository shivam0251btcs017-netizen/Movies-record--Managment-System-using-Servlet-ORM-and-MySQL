package com.example.movie.persistence;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class ServletAppListener implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent event) {
        HibernateUtil.initialize();
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        HibernateUtil.shutdown();
    }
}
