package com.vniroshan.ml;

import weka.classifiers.Classifier;
import weka.classifiers.Evaluation;
import weka.classifiers.trees.J48;
import weka.classifiers.bayes.NaiveBayes;
import weka.classifiers.functions.SMO;
import weka.core.Instances;
import weka.core.SerializationHelper;
import weka.core.converters.ConverterUtils.DataSource;

import java.io.File;
import java.util.Random;

public class ModelTrainer {
    private static File getDatasetFile() {
        String projectRoot = System.getProperty("user.dir");
        return new File(projectRoot, "ml_data/workout_dataset.arff");
    }
    
    private static File getModelFile() {
        String projectRoot = System.getProperty("user.dir");
        return new File(projectRoot, "ml_data/activity_classifier.model");
    }
    
    public static void main(String[] args) {
        try {
            trainAndEvaluateModel();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public static void trainAndEvaluateModel() throws Exception {
        DataSource source = new DataSource(getDatasetFile().getAbsolutePath());
        Instances data = source.getDataSet();
        
        if (data.classIndex() == -1) {
            data.setClassIndex(data.numAttributes() - 1);
        }

        data.randomize(new Random(42));
        
        // Split into training (80%) and testing (20%)
        int trainSize = (int) Math.round(data.numInstances() * 0.8);
        int testSize = data.numInstances() - trainSize;
        Instances trainData = new Instances(data, 0, trainSize);
        Instances testData = new Instances(data, trainSize, testSize);
        
        System.out.println("Training set size: " + trainData.numInstances());
        System.out.println("Testing set size: " + testData.numInstances());
        System.out.println();
        
        Classifier[] classifiers = {
            new J48(),          
            new NaiveBayes(),   
            new SMO() 
        };
        
        String[] classifierNames = {
            "Decision Tree (J48)",
            "Naive Bayes",
            "Support Vector Machine (SMO)"
        };
        
        Classifier bestClassifier = null;
        double bestAccuracy = 0;
        String bestClassifierName = "";
        
        for (int i = 0; i < classifiers.length; i++) {
            
            Classifier classifier = classifiers[i];
            classifier.buildClassifier(trainData);
            
            Evaluation eval = new Evaluation(trainData);
            eval.evaluateModel(classifier, testData);
            
            double accuracy = eval.pctCorrect();
            
            printConfusionMatrix(eval.confusionMatrix(), data);
           
            if (accuracy > bestAccuracy) {
                bestAccuracy = accuracy;
                bestClassifier = classifier;
                bestClassifierName = classifierNames[i];
            }
        }
        
        File modelFile = getModelFile();
        SerializationHelper.write(modelFile.getAbsolutePath(), bestClassifier);
        System.out.println("Model saved to: " + modelFile.getAbsolutePath());
        
        testPredictions(bestClassifier, data);
    }
    
    private static void printConfusionMatrix(double[][] matrix, Instances data) {
        int numClasses = data.classAttribute().numValues();
        
        // System.out.print("        ");
        // for (int i = 0; i < numClasses; i++) {
        //     System.out.printf("%-10s", data.classAttribute().value(i));
        // }
        // System.out.println();
        
        for (int i = 0; i < numClasses; i++) {
            System.out.printf("%-8s", data.classAttribute().value(i));
            for (int j = 0; j < numClasses; j++) {
                System.out.printf("%-10.0f", matrix[i][j]);
            }
            System.out.println();
        }
    }
    
    private static void testPredictions(Classifier classifier, Instances data) throws Exception {
        // Test samples for each activity type
        double[][] testSamples = {
            {45, 7.5, 450, 160},    // Running
            {60, 25.0, 520, 135},   // Cycling
            {40, 4.0, 200, 105},    // Walking
            {50, 0.3, 380, 130}     // Gym
        };
        
        String[] expectedActivities = {"Running", "Cycling", "Walking", "Gym"};
        
        for (int i = 0; i < testSamples.length; i++) {
            weka.core.Instance instance = new weka.core.DenseInstance(data.numAttributes());
            instance.setDataset(data);
            
            instance.setValue(0, testSamples[i][0]); // duration
            instance.setValue(1, testSamples[i][1]); // distance
            instance.setValue(2, testSamples[i][2]); // calories
            instance.setValue(3, testSamples[i][3]); // heart_rate
            
            double prediction = classifier.classifyInstance(instance);
            String predictedActivity = data.classAttribute().value((int) prediction);
            
            System.out.printf("Sample %d: Duration=%.0f, Distance=%.1f, Calories=%.0f, HR=%.0f\n",
                i + 1, testSamples[i][0], testSamples[i][1], testSamples[i][2], testSamples[i][3]);
            System.out.printf("  Predicted: %s (Expected: %s) %s\n",
                predictedActivity, expectedActivities[i],
                predictedActivity.equals(expectedActivities[i]) ? "✓" : "✗");
        }
    }
}
