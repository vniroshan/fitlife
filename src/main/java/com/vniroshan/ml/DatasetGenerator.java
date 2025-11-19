package com.vniroshan.ml;

import java.io.*;
import java.util.Random;

public class DatasetGenerator {
    
    private static final Random random = new Random(42); 
    private String baseDirectory = null;
    
    public void setBaseDirectory(String baseDir) {
        this.baseDirectory = baseDir;
    }
    
    public static void main(String[] args) {
        try {
            DatasetGenerator generator = new DatasetGenerator();
            generator.generateDataset();
            System.out.println("Dataset generated successfully!");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public void generateDataset() throws IOException {
        String root = (baseDirectory != null) ? baseDirectory : System.getProperty("user.dir");
        File dataDir = new File(root, "ml_data");
        
        if (!dataDir.exists()) {
            System.out.println("Creating directory: " + dataDir.getAbsolutePath());
            dataDir.mkdirs();
        }
        
        File arffFile = new File(dataDir, "workout_dataset.arff");
        System.out.println("Generating dataset at: " + arffFile.getAbsolutePath());
        
        try (PrintWriter writer = new PrintWriter(new FileWriter(arffFile))) {

            writer.println("@RELATION workout_activity");
            writer.println();
            writer.println("@ATTRIBUTE duration NUMERIC");
            writer.println("@ATTRIBUTE distance NUMERIC");
            writer.println("@ATTRIBUTE calories NUMERIC");
            writer.println("@ATTRIBUTE heart_rate NUMERIC");
            writer.println("@ATTRIBUTE activity_type {Running,Cycling,Walking,Gym}");
            writer.println();
            writer.println("@DATA");
            
            generateRunningData(writer, 25);
            generateCyclingData(writer, 25);
            generateWalkingData(writer, 25);
            generateGymData(writer, 25);
        }
        
        System.out.println("Dataset saved to: " + arffFile.getAbsolutePath());
    }
    
    private static void generateRunningData(PrintWriter writer, int count) {
        for (int i = 0; i < count; i++) {
            int duration = 20 + random.nextInt(60); // 20-80 minutes
            double distance = 3.0 + random.nextDouble() * 12.0; // 3-15 km
            int calories = (int)(duration * 10 + distance * 50 + random.nextInt(50));
            int heartRate = 140 + random.nextInt(40); // 140-180 bpm
            writer.printf("%d,%.2f,%d,%d,Running%n", duration, distance, calories, heartRate);
        }
    }
    
    private static void generateCyclingData(PrintWriter writer, int count) {
        for (int i = 0; i < count; i++) {
            int duration = 30 + random.nextInt(90); // 30-120 minutes
            double distance = 10.0 + random.nextDouble() * 40.0; // 10-50 km
            int calories = (int)(duration * 8 + distance * 15 + random.nextInt(100));
            int heartRate = 120 + random.nextInt(30); // 120-150 bpm
            writer.printf("%d,%.2f,%d,%d,Cycling%n", duration, distance, calories, heartRate);
        }
    }
    
    private static void generateWalkingData(PrintWriter writer, int count) {
        for (int i = 0; i < count; i++) {
            int duration = 20 + random.nextInt(70); // 20-90 minutes
            double distance = 1.5 + random.nextDouble() * 8.0; // 1.5-9.5 km
            int calories = (int)(duration * 4 + distance * 50 + random.nextInt(30));
            int heartRate = 90 + random.nextInt(30); // 90-120 bpm
            writer.printf("%d,%.2f,%d,%d,Walking%n", duration, distance, calories, heartRate);
        }
    }
    
    private static void generateGymData(PrintWriter writer, int count) {
        for (int i = 0; i < count; i++) {
            int duration = 30 + random.nextInt(90); // 30-120 minutes
            double distance = 0.1 + random.nextDouble() * 0.5; // 0.1-0.6 km (minimal)
            int calories = (int)(duration * 6 + random.nextInt(200));
            int heartRate = 110 + random.nextInt(50); // 110-160 bpm
            writer.printf("%d,%.2f,%d,%d,Gym%n", duration, distance, calories, heartRate);
        }
    }
}
