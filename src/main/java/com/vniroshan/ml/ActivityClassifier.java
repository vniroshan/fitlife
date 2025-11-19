package com.vniroshan.ml;

import weka.classifiers.trees.J48;
import weka.classifiers.Evaluation;
import weka.core.Instances;
import weka.core.converters.ConverterUtils.DataSource;
import weka.core.SerializationHelper;
import java.io.File;
import java.util.Random;

/**
 * Trains a classification model using WEKA to predict workout activity types
 * Uses J48 Decision Tree algorithm
 */
public class ActivityClassifier {
    
    private weka.classifiers.Classifier model;
    private Instances trainingData;
    private static final String MODEL_FILENAME = "activity_classifier.model";
    private static final String DATASET_FILENAME = "workout_dataset.arff";
    private String baseDirectory = null; // For servlet context
    
    /**
     * Set the base directory for model and dataset files (used in servlet context)
     */
    public void setBaseDirectory(String baseDir) {
        this.baseDirectory = baseDir;
    }
    
    private File getModelFile() {
        String root = (baseDirectory != null) ? baseDirectory : System.getProperty("user.dir");
        return new File(new File(root, "ml_data"), MODEL_FILENAME);
    }
    
    private File getDatasetFile() {
        String root = (baseDirectory != null) ? baseDirectory : System.getProperty("user.dir");
        return new File(new File(root, "ml_data"), DATASET_FILENAME);
    }
    
    /**
     * Train the classification model
     */
    public void trainModel() throws Exception {
        System.out.println("Loading dataset...");
        
        // Load data from CSV
        DataSource source = new DataSource(getDatasetFile().getAbsolutePath());
        Instances data = source.getDataSet();
        
        // Set the class attribute (last attribute - activity_type)
        if (data.classIndex() == -1) {
            data.setClassIndex(data.numAttributes() - 1);
        }
        
        System.out.println("Dataset loaded: " + data.numInstances() + " instances");
        System.out.println("Attributes: " + data.numAttributes());
        System.out.println("Classes: " + data.numClasses());
        
        // Randomize data
        data.randomize(new Random(42));
        
        // Split into training (70%) and testing (30%)
        int trainSize = (int) Math.round(data.numInstances() * 0.7);
        int testSize = data.numInstances() - trainSize;
        Instances trainData = new Instances(data, 0, trainSize);
        Instances testData = new Instances(data, trainSize, testSize);
        
        System.out.println("\nTraining set: " + trainData.numInstances() + " instances");
        System.out.println("Testing set: " + testData.numInstances() + " instances");
        
        // Create and train the classifier
        System.out.println("\nTraining J48 Decision Tree classifier...");
        model = new J48();
        ((J48) model).setOptions(new String[]{"-C", "0.25", "-M", "2"}); // Pruning confidence and min instances
        model.buildClassifier(trainData);
        
        this.trainingData = trainData;
        
        System.out.println("\nModel trained successfully!");
        System.out.println("\nDecision Tree:");
        System.out.println(model);
        
        // Evaluate on training data
        System.out.println("\n=== Evaluation on Training Set ===");
        Evaluation evalTrain = new Evaluation(trainData);
        evalTrain.evaluateModel(model, trainData);
        System.out.println(evalTrain.toSummaryString());
        System.out.println(evalTrain.toClassDetailsString());
        System.out.println("\n=== Confusion Matrix (Training) ===");
        System.out.println(evalTrain.toMatrixString());
        
        // Evaluate on test data
        System.out.println("\n=== Evaluation on Test Set ===");
        Evaluation evalTest = new Evaluation(trainData);
        evalTest.evaluateModel(model, testData);
        System.out.println(evalTest.toSummaryString());
        System.out.println(evalTest.toClassDetailsString());
        System.out.println("\n=== Confusion Matrix (Test) ===");
        System.out.println(evalTest.toMatrixString());
        
        // Print detailed metrics
        System.out.println("\n=== Performance Metrics ===");
        System.out.printf("Accuracy: %.2f%%%n", evalTest.pctCorrect());
        System.out.printf("Kappa Statistic: %.4f%n", evalTest.kappa());
        System.out.printf("Mean Absolute Error: %.4f%n", evalTest.meanAbsoluteError());
        System.out.printf("Root Mean Squared Error: %.4f%n", evalTest.rootMeanSquaredError());
        
        System.out.println("\n=== Per-Class Metrics ===");
        for (int i = 0; i < data.numClasses(); i++) {
            String className = data.classAttribute().value(i);
            System.out.printf("\n%s:%n", className);
            System.out.printf("  Precision: %.4f%n", evalTest.precision(i));
            System.out.printf("  Recall: %.4f%n", evalTest.recall(i));
            System.out.printf("  F-Measure: %.4f%n", evalTest.fMeasure(i));
        }
        
        // Save the model
        saveModel();
    }
    
    /**
     * Save the trained model to disk
     */
    public void saveModel() throws Exception {
        File modelDir = new File("ml_data");
        if (!modelDir.exists()) {
            modelDir.mkdirs();
        }
        
        SerializationHelper.write(getModelFile().getAbsolutePath(), model);
        System.out.println("\nModel saved to: " + getModelFile().getAbsolutePath());
    }
    
    /**
     * Load a pre-trained model from disk
     */
    public void loadModel() throws Exception {
        model = (weka.classifiers.Classifier) SerializationHelper.read(getModelFile().getAbsolutePath());
        
        // Load dataset for reference
        DataSource source = new DataSource(getDatasetFile().getAbsolutePath());
        trainingData = source.getDataSet();
        trainingData.setClassIndex(trainingData.numAttributes() - 1);
        
        System.out.println("Model loaded from: " + getModelFile().getAbsolutePath());
    }
    
    /**
     * Predict activity type based on workout attributes
     * 
     * @param duration Duration in minutes
     * @param distance Distance in km
     * @param calories Calories burned
     * @param heartRate Average heart rate
     * @return Predicted activity type
     */
    public String predictActivity(int duration, double distance, int calories, int heartRate) throws Exception {
        if (model == null) {
            loadModel();
        }
        
        // Create instance
        weka.core.Instance instance = new weka.core.DenseInstance(trainingData.numAttributes());
        instance.setDataset(trainingData);
        
        // Set attribute values
        instance.setValue(0, duration);
        instance.setValue(1, distance);
        instance.setValue(2, calories);
        instance.setValue(3, heartRate);
        
        // Predict
        double prediction = model.classifyInstance(instance);
        String predictedClass = trainingData.classAttribute().value((int) prediction);
        
        // Get confidence/probability distribution
        double[] distribution = model.distributionForInstance(instance);
        
        System.out.println("\n=== Prediction ===");
        System.out.printf("Input: duration=%d, distance=%.2f, calories=%d, heartRate=%d%n", 
                         duration, distance, calories, heartRate);
        System.out.println("Predicted Activity: " + predictedClass);
        System.out.println("\nProbability Distribution:");
        for (int i = 0; i < distribution.length; i++) {
            System.out.printf("  %s: %.2f%%%n", 
                             trainingData.classAttribute().value(i), 
                             distribution[i] * 100);
        }
        
        return predictedClass;
    }
    
    /**
     * Main method for training and testing
     */
    public static void main(String[] args) {
        try {
            ActivityClassifier classifier = new ActivityClassifier();
            
            // Train the model
            System.out.println("=== TRAINING PHASE ===\n");
            classifier.trainModel();
            
            // Test predictions
            System.out.println("\n\n=== TESTING PREDICTIONS ===\n");
            
            // Test case 1: Running
            System.out.println("Test Case 1:");
            classifier.predictActivity(30, 5, 350, 155);
            
            // Test case 2: Cycling
            System.out.println("\n\nTest Case 2:");
            classifier.predictActivity(60, 25, 600, 135);
            
            // Test case 3: Walking
            System.out.println("\n\nTest Case 3:");
            classifier.predictActivity(45, 4, 250, 105);
            
            // Test case 4: Gym
            System.out.println("\n\nTest Case 4:");
            classifier.predictActivity(75, 0.3, 400, 130);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
