<%@ page import="com.vniroshan.model.User" %> <%@ page session="true"
errorPage="error.jsp" contentType="text/html;charset=UTF-8"
pageEncoding="UTF-8"%> <% User user = (User) session.getAttribute("user"); if
(user == null) { response.sendRedirect("login.jsp"); return; } %>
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
              <a class="nav-link" href="home">
                <i class="bi bi-house-door"></i> Home
              </a>
            </li>
            <li class="nav-item">
              <a class="nav-link active" href="workouts">
                <i class="bi bi-activity"></i> Workouts
              </a>
            </li>
            <li class="nav-item">
              <span class="nav-link">
                <i class="bi bi-person-circle"></i> <%= user.getName() %>
              </span>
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
                  <h2 class="mb-0" id="totalWorkouts">24</h2>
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
                  <h2 class="mb-0" id="totalCalories">3,450</h2>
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
                  <h2 class="mb-0" id="totalDuration">12.5 hrs</h2>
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
                  <h2 class="mb-0" id="weekWorkouts">5</h2>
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
              <a href="workouts.jsp" class="btn btn-sm btn-primary"
                >View All</a
              >
            </div>
            <div class="card-body">
              <div class="list-group list-group-flush" id="recentWorkouts">
                <div class="list-group-item workout-item">
                  <div
                    class="d-flex justify-content-between align-items-center"
                  >
                    <div>
                      <h6 class="mb-1">
                        <i class="bi bi-bicycle text-primary"></i> Cycling
                      </h6>
                      <small class="text-muted"
                        >45 minutes • 320 calories</small
                      >
                    </div>
                    <span class="badge bg-primary">Today</span>
                  </div>
                </div>
                <div class="list-group-item workout-item">
                  <div
                    class="d-flex justify-content-between align-items-center"
                  >
                    <div>
                      <h6 class="mb-1">
                        <i class="bi bi-heart text-danger"></i> Running
                      </h6>
                      <small class="text-muted"
                        >30 minutes • 280 calories</small
                      >
                    </div>
                    <span class="badge bg-secondary">Yesterday</span>
                  </div>
                </div>
                <div class="list-group-item workout-item">
                  <div
                    class="d-flex justify-content-between align-items-center"
                  >
                    <div>
                      <h6 class="mb-1">
                        <i class="bi bi-trophy text-warning"></i> Gym Workout
                      </h6>
                      <small class="text-muted"
                        >60 minutes • 450 calories</small
                      >
                    </div>
                    <span class="badge bg-secondary">2 days ago</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.0/dist/chart.umd.min.js"></script>
    <script>
      const ctx1 = document.getElementById("activityChart");
      new Chart(ctx1, {
        type: "line",
        data: {
          labels: ["Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"],
          datasets: [
            {
              label: "Calories Burned",
              data: [320, 450, 280, 390, 520, 380, 310],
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

      const ctx2 = document.getElementById("pieChart");
      new Chart(ctx2, {
        type: "doughnut",
        data: {
          labels: ["Running", "Cycling", "Walking", "Gym"],
          datasets: [
            {
              data: [30, 25, 20, 25],
              backgroundColor: ["#667eea", "#28a745", "#ffc107", "#dc3545"],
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
    </script>
  </body>
</html>
