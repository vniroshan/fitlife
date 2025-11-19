<%@ page import="com.vniroshan.model.User" %>
<%@ page import="java.util.List,java.util.Map,com.vniroshan.model.Workout,java.time.*,java.time.temporal.ChronoUnit" %>
<%@ page session="true" errorPage="error.jsp" contentType="text/html;charset=UTF-8" pageEncoding="UTF-8"%>
<% 
User user = (User) session.getAttribute("user"); 
if (user == null) { 
    response.sendRedirect("login.jsp"); 
    return; 
}

int totalWorkouts = (Integer) request.getAttribute("totalWorkouts");
int totalCalories = (Integer) request.getAttribute("totalCalories");
int totalDuration = (Integer) request.getAttribute("totalDuration");
int weekWorkouts = (Integer) request.getAttribute("weekWorkouts");
List<Workout> recentWorkouts = (List<Workout>) request.getAttribute("recentWorkouts");
Map<String, Integer> activityCount = (Map<String, Integer>) request.getAttribute("activityCount");
Map<String, Integer> weeklyCalories = (Map<String, Integer>) request.getAttribute("weeklyCalories");
%>
<!DOCTYPE html>
<html lang="en">
  <head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>FitLife - Dashboard</title>
    <link
      href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css"
      rel="stylesheet"
    />
    <link
      rel="stylesheet"
      href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.10.0/font/bootstrap-icons.css"
    />
    <style>
      body {
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        min-height: 100vh;
      }
      .workout-item {
        border-left: 4px solid #667eea;
      }
      canvas {
        width: 100% !important;
        height: 300px !important;
        display: block;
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
              <a class="nav-link active" href="home">
                <i class="bi bi-house-door"></i> Home
              </a>
            </li>
            <li class="nav-item">
              <a class="nav-link" href="workouts">
                <i class="bi bi-activity"></i> Workouts
              </a>
            </li>
            <li class="nav-item">
              <a class="nav-link" href="predict-activity">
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
    <!-- Main Content -->
    <div class="container mt-4">
      <!-- Welcome Section -->
      <div class="row mb-4">
        <div class="col-12">
          <div class="card shadow">
            <div class="card-body">
              <h2 class="mb-0">
                Welcome back, <span id="userName"><%= user.getName() %></span>!
              </h2>
              <p class="text-muted mb-0">
                Here's your fitness summary for today
              </p>
              <a href="logout" class="btn btn-danger btn-sm float-end"
                >Logout</a
              >
            </div>
          </div>
        </div>
      </div>

      <!-- Statistics Cards -->
      <div class="row mb-4">
        <div class="col-md-3 mb-3">
          <div class="card shadow stat-card bg-primary text-white">
            <div class="card-body">
              <div class="d-flex justify-content-between align-items-center">
                <div>
                  <h6 class="text-uppercase mb-1">Total Workouts</h6>
                  <h2 class="mb-0" id="totalWorkouts"><%= totalWorkouts %></h2>
                </div>
                <i class="bi bi-activity fs-1"></i>
              </div>
            </div>
          </div>
        </div>
        <div class="col-md-3 mb-3">
          <div class="card shadow stat-card bg-success text-white">
            <div class="card-body">
              <div class="d-flex justify-content-between align-items-center">
                <div>
                  <h6 class="text-uppercase mb-1">Calories Burned</h6>
                  <h2 class="mb-0" id="totalCalories"><%= String.format("%,d", totalCalories) %></h2>
                </div>
                <i class="bi bi-fire fs-1"></i>
              </div>
            </div>
          </div>
        </div>
        <div class="col-md-3 mb-3">
          <div class="card shadow stat-card bg-warning text-white">
            <div class="card-body">
              <div class="d-flex justify-content-between align-items-center">
                <div>
                  <h6 class="text-uppercase mb-1">Total Duration</h6>
                  <h2 class="mb-0" id="totalDuration"><%= String.format("%.1f hrs", totalDuration / 60.0) %></h2>
                </div>
                <i class="bi bi-clock fs-1"></i>
              </div>
            </div>
          </div>
        </div>
        <div class="col-md-3 mb-3">
          <div class="card shadow stat-card bg-info text-white">
            <div class="card-body">
              <div class="d-flex justify-content-between align-items-center">
                <div>
                  <h6 class="text-uppercase mb-1">This Week</h6>
                  <h2 class="mb-0" id="weekWorkouts"><%= weekWorkouts %></h2>
                </div>
                <i class="bi bi-calendar-week fs-1"></i>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Charts and Recent Activity -->
      <div class="row">
        <div class="col-lg-8 mb-4">
          <div class="card shadow">
            <div class="card-header bg-white">
              <h5 class="mb-0">Weekly Activity</h5>
            </div>
            <div class="card-body">
              <canvas id="activityChart" height="100"></canvas>
            </div>
          </div>
        </div>
        <div class="col-lg-4 mb-4">
          <div class="card shadow">
            <div class="card-header bg-white">
              <h5 class="mb-0">Activity Distribution</h5>
            </div>
            <div class="card-body">
              <canvas id="pieChart"></canvas>
            </div>
          </div>
        </div>
      </div>

      <div class="row">
        <div class="col-12">
          <div class="card shadow">
            <div
              class="card-header bg-white d-flex justify-content-between align-items-center"
            >
              <h5 class="mb-0">Recent Workouts</h5>
              <a href="workouts" class="btn btn-sm btn-primary"
                >View All</a
              >
            </div>
            <div class="card-body">
              <div class="list-group list-group-flush" id="recentWorkouts">
                <%
                if (recentWorkouts != null && !recentWorkouts.isEmpty()) {
                    LocalDate today = LocalDate.now();
                    for (Workout w : recentWorkouts) {
                        String icon = "activity";
                        String color = "primary";
                        
                        switch(w.getType()) {
                            case "cycling": icon = "bicycle"; color = "primary"; break;
                            case "running": icon = "heart"; color = "danger"; break;
                            case "gym": icon = "trophy"; color = "warning"; break;
                            case "walking": icon = "person-walking"; color = "info"; break;
                            case "swimming": icon = "water"; color = "primary"; break;
                            case "yoga": icon = "person"; color = "success"; break;
                        }
                        
                        // Calculate relative date
                        String relativeDate = "";
                        try {
                            LocalDate workoutDate = LocalDate.parse(w.getDate());
                            long daysBetween = ChronoUnit.DAYS.between(workoutDate, today);
                            
                            if (daysBetween == 0) {
                                relativeDate = "Today";
                            } else if (daysBetween == 1) {
                                relativeDate = "Yesterday";
                            } else if (daysBetween < 7) {
                                relativeDate = daysBetween + " days ago";
                            } else {
                                relativeDate = w.getDate();
                            }
                        } catch (Exception e) {
                            relativeDate = w.getDate();
                        }
                %>
                <div class="list-group-item workout-item">
                  <div class="d-flex justify-content-between align-items-center">
                    <div>
                      <h6 class="mb-1">
                        <i class="bi bi-<%= icon %> text-<%= color %>"></i> 
                        <%= w.getType().substring(0,1).toUpperCase() + w.getType().substring(1) %>
                      </h6>
                      <small class="text-muted">
                        <%= w.getDuration() %> minutes • <%= w.getCalories() %> calories
                      </small>
                    </div>
                    <span class="badge bg-<%= relativeDate.equals("Today") ? "primary" : "secondary" %>">
                      <%= relativeDate %>
                    </span>
                  </div>
                </div>
                <%
                    }
                } else {
                %>
                <div class="list-group-item text-center text-muted">
                  <p class="mb-0">No workouts yet. Start tracking your fitness journey!</p>
                  <a href="workouts" class="btn btn-sm btn-primary mt-2">Add Your First Workout</a>
                </div>
                <%
                }
                %>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.0/dist/chart.umd.min.js"></script>
    <script>
      // Weekly Activity Chart
      const weeklyData = {
        <%
        int count = 0;
        for (Map.Entry<String, Integer> entry : weeklyCalories.entrySet()) { 
          if (count > 0) out.print(",");
          out.print("\"" + entry.getKey() + "\":" + entry.getValue());
          count++;
        }
        %>
      };
      
      const dates = Object.keys(weeklyData);
      const calories = Object.values(weeklyData);
      
      // Convert dates to day names
      const dayNames = dates.map(date => {
        const d = new Date(date + 'T00:00:00');
        return d.toLocaleDateString('en-US', { weekday: 'short' });
      });

      const ctx1 = document.getElementById("activityChart");
      new Chart(ctx1, {
        type: "line",
        data: {
          labels: dayNames,
          datasets: [
            {
              label: "Calories Burned",
              data: calories,
              borderColor: "#667eea",
              backgroundColor: "rgba(102, 126, 234, 0.1)",
              tension: 0.4,
              fill: true,
            },
          ],
        },
        options: {
          responsive: true,
          plugins: {
            legend: {
              display: false,
            },
          },
          scales: {
            y: {
              beginAtZero: true,
            },
          },
        },
      });

      // Activity Distribution Chart
      const activityData = {
        <%
        if (activityCount != null && !activityCount.isEmpty()) {
          int actCount = 0;
          for (Map.Entry<String, Integer> entry : activityCount.entrySet()) { 
            if (actCount > 0) out.print(",");
            out.print("\"" + entry.getKey() + "\":" + entry.getValue());
            actCount++;
          }
        }
        %>
      };
      
      if (Object.keys(activityData).length > 0) {
        const activityLabels = Object.keys(activityData).map(key => 
          key.charAt(0).toUpperCase() + key.slice(1)
        );
        const activityValues = Object.values(activityData);
        
        const colors = {
          'running': '#dc3545',
          'cycling': '#667eea',
          'walking': '#ffc107',
          'gym': '#fd7e14',
          'swimming': '#0dcaf0',
          'yoga': '#28a745'
        };
        
        const backgroundColors = Object.keys(activityData).map(key => 
          colors[key] || '#6c757d'
        );

        const ctx2 = document.getElementById("pieChart");
        new Chart(ctx2, {
          type: "doughnut",
          data: {
            labels: activityLabels,
            datasets: [
              {
                data: activityValues,
                backgroundColor: backgroundColors,
              },
            ],
          },
          options: {
            responsive: true,
            plugins: {
              legend: {
                position: "bottom",
              },
            },
          },
        });
      } else {
        // Show message when no data
        document.getElementById("pieChart").parentElement.innerHTML = 
          '<p class="text-center text-muted mt-4">No activity data yet</p>';
      }
    </script>
  </body>
</html>
