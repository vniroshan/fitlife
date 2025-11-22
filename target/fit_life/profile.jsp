<%@ page import="com.vniroshan.model.User" %>
<%@ page import="java.text.SimpleDateFormat" %>
<%@ page import="java.util.Date" %>
<%
    User user = (User) session.getAttribute("user");
    if (user == null) {
        response.sendRedirect("login.jsp");
        return;
    }
    
    // Get stats from request (will be set by ProfileServlet)
    Integer totalWorkouts = (Integer) request.getAttribute("totalWorkouts");
    Integer totalCalories = (Integer) request.getAttribute("totalCalories");
    Integer weekWorkouts = (Integer) request.getAttribute("weekWorkouts");
    Integer weekCalories = (Integer) request.getAttribute("weekCalories");
    Integer weekDuration = (Integer) request.getAttribute("weekDuration");
    
    if (totalWorkouts == null) totalWorkouts = 0;
    if (totalCalories == null) totalCalories = 0;
    if (weekWorkouts == null) weekWorkouts = 0;
    if (weekCalories == null) weekCalories = 0;
    if (weekDuration == null) weekDuration = 0;
    
    int goalWorkouts = user.getGoalWorkouts() != null ? user.getGoalWorkouts() : 7;
    int goalCalories = user.getGoalCalories() != null ? user.getGoalCalories() : 3000;
    int goalDuration = user.getGoalDuration() != null ? user.getGoalDuration() : 500;
    
    int workoutProgress = goalWorkouts > 0 ? (weekWorkouts * 100 / goalWorkouts) : 0;
    int calorieProgress = goalCalories > 0 ? (weekCalories * 100 / goalCalories) : 0;
    int durationProgress = goalDuration > 0 ? (weekDuration * 100 / goalDuration) : 0;
    
    String memberSince = user.getCreatedAt() != null ? user.getCreatedAt().substring(0, 7) : "2025-01";
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>FitLife - Profile</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.10.0/font/bootstrap-icons.css">
    <style>
        body {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            min-height: 100vh;
        }
        .profile-avatar {
            width: 120px;
            height: 120px;
            object-fit: cover;
        }
        .goal-badge {
            font-size: 2rem;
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
                        <a class="nav-link" href="predict-activity">
                            <i class="bi bi-lightbulb"></i> AI Prediction
                        </a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link active" href="profile">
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
    <div class="container mt-4 mb-5">
        <div class="row">
            <!-- Profile Info Card -->
            <div class="col-lg-4 mb-4">
                <div class="card shadow">
                    <div class="card-body text-center">
                        <h4 class="mb-1"><%= user.getName() %></h4>
                        <p class="text-muted mb-3"><%= user.getEmail() %></p>
                    </div>
                </div>

                <!-- Stats Card -->
                <div class="card shadow mt-4">
                    <div class="card-header bg-white">
                        <h6 class="mb-0">Quick Stats</h6>
                    </div>
                    <div class="card-body">
                        <div class="d-flex justify-content-between align-items-center mb-3">
                            <span class="text-muted">Member Since</span>
                            <strong><%= memberSince %></strong>
                        </div>
                        <div class="d-flex justify-content-between align-items-center mb-3">
                            <span class="text-muted">Total Workouts</span>
                            <strong><%= totalWorkouts %></strong>
                        </div>
                        <div class="d-flex justify-content-between align-items-center mb-3">
                            <span class="text-muted">Calories Burned</span>
                            <strong><%= String.format("%,d", totalCalories) %></strong>
                        </div>
                        <div class="d-flex justify-content-between align-items-center">
                            <span class="text-muted">This Week</span>
                            <strong><%= weekWorkouts %> workouts <i class="bi bi-fire text-danger"></i></strong>
                        </div>
                    </div>
                </div>
            </div>

            <!-- Profile Settings -->
            <div class="col-lg-8">
                <!-- Personal Information -->
                <div class="card shadow mb-4">
                    <div class="card-header bg-white d-flex justify-content-between align-items-center">
                        <h5 class="mb-0">Personal Information</h5>
                        <button class="btn btn-sm btn-primary" data-bs-toggle="modal" data-bs-target="#editProfileModal">
                            <i class="bi bi-pencil"></i> Edit
                        </button>
                    </div>
                    <div class="card-body">
                        <div class="row mb-3">
                            <div class="col-md-6">
                                <label class="text-muted small">Full Name</label>
                                <p class="mb-0"><strong><%= user.getName() %></strong></p>
                            </div>
                            <div class="col-md-6">
                                <label class="text-muted small">Email</label>
                                <p class="mb-0"><strong><%= user.getEmail() %></strong></p>
                            </div>
                        </div>
                        <div class="row mb-3">
                            <div class="col-md-6">
                                <label class="text-muted small">Age</label>
                                <p class="mb-0"><strong><%= user.getAge() != null ? user.getAge() + " years" : "Not set" %></strong></p>
                            </div>
                            <div class="col-md-6">
                                <label class="text-muted small">Gender</label>
                                <p class="mb-0"><strong><%= user.getGender() != null ? user.getGender() : "Not set" %></strong></p>
                            </div>
                        </div>
                        <div class="row">
                            <div class="col-md-6">
                                <label class="text-muted small">Height</label>
                                <p class="mb-0"><strong><%= user.getHeight() != null ? user.getHeight() + " cm" : "Not set" %></strong></p>
                            </div>
                            <div class="col-md-6">
                                <label class="text-muted small">Weight</label>
                                <p class="mb-0"><strong><%= user.getWeight() != null ? user.getWeight() + " kg" : "Not set" %></strong></p>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- Fitness Goals -->
                <div class="card shadow mb-4">
                    <div class="card-header bg-white d-flex justify-content-between align-items-center">
                        <h5 class="mb-0">Fitness Goals</h5>
                        <button class="btn btn-sm btn-primary" data-bs-toggle="modal" data-bs-target="#editGoalsModal">
                            <i class="bi bi-bullseye"></i> Edit Goals
                        </button>
                    </div>
                    <div class="card-body">
                        <div class="row">
                            <div class="col-md-4 text-center mb-3">
                                <div class="goal-badge text-primary"><i class="bi bi-activity"></i></div>
                                <h6 class="mt-2">Weekly Workouts</h6>
                                <div class="progress mb-2" style="height: 8px;">
                                    <div class="progress-bar bg-primary" style="width: <%= Math.min(workoutProgress, 100) %>%"></div>
                                </div>
                                <small class="text-muted"><%= weekWorkouts %> of <%= goalWorkouts %> completed</small>
                            </div>
                            <div class="col-md-4 text-center mb-3">
                                <div class="goal-badge text-success"><i class="bi bi-fire"></i></div>
                                <h6 class="mt-2">Weekly Calories</h6>
                                <div class="progress mb-2" style="height: 8px;">
                                    <div class="progress-bar bg-success" style="width: <%= Math.min(calorieProgress, 100) %>%"></div>
                                </div>
                                <small class="text-muted"><%= String.format("%,d", weekCalories) %> of <%= String.format("%,d", goalCalories) %> cal</small>
                            </div>
                            <div class="col-md-4 text-center mb-3">
                                <div class="goal-badge text-warning"><i class="bi bi-clock"></i></div>
                                <h6 class="mt-2">Weekly Duration</h6>
                                <div class="progress mb-2" style="height: 8px;">
                                    <div class="progress-bar bg-warning" style="width: <%= Math.min(durationProgress, 100) %>%"></div>
                                </div>
                                <small class="text-muted"><%= weekDuration %> of <%= goalDuration %> mins</small>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- Account Settings -->
                <div class="card shadow">
                    <div class="card-header bg-white">
                        <h5 class="mb-0">Account Settings</h5>
                    </div>
                    <div class="card-body">
                        <div class="d-flex justify-content-between align-items-center mb-3">
                            <div>
                                <h6 class="mb-1">Change Password</h6>
                                <small class="text-muted">Update your account password</small>
                            </div>
                            <button class="btn btn-outline-secondary btn-sm" data-bs-toggle="modal" data-bs-target="#changePasswordModal">
                                Change
                            </button>
                        </div>
                        <hr>
                        <div class="d-flex justify-content-between align-items-center">
                            <div>
                                <h6 class="mb-1 text-danger">Delete Account</h6>
                                <small class="text-muted">Permanently delete your account</small>
                            </div>
                            <button class="btn btn-outline-danger btn-sm" id="deleteAccount">
                                Delete
                            </button>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <!-- Edit Profile Modal -->
    <div class="modal fade" id="editProfileModal" tabindex="-1">
        <div class="modal-dialog">
            <div class="modal-content">
                <div class="modal-header">
                    <h5 class="modal-title">Edit Profile</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                </div>
                <div class="modal-body">
                    <form id="editProfileForm" action="profile" method="post">
                        <input type="hidden" name="action" value="updateProfile">
                        <div class="mb-3">
                            <label class="form-label">Full Name *</label>
                            <input type="text" name="name" class="form-control" value="<%= user.getName() %>" required>
                        </div>
                        <div class="mb-3">
                            <label class="form-label">Email *</label>
                            <input type="email" name="email" class="form-control" value="<%= user.getEmail() %>" required>
                        </div>
                        <div class="row">
                            <div class="col-md-6 mb-3">
                                <label class="form-label">Age</label>
                                <input type="number" name="age" class="form-control" value="<%= user.getAge() != null ? user.getAge() : "" %>">
                            </div>
                            <div class="col-md-6 mb-3">
                                <label class="form-label">Gender</label>
                                <select name="gender" class="form-select">
                                    <option value="Male" <%= "Male".equals(user.getGender()) ? "selected" : "" %>>Male</option>
                                    <option value="Female" <%= "Female".equals(user.getGender()) ? "selected" : "" %>>Female</option>
                                    <option value="Other" <%= "Other".equals(user.getGender()) ? "selected" : "" %>>Other</option>
                                </select>
                            </div>
                        </div>
                        <div class="row">
                            <div class="col-md-6 mb-3">
                                <label class="form-label">Height (cm)</label>
                                <input type="number" name="height" step="0.1" class="form-control" value="<%= user.getHeight() != null ? user.getHeight() : "" %>">
                            </div>
                            <div class="col-md-6 mb-3">
                                <label class="form-label">Weight (kg)</label>
                                <input type="number" name="weight" step="0.1" class="form-control" value="<%= user.getWeight() != null ? user.getWeight() : "" %>">
                            </div>
                        </div>
                    </form>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
                    <button type="submit" form="editProfileForm" class="btn btn-primary">Save Changes</button>
                </div>
            </div>
        </div>
    </div>

    <!-- Edit Goals Modal -->
    <div class="modal fade" id="editGoalsModal" tabindex="-1">
        <div class="modal-dialog">
            <div class="modal-content">
                <div class="modal-header">
                    <h5 class="modal-title">Set Fitness Goals</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                </div>
                <div class="modal-body">
                    <form id="editGoalsForm" action="profile" method="post">
                        <input type="hidden" name="action" value="updateGoals">
                        <div class="mb-3">
                            <label class="form-label">Weekly Workout Target *</label>
                            <input type="number" name="goalWorkouts" class="form-control" value="<%= goalWorkouts %>" placeholder="Number of workouts per week" required>
                        </div>
                        <div class="mb-3">
                            <label class="form-label">Weekly Calorie Goal *</label>
                            <input type="number" name="goalCalories" class="form-control" value="<%= goalCalories %>" placeholder="Total calories to burn" required>
                        </div>
                        <div class="mb-3">
                            <label class="form-label">Weekly Duration Target (minutes) *</label>
                            <input type="number" name="goalDuration" class="form-control" value="<%= goalDuration %>" placeholder="Total workout time" required>
                        </div>
                    </form>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
                    <button type="submit" form="editGoalsForm" class="btn btn-primary">Update Goals</button>
                </div>
            </div>
        </div>
    </div>

    <!-- Change Password Modal -->
    <div class="modal fade" id="changePasswordModal" tabindex="-1">
        <div class="modal-dialog">
            <div class="modal-content">
                <div class="modal-header">
                    <h5 class="modal-title">Change Password</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                </div>
                <div class="modal-body">
                    <form id="changePasswordForm" action="profile" method="post">
                        <input type="hidden" name="action" value="changePassword">
                        <div class="mb-3">
                            <label class="form-label">Current Password *</label>
                            <input type="password" name="currentPassword" class="form-control" required>
                        </div>
                        <div class="mb-3">
                            <label class="form-label">New Password *</label>
                            <input type="password" name="newPassword" id="newPassword" class="form-control" minlength="6" required>
                        </div>
                        <div class="mb-3">
                            <label class="form-label">Confirm New Password *</label>
                            <input type="password" id="confirmPassword" class="form-control" minlength="6" required>
                        </div>
                    </form>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
                    <button type="submit" form="changePasswordForm" class="btn btn-primary">Change Password</button>
                </div>
            </div>
        </div>
    </div>


    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
    <script>
        // Password confirmation validation
        document.getElementById('changePasswordForm').addEventListener('submit', function(e) {
            const newPassword = document.getElementById('newPassword').value;
            const confirmPassword = document.getElementById('confirmPassword').value;
            
            if (newPassword !== confirmPassword) {
                e.preventDefault();
                alert('New passwords do not match!');
                return false;
            }
        });

        // Delete account
        document.getElementById('deleteAccount').addEventListener('click', function() {
            if(confirm('Are you sure you want to delete your account? This action cannot be undone.')) {
                alert('Account deletion initiated. You will be logged out.');
                window.location.href = 'logout';
            }
        });
    </script>
</body>
</html>