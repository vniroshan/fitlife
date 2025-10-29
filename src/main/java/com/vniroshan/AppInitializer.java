package com.vniroshan;

import javax.servlet.*;
import com.vniroshan.db.Schema;

public class AppInitializer implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        Schema.ensure();
        System.out.println("Database initialized successfully");
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
      
    }
}
