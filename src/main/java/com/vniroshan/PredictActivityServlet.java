package com.vniroshan;

import javax.servlet.*;
import javax.servlet.http.*;
import java.io.*;
import com.vniroshan.model.User;
import com.vniroshan.ml.ActivityClassifier;


public class PredictActivityServlet extends HttpServlet {
    
    private ActivityClassifier classifier;
    
    @Override
    public void init() throws ServletException {
        try {
            classifier = new ActivityClassifier();
            
            String webAppPath = getServletContext().getRealPath("/");
            classifier.setBaseDirectory(webAppPath);
            
            try {
                classifier.loadModel();
                log("ML Model loaded successfully from: " + webAppPath);
            } catch (Exception e) {
                log("Model not found at: " + webAppPath + ", will be trained on first use");
            }
        } catch (Exception e) {
            throw new ServletException("Failed to initialize ML classifier", e);
        }
    }
    
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        if (user == null) {
            response.sendRedirect("login.jsp");
            return;
        }
        
        request.getRequestDispatcher("predict_activity.jsp").forward(request, response);
    }
    
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        if (user == null) {
            response.sendRedirect("login.jsp");
            return;
        }
        
        try {
            String durationStr = request.getParameter("duration");
            String distanceStr = request.getParameter("distance");
            String caloriesStr = request.getParameter("calories");
            String heartRateStr = request.getParameter("heartRate");
            
            if (durationStr == null || distanceStr == null || 
                caloriesStr == null || heartRateStr == null) {
                request.setAttribute("error", "All fields are required");
                request.getRequestDispatcher("predict_activity.jsp").forward(request, response);
                return;
            }
            
            int duration = Integer.parseInt(durationStr);
            double distance = Double.parseDouble(distanceStr);
            int calories = Integer.parseInt(caloriesStr);
            int heartRate = Integer.parseInt(heartRateStr);
            
            if (duration <= 0 || duration > 1440) {
                request.setAttribute("error", "Duration must be between 1 and 1440 minutes");
                request.getRequestDispatcher("predict_activity.jsp").forward(request, response);
                return;
            }
            
            if (distance < 0 || distance > 200) {
                request.setAttribute("error", "Distance must be between 0 and 200 km");
                request.getRequestDispatcher("predict_activity.jsp").forward(request, response);
                return;
            }
            
            if (calories <= 0 || calories > 5000) {
                request.setAttribute("error", "Calories must be between 1 and 5000");
                request.getRequestDispatcher("predict_activity.jsp").forward(request, response);
                return;
            }
            
            if (heartRate < 40 || heartRate > 220) {
                request.setAttribute("error", "Heart rate must be between 40 and 220 bpm");
                request.getRequestDispatcher("predict_activity.jsp").forward(request, response);
                return;
            }
            
            String predictedActivity = classifier.predictActivity(duration, distance, calories, heartRate);
            
            request.setAttribute("prediction", predictedActivity);
            request.setAttribute("duration", duration);
            request.setAttribute("distance", distance);
            request.setAttribute("calories", calories);
            request.setAttribute("heartRate", heartRate);
            
        } catch (NumberFormatException e) {
            request.setAttribute("error", "Invalid number format. Please enter valid numbers.");
        } catch (Exception e) {
            log("Prediction error", e);
            request.setAttribute("error", "Prediction failed: " + e.getMessage());
        }
        
        request.getRequestDispatcher("predict_activity.jsp").forward(request, response);
    }
}
