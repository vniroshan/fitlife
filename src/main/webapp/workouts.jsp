<%@ page import="com.vniroshan.model.User" %> <%@ page session="true"
errorPage="error.jsp" contentType="text/html;charset=UTF-8"
pageEncoding="UTF-8"%> <% User user = (User) session.getAttribute("user"); if
(user == null) { response.sendRedirect("login.jsp"); return; } %>

<!DOCTYPE html>
<html lang="en">
  <head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>FitLife - Workouts</title>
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
      .workout-card {
        transition: transform 0.2s;
        border-left: 4px solid #667eea;
      }
      .workout-card:hover {
        transform: translateY(-3px);
        box-shadow: 0 4px 15px rgba(0, 0, 0, 0.2);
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

    <div class="container mt-4 mb-5">
      <div class="row mb-4">
        <div class="col-12">
          <div class="card shadow">
            <div
              class="card-body d-flex justify-content-between align-items-center"
            >
              <div>
                <h2 class="mb-0">My Workouts</h2>
                <p class="text-muted mb-0">
                  Manage and track your fitness activities
                </p>
              </div>
              <button
                class="btn btn-primary"
                data-bs-toggle="modal"
                data-bs-target="#addWorkoutModal"
              >
                <i class="bi bi-plus-circle"></i> Add Workout
              </button>
            </div>
          </div>
        </div>
      </div>

      <div class="row mb-4">
        <div class="col-12">
          <div class="card shadow">
            <div class="card-body">
              <form method="get" action="workouts" id="filterForm">
                <div class="row g-3">
                  <div class="col-md-4">
                    <label class="form-label">Search</label>
                    <input
                      type="text"
                      class="form-control"
                      name="search"
                      id="searchInput"
                      placeholder="Search workouts..."
                      value="<%= request.getAttribute("searchTerm") != null ? request.getAttribute("searchTerm") : "" %>"
                    />
                  </div>
                  <div class="col-md-3">
                    <label class="form-label">Activity Type</label>
                    <select class="form-select" name="type" id="filterType">
                      <option value="">All Types</option>
                      <option value="running" <%= "running".equals(request.getAttribute("filterType")) ? "selected" : "" %>>Running</option>
                      <option value="cycling" <%= "cycling".equals(request.getAttribute("filterType")) ? "selected" : "" %>>Cycling</option>
                      <option value="walking" <%= "walking".equals(request.getAttribute("filterType")) ? "selected" : "" %>>Walking</option>
                      <option value="gym" <%= "gym".equals(request.getAttribute("filterType")) ? "selected" : "" %>>Gym Workout</option>
                      <option value="swimming" <%= "swimming".equals(request.getAttribute("filterType")) ? "selected" : "" %>>Swimming</option>
                      <option value="yoga" <%= "yoga".equals(request.getAttribute("filterType")) ? "selected" : "" %>>Yoga</option>
                    </select>
                  </div>
                  <div class="col-md-3">
                    <label class="form-label">Date From</label>
                    <input 
                      type="date" 
                      class="form-control" 
                      name="dateFrom" 
                      id="filterDateFrom"
                      value="<%= request.getAttribute("filterDateFrom") != null ? request.getAttribute("filterDateFrom") : "" %>"
                      max="<%= java.time.LocalDate.now() %>"
                    />
                  </div>
                  <div class="col-md-2">
                    <label class="form-label">&nbsp;</label>
                    <button
                      type="button"
                      class="btn btn-outline-secondary w-100"
                      id="resetFilters"
                    >
                      <i class="bi bi-arrow-clockwise"></i> Reset
                    </button>
                  </div>
                </div>
              </form>
            </div>
          </div>
        </div>
      </div>

      <div class="row" id="workoutsList">
        <%@ page import="java.util.List,com.vniroshan.model.Workout" %>
<%
    List<Workout> workouts = (List<Workout>) request.getAttribute("workouts");
    if (workouts != null && !workouts.isEmpty()) {
        for (Workout w : workouts) {
%>
<div class="col-md-6 col-lg-4 mb-4">
    <div class="card shadow workout-card h-100">
        <div class="card-body">
            <div class="d-flex justify-content-between align-items-start mb-3">
                <div>
                    <h5 class="card-title mb-1">
                        <i class="bi bi-<%= w.getType().equals("cycling") ? "bicycle text-primary" : w.getType().equals("running") ? "heart text-danger" : w.getType().equals("gym") ? "trophy text-warning" : "activity" %>"></i>
                        <%= w.getType().substring(0,1).toUpperCase() + w.getType().substring(1) %>
                    </h5>
                    <small class="text-muted"><%= w.getDate() %></small>
                </div>
                <div>
                    <button type="button" class="btn btn-sm btn-light me-1 edit-workout-btn" 
                            data-id="<%= w.getId() %>"
                            data-type="<%= w.getType() %>"
                            data-duration="<%= w.getDuration() %>"
                            data-calories="<%= w.getCalories() %>"
                            data-date="<%= w.getDate() %>"
                            data-notes="<%= w.getNotes() != null ? w.getNotes() : "" %>"
                            data-bs-toggle="modal" 
                            data-bs-target="#editWorkoutModal">
                        <i class="bi bi-pencil text-primary"></i>
                    </button>
                    <form method="post" action="workouts" style="display:inline;">
                        <input type="hidden" name="action" value="delete"/>
                        <input type="hidden" name="id" value="<%= w.getId() %>"/>
                        <button type="submit" class="btn btn-sm btn-light" onclick="return confirm('Are you sure you want to delete this workout?');"><i class="bi bi-trash text-danger"></i></button>
                    </form>
                </div>
            </div>
            <div class="row text-center mb-2">
                <div class="col-6">
                    <div class="border-end">
                        <h4 class="mb-0 text-primary"><%= w.getDuration() %></h4>
                        <small class="text-muted">Minutes</small>
                    </div>
                </div>
                <div class="col-6">
                    <h4 class="mb-0 text-success"><%= w.getCalories() %></h4>
                    <small class="text-muted">Calories</small>
                </div>
            </div>
            <p class="card-text text-muted small mb-0">
                <i class="bi bi-geo-alt"></i> <%= w.getNotes() != null ? w.getNotes() : "No notes" %>
            </p>
        </div>
    </div>
</div>
<%
        }
    } else {
%>
<div class="col-12">
    <div class="card shadow text-center py-5">
        <div class="card-body">
            <i class="bi bi-inbox" style="font-size: 4rem; color: #ccc;"></i>
            <h4 class="mt-3 text-muted">No workouts yet</h4>
            <p class="text-muted">Start tracking your fitness journey by adding your first workout!</p>
            <button class="btn btn-primary mt-3" data-bs-toggle="modal" data-bs-target="#addWorkoutModal">
                <i class="bi bi-plus-circle"></i> Add Your First Workout
            </button>
        </div>
    </div>
</div>
<%
    }
%>
      </div>
    </div>

    <div class="modal fade" id="addWorkoutModal" tabindex="-1">
      <div class="modal-dialog">
        <div class="modal-content">
          <div class="modal-header">
            <h5 class="modal-title">Add New Workout</h5>
            <button
              type="button"
              class="btn-close"
              data-bs-dismiss="modal"
            ></button>
          </div>
          <div class="modal-body">
           <form id="addWorkoutForm" method="post" action="workouts">
    <input type="hidden" name="action" value="add">
              <div class="mb-3">
                <label class="form-label">Activity Type *</label>
                <select class="form-select" name="type" required>
                  <option value="">Select activity type</option>
                  <option value="running">Running</option>
                  <option value="cycling">Cycling</option>
                  <option value="walking">Walking</option>
                  <option value="gym">Gym Workout</option>
                  <option value="swimming">Swimming</option>
                  <option value="yoga">Yoga</option>
                </select>
              </div>
              <div class="mb-3">
                <label class="form-label">Duration (minutes) *</label>
                <input
                  type="number"
                  name="duration"
                  class="form-control"
                  placeholder="e.g., 30"
                  required
                />
              </div>
              <div class="mb-3">
                <label class="form-label">Calories Burned *</label>
                <input
                  type="number"
                  name="calories"
                  class="form-control"
                  placeholder="e.g., 250"
                  required
                />
              </div>
              <div class="mb-3">
                <label class="form-label">Date *</label>
                <input type="date" name="date" class="form-control" required max="<%= java.time.LocalDate.now() %>" />
              </div>
              <div class="mb-3">
                <label class="form-label">Notes (Optional)</label>
                <textarea
                  class="form-control"
                  name="notes"
                  rows="3"
                  placeholder="Add any notes about your workout..."
                ></textarea>
              </div>
            </form>
          </div>
          <div class="modal-footer">
            <button
              type="button"
              class="btn btn-secondary"
              data-bs-dismiss="modal"
            >
              Cancel
            </button>
            <button type="submit" form="addWorkoutForm" class="btn btn-primary">
              Add Workout
            </button>
          </div>
        </div>
      </div>
    </div>

    <div class="modal fade" id="editWorkoutModal" tabindex="-1">
      <div class="modal-dialog">
        <div class="modal-content">
          <div class="modal-header">
            <h5 class="modal-title">Edit Workout</h5>
            <button
              type="button"
              class="btn-close"
              data-bs-dismiss="modal"
            ></button>
          </div>
          <div class="modal-body">
            <form id="editWorkoutForm" method="post" action="workouts">
              <input type="hidden" name="action" value="edit">
              <input type="hidden" name="id" id="editWorkoutId">
              <div class="mb-3">
                <label class="form-label">Activity Type *</label>
                <select class="form-select" name="type" id="editWorkoutType" required>
                  <option value="running">Running</option>
                  <option value="cycling">Cycling</option>
                  <option value="walking">Walking</option>
                  <option value="gym">Gym Workout</option>
                  <option value="swimming">Swimming</option>
                  <option value="yoga">Yoga</option>
                </select>
              </div>
              <div class="mb-3">
                <label class="form-label">Duration (minutes) *</label>
                <input type="number" name="duration" id="editWorkoutDuration" class="form-control" required />
              </div>
              <div class="mb-3">
                <label class="form-label">Calories Burned *</label>
                <input
                  type="number"
                  name="calories"
                  id="editWorkoutCalories"
                  class="form-control"
                  required
                />
              </div>
              <div class="mb-3">
                <label class="form-label">Date *</label>
                <input
                  type="date"
                  name="date"
                  id="editWorkoutDate"
                  class="form-control"
                  required
                  max="<%= java.time.LocalDate.now() %>"
                />
              </div>
              <div class="mb-3">
                <label class="form-label">Notes (Optional)</label>
                <textarea class="form-control" name="notes" id="editWorkoutNotes" rows="3"></textarea>
              </div>
            </form>
          </div>
          <div class="modal-footer">
            <button
              type="button"
              class="btn btn-secondary"
              data-bs-dismiss="modal"
            >
              Cancel
            </button>
            <button
              type="submit"
              form="editWorkoutForm"
              class="btn btn-primary"
            >
              Save Changes
            </button>
          </div>
        </div>
      </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
    <script>
      const searchInput = document.getElementById("searchInput");
      const filterType = document.getElementById("filterType");
      const filterDateFrom = document.getElementById("filterDateFrom");
      const filterForm = document.getElementById("filterForm");

      let searchTimeout;
      searchInput.addEventListener("input", function() {
        clearTimeout(searchTimeout);
        searchTimeout = setTimeout(function() {
          filterForm.submit();
        }, 500); 
      });

      filterType.addEventListener("change", function() {
        filterForm.submit();
      });

      filterDateFrom.addEventListener("change", function() {
        filterForm.submit();
      });

      document.getElementById("resetFilters").addEventListener("click", function () {
        window.location.href = "workouts";
      });

      document.querySelectorAll('.edit-workout-btn').forEach(button => {
        button.addEventListener('click', function() {
          const id = this.getAttribute('data-id');
          const type = this.getAttribute('data-type');
          const duration = this.getAttribute('data-duration');
          const calories = this.getAttribute('data-calories');
          const date = this.getAttribute('data-date');
          const notes = this.getAttribute('data-notes');

          document.getElementById('editWorkoutId').value = id;
          document.getElementById('editWorkoutType').value = type;
          document.getElementById('editWorkoutDuration').value = duration;
          document.getElementById('editWorkoutCalories').value = calories;
          document.getElementById('editWorkoutDate').value = date;
          document.getElementById('editWorkoutNotes').value = notes;
        });
      });
    </script>
  </body>
</html>
