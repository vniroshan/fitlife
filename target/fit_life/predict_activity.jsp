<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.vniroshan.model.User" %>
<%
    User user = (User) session.getAttribute("user");
    if (user == null) {
        response.sendRedirect("login.jsp");
        return;
    }
    
    String prediction = (String) request.getAttribute("prediction");
    String error = (String) request.getAttribute("error");
    Integer duration = (Integer) request.getAttribute("duration");
    Double distance = (Double) request.getAttribute("distance");
    Integer calories = (Integer) request.getAttribute("calories");
    Integer heartRate = (Integer) request.getAttribute("heartRate");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Activity Prediction - FitLife</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.10.0/font/bootstrap-icons.css">
    <style>
        body {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            min-height: 100vh;
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
        }
        

        
        .container-main {
            margin-top: 2rem;
            margin-bottom: 2rem;
        }
        
        .prediction-card {
            background: white;
            border-radius: 15px;
            padding: 2rem;
            box-shadow: 0 10px 30px rgba(0,0,0,0.2);
            margin-bottom: 2rem;
        }
        
        .prediction-header {
            text-align: center;
            margin-bottom: 2rem;
        }
        
        .prediction-header h2 {
            color: #667eea;
            font-weight: bold;
            margin-bottom: 0.5rem;
        }
        
        .prediction-header p {
            color: #6c757d;
            font-size: 1.1rem;
        }
        
        .form-label {
            font-weight: 600;
            color: #495057;
            margin-bottom: 0.5rem;
        }
        
        .form-control:focus {
            border-color: #667eea;
            box-shadow: 0 0 0 0.2rem rgba(102, 126, 234, 0.25);
        }
        
        .result-card {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            border-radius: 15px;
            padding: 2rem;
            text-align: center;
            margin-bottom: 2rem;
            animation: fadeIn 0.5s;
        }
        
        @keyframes fadeIn {
            from { opacity: 0; transform: translateY(20px); }
            to { opacity: 1; transform: translateY(0); }
        }
        
        .result-card h3 {
            font-size: 2.5rem;
            font-weight: bold;
            margin: 1rem 0;
            text-transform: capitalize;
        }
        
        .result-card .activity-icon {
            font-size: 4rem;
            margin-bottom: 1rem;
        }
        
        .input-summary {
            background: #f8f9fa;
            border-radius: 10px;
            padding: 1.5rem;
            margin-top: 2rem;
        }
        
        .input-summary h5 {
            color: #667eea;
            font-weight: bold;
            margin-bottom: 1rem;
        }
        
        .input-item {
            display: flex;
            justify-content: space-between;
            padding: 0.5rem 0;
            border-bottom: 1px solid #dee2e6;
        }
        
        .input-item:last-child {
            border-bottom: none;
        }
        
        .input-label {
            color: #6c757d;
            font-weight: 500;
        }
        
        .input-value {
            color: #212529;
            font-weight: 600;
        }
        
        .alert {
            border-radius: 10px;
        }
        
        .info-box {
            background: #e7f3ff;
            border-left: 4px solid #667eea;
            padding: 1rem;
            border-radius: 5px;
            margin-bottom: 2rem;
        }
        
        .info-box i {
            color: #667eea;
            margin-right: 0.5rem;
        }
    </style>
</head>
<body>
    <nav class="navbar navbar-expand-lg navbar-dark bg-dark">
      <div class="container">
        <a class="navbar-brand" href="home">
          <i class="bi bi-heart-pulse"></i> FitLife
        </a>
        <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarNav">
          <span class="navbar-toggler-icon"></span>
        </button>
        <div class="collapse navbar-collapse" id="navbarNav">
          <ul class="navbar-nav ms-auto">
            <li class="nav-item">
              <a class="nav-link" href="home">
                <i class="bi bi-house-door"></i> Home
              </a>
            </li>
            <li class="nav-item">
              <a class="nav-link" href="workouts">
                <i class="bi bi-activity"></i> Workouts
              </a>
            </li>
            <li class="nav-item">
              <a class="nav-link active" href="predict-activity">
                <i class="bi bi-lightbulb"></i> AI Prediction
              </a>
            </li>
            <li class="nav-item">
              <a class="nav-link" href="profile">
                <i class="bi bi-person-circle"></i> <%= user.getName() %>
              </a>
            </li>
            <li class="nav-item">
              <a class="nav-link" href="logout">
                <i class="bi bi-box-arrow-right"></i> Logout
              </a>
            </li>
          </ul>
        </div>
      </div>
    </nav>

    <div class="container container-main">
        <% if (prediction != null) { %>
        <div class="result-card">
            <div class="activity-icon">
                <% 
                    String icon = "heart";
                    if ("cycling".equalsIgnoreCase(prediction)) icon = "bicycle";
                    else if ("walking".equalsIgnoreCase(prediction)) icon = "person-walking";
                    else if ("gym".equalsIgnoreCase(prediction)) icon = "trophy";
                    else if ("swimming".equalsIgnoreCase(prediction)) icon = "water";
                    else if ("yoga".equalsIgnoreCase(prediction)) icon = "person";
                    else if ("running".equalsIgnoreCase(prediction)) icon = "heart";
                %>
                <i class="bi bi-<%= icon %>"></i>
            </div>
            <h5>Predicted Activity Type</h5>
            <h3><%= prediction %></h3>
            <p class="mb-0">Based on your workout metrics, our AI model predicts this activity type</p>
        </div>
        
        <div class="prediction-card">
            <div class="input-summary">
                <h5><i class="bi bi-info-circle"></i> Input Summary</h5>
                <div class="input-item">
                    <span class="input-label"><i class="bi bi-clock"></i> Duration</span>
                    <span class="input-value"><%= duration %> minutes</span>
                </div>
                <div class="input-item">
                    <span class="input-label"><i class="bi bi-signpost"></i> Distance</span>
                    <span class="input-value"><%= String.format("%.2f", distance) %> km</span>
                </div>
                <div class="input-item">
                    <span class="input-label"><i class="bi bi-fire"></i> Calories</span>
                    <span class="input-value"><%= calories %> kcal</span>
                </div>
                <div class="input-item">
                    <span class="input-label"><i class="bi bi-heart-pulse"></i> Heart Rate</span>
                    <span class="input-value"><%= heartRate %> bpm</span>
                </div>
            </div>
            
            <div class="text-center mt-4">
                <button type="button" class="btn btn-primary" onclick="window.location.href='predict-activity'">
                    <i class="bi bi-arrow-clockwise me-2"></i>Make Another Prediction
                </button>
            </div>
        </div>
        <% } %>
        
        <% if (error != null) { %>
        <div class="alert alert-danger alert-dismissible fade show" role="alert">
            <i class="bi bi-exclamation-circle me-2"></i><%= error %>
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
        <% } %>
        
        <% if (prediction == null) { %>
        <div class="prediction-card">
            <div class="prediction-header">
                <h2><i class="bi bi-lightbulb me-2"></i>AI Activity Prediction</h2>
                <p>Enter your workout metrics and let our machine learning model predict the activity type</p>
            </div>
            
            <div class="info-box">
                <i class="bi bi-lightbulb"></i>
                <strong>How it works:</strong> Our AI model analyzes duration, distance, calories, and heart rate to accurately predict what type of activity you performed.
            </div>
            
            <form method="post" action="predict-activity">
                <div class="row">
                    <div class="col-md-6 mb-3">
                        <label for="duration" class="form-label">
                            <i class="bi bi-clock text-primary me-1"></i>Duration (minutes)
                        </label>
                        <input type="number" class="form-control" id="duration" name="duration" 
                               required min="1" max="1440" placeholder="e.g., 45">
                        <small class="text-muted">Between 1 and 1440 minutes</small>
                    </div>
                    
                    <div class="col-md-6 mb-3">
                        <label for="distance" class="form-label">
                            <i class="bi bi-signpost text-success me-1"></i>Distance (km)
                        </label>
                        <input type="number" class="form-control" id="distance" name="distance" 
                               required min="0" max="200" step="0.1" placeholder="e.g., 5.5">
                        <small class="text-muted">Between 0 and 200 km</small>
                    </div>
                    
                    <div class="col-md-6 mb-3">
                        <label for="calories" class="form-label">
                            <i class="bi bi-fire text-danger me-1"></i>Calories Burned (kcal)
                        </label>
                        <input type="number" class="form-control" id="calories" name="calories" 
                               required min="1" max="5000" placeholder="e.g., 350">
                        <small class="text-muted">Between 1 and 5000 kcal</small>
                    </div>
                    
                    <div class="col-md-6 mb-3">
                        <label for="heartRate" class="form-label">
                            <i class="bi bi-heart-pulse text-danger me-1"></i>Average Heart Rate (bpm)
                        </label>
                        <input type="number" class="form-control" id="heartRate" name="heartRate" 
                               required min="40" max="220" placeholder="e.g., 145">
                        <small class="text-muted">Between 40 and 220 bpm</small>
                    </div>
                </div>
                
                <div class="text-center mt-4">
                    <button type="submit" class="btn btn-primary">
                        <i class="bi bi-stars me-2"></i>Predict Activity
                    </button>
                </div>
            </form>
        </div>
        <% } %>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
