package com.vniroshan;

import javax.servlet.*;
import javax.servlet.http.*;
import java.io.*;
import java.sql.*;
import com.vniroshan.model.User;

public class ProfileServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        if (user == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        try (Connection conn = com.vniroshan.db.DB.get()) {
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT id, name, email, age, gender, height, weight, goal_workouts, goal_calories, goal_duration, created_at "
                            +
                            "FROM users WHERE id = ?");
            ps.setInt(1, user.getId());
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                user.setName(rs.getString("name"));
                user.setEmail(rs.getString("email"));
                user.setAge(rs.getObject("age") != null ? rs.getInt("age") : null);
                user.setGender(rs.getString("gender"));
                user.setHeight(rs.getObject("height") != null ? rs.getDouble("height") : null);
                user.setWeight(rs.getObject("weight") != null ? rs.getDouble("weight") : null);
                user.setGoalWorkouts(rs.getObject("goal_workouts") != null ? rs.getInt("goal_workouts") : 7);
                user.setGoalCalories(rs.getObject("goal_calories") != null ? rs.getInt("goal_calories") : 3000);
                user.setGoalDuration(rs.getObject("goal_duration") != null ? rs.getInt("goal_duration") : 500);
                user.setCreatedAt(rs.getString("created_at"));

                request.getSession().setAttribute("user", user);
            }

            ps = conn.prepareStatement(
                    "SELECT COUNT(*) as total, COALESCE(SUM(calories), 0) as totalCalories FROM workouts WHERE user_id = ?");
            ps.setInt(1, user.getId());
            rs = ps.executeQuery();
            if (rs.next()) {
                request.setAttribute("totalWorkouts", rs.getInt("total"));
                request.setAttribute("totalCalories", rs.getInt("totalCalories"));
            }

            ps = conn.prepareStatement(
                    "SELECT COUNT(*) as weekWorkouts, COALESCE(SUM(calories), 0) as weekCalories, " +
                            "COALESCE(SUM(duration), 0) as weekDuration " +
                            "FROM workouts WHERE user_id = ? AND date >= date('now', '-7 days')");
            ps.setInt(1, user.getId());
            rs = ps.executeQuery();
            if (rs.next()) {
                request.setAttribute("weekWorkouts", rs.getInt("weekWorkouts"));
                request.setAttribute("weekCalories", rs.getInt("weekCalories"));
                request.setAttribute("weekDuration", rs.getInt("weekDuration"));
            }

        } catch (Exception e) {
            throw new ServletException(e);
        }

        request.getRequestDispatcher("profile.jsp").forward(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        if (user == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        String action = request.getParameter("action");

        try (Connection conn = com.vniroshan.db.DB.get()) {
            if ("updateProfile".equals(action)) {
                String name = request.getParameter("name");
                String email = request.getParameter("email");
                String ageStr = request.getParameter("age");
                String gender = request.getParameter("gender");
                String heightStr = request.getParameter("height");
                String weightStr = request.getParameter("weight");

                StringBuilder errors = new StringBuilder();

                if (name == null || name.trim().length() < 2) {
                    errors.append("Name must be at least 2 characters long. ");
                }

                if (email == null || !email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                    errors.append("Invalid email format. ");
                }

                Integer age = null;
                if (ageStr != null && !ageStr.trim().isEmpty()) {
                    try {
                        age = Integer.parseInt(ageStr);
                        if (age < 13 || age > 120) {
                            errors.append("Age must be between 13 and 120. ");
                        }
                    } catch (NumberFormatException e) {
                        errors.append("Invalid age format. ");
                    }
                }

                Double height = null;
                if (heightStr != null && !heightStr.trim().isEmpty()) {
                    try {
                        height = Double.parseDouble(heightStr);
                        if (height <= 0 || height > 300) {
                            errors.append("Height must be between 0 and 300 cm. ");
                        }
                    } catch (NumberFormatException e) {
                        errors.append("Invalid height format. ");
                    }
                }

                Double weight = null;
                if (weightStr != null && !weightStr.trim().isEmpty()) {
                    try {
                        weight = Double.parseDouble(weightStr);
                        if (weight <= 0 || weight > 500) {
                            errors.append("Weight must be between 0 and 500 kg. ");
                        }
                    } catch (NumberFormatException e) {
                        errors.append("Invalid weight format. ");
                    }
                }

                if (errors.length() > 0) {
                    throw new ServletException(errors.toString().trim());
                }

                PreparedStatement ps = conn.prepareStatement(
                        "UPDATE users SET name=?, email=?, age=?, gender=?, height=?, weight=? WHERE id=?");
                ps.setString(1, name.trim());
                ps.setString(2, email.trim().toLowerCase());
                ps.setObject(3, age);
                ps.setString(4, gender);
                ps.setObject(5, height);
                ps.setObject(6, weight);
                ps.setInt(7, user.getId());
                ps.executeUpdate();

            } else if ("updateGoals".equals(action)) {
                String workoutsStr = request.getParameter("goalWorkouts");
                String caloriesStr = request.getParameter("goalCalories");
                String durationStr = request.getParameter("goalDuration");

                StringBuilder errors = new StringBuilder();

                int goalWorkouts;
                try {
                    goalWorkouts = Integer.parseInt(workoutsStr);
                    if (goalWorkouts < 1 || goalWorkouts > 100) {
                        errors.append("Goal workouts must be between 1 and 100. ");
                    }
                } catch (NumberFormatException e) {
                    throw new ServletException("Invalid goal workouts format");
                }

                int goalCalories;
                try {
                    goalCalories = Integer.parseInt(caloriesStr);
                    if (goalCalories < 100 || goalCalories > 50000) {
                        errors.append("Goal calories must be between 100 and 50000. ");
                    }
                } catch (NumberFormatException e) {
                    throw new ServletException("Invalid goal calories format");
                }

                int goalDuration;
                try {
                    goalDuration = Integer.parseInt(durationStr);
                    if (goalDuration < 10 || goalDuration > 10000) {
                        errors.append("Goal duration must be between 10 and 10000 minutes. ");
                    }
                } catch (NumberFormatException e) {
                    throw new ServletException("Invalid goal duration format");
                }

                if (errors.length() > 0) {
                    throw new ServletException(errors.toString().trim());
                }

                PreparedStatement ps = conn.prepareStatement(
                        "UPDATE users SET goal_workouts=?, goal_calories=?, goal_duration=? WHERE id=?");
                ps.setInt(1, goalWorkouts);
                ps.setInt(2, goalCalories);
                ps.setInt(3, goalDuration);
                ps.setInt(4, user.getId());
                ps.executeUpdate();

            } else if ("changePassword".equals(action)) {
                String currentPassword = request.getParameter("currentPassword");
                String newPassword = request.getParameter("newPassword");

                if (currentPassword == null || currentPassword.trim().isEmpty()) {
                    throw new ServletException("Current password is required");
                }

                if (newPassword == null || newPassword.length() < 6) {
                    throw new ServletException("New password must be at least 6 characters long");
                }

                if (!user.getPassword().equals(currentPassword)) {
                    throw new ServletException("Current password is incorrect");
                }

                PreparedStatement ps = conn.prepareStatement(
                        "UPDATE users SET password=? WHERE id=?");
                ps.setString(1, newPassword);
                ps.setInt(2, user.getId());
                ps.executeUpdate();
            }
        } catch (Exception e) {
            throw new ServletException(e);
        }

        response.sendRedirect("profile");
    }
}
