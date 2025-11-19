package com.vniroshan.ml;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import java.io.File;

@WebListener
public class MLInitializer implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        try {
            String webAppPath = sce.getServletContext().getRealPath("/");
           
            File mlDataDir = new File(webAppPath, "ml_data");
            if (!mlDataDir.exists()) {
                mlDataDir.mkdirs();
            }
            
            File modelFile = new File(mlDataDir, "activity_classifier.model");
            File datasetFile = new File(mlDataDir, "workout_dataset.arff");
            
            if (!datasetFile.exists()) {
                System.out.println("Generating workout dataset...");
                DatasetGenerator generator = new DatasetGenerator();
                generator.setBaseDirectory(webAppPath);
                generator.generateDataset();
                System.out.println("✓ Dataset generated successfully at: " + datasetFile.getAbsolutePath());
            } else {
                System.out.println("✓ Dataset already exists at: " + datasetFile.getAbsolutePath());
            }
            
            // Train model if not exists
            if (!modelFile.exists()) {
                System.out.println("Training ML model (this may take a minute)...");
                ActivityClassifier classifier = new ActivityClassifier();
                classifier.setBaseDirectory(webAppPath);
                classifier.trainModel();
                System.out.println("✓ Model trained and saved at: " + modelFile.getAbsolutePath());
            } else {
                System.out.println("✓ Model already exists at: " + modelFile.getAbsolutePath());
            }
            
            System.out.println("=== ML Initialization Complete ===\n");
            
        } catch (Exception e) {
            System.err.println("ERROR: Failed to initialize ML components: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        // Cleanup if needed
        System.out.println("ML components cleanup complete");
    }
    
    // Keep main method for standalone testing
    public static void main(String[] args) {
        try {
            System.out.println("=== Starting ML Initialization (Standalone Mode) ===\n");
            
            DatasetGenerator generator = new DatasetGenerator();
            generator.generateDataset();
            
            ActivityClassifier classifier = new ActivityClassifier();
            classifier.trainModel();
            
            String prediction1 = classifier.predictActivity(45, 7.0, 420, 155);
            System.out.println("Predicted Activity: " + prediction1);
            
            System.out.println("\nTest Case 2: Cycling-like metrics (60 min, 25km, 480 kcal, 135 bpm)");
            String prediction2 = classifier.predictActivity(60, 25.0, 480, 135);
            System.out.println("Predicted Activity: " + prediction2);
            
            System.out.println("\nTest Case 3: Walking-like metrics (40 min, 3.5km, 180 kcal, 105 bpm)");
            String prediction3 = classifier.predictActivity(40, 3.5, 180, 105);
            System.out.println("Predicted Activity: " + prediction3);
            
            System.out.println("\nTest Case 4: Gym-like metrics (90 min, 0.3km, 550 kcal, 145 bpm)");
            String prediction4 = classifier.predictActivity(90, 0.3, 550, 145);
            System.out.println("Predicted Activity: " + prediction4);
            
            System.out.println("\n=== ML Initialization Complete ===");
            System.out.println("The model is ready to use in the web application!");
            
        } catch (Exception e) {
            System.err.println("Error during ML initialization: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
