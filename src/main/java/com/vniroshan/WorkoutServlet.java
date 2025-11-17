package com.vniroshan;

import javax.servlet.*;
import javax.servlet.http.*;
import java.io.*;
import java.sql.*;
import java.util.*;
import com.vniroshan.model.User;
import com.vniroshan.model.Workout;

public class WorkoutServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        if (user == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        String searchTerm = request.getParameter("search");
        String filterType = request.getParameter("type");
        String filterDateFrom = request.getParameter("dateFrom");

        List<Workout> workouts = new ArrayList<>();
        try (Connection conn = com.vniroshan.db.DB.get()) {
            StringBuilder query = new StringBuilder("SELECT * FROM workouts WHERE user_id = ?");
            List<Object> params = new ArrayList<>();
            params.add(user.getId());

            if (searchTerm != null && !searchTerm.trim().isEmpty()) {
                query.append(" AND (type LIKE ? OR notes LIKE ?)");
                params.add("%" + searchTerm + "%");
                params.add("%" + searchTerm + "%");
            }

            if (filterType != null && !filterType.trim().isEmpty()) {
                query.append(" AND type = ?");
                params.add(filterType);
            }

            if (filterDateFrom != null && !filterDateFrom.trim().isEmpty()) {
                query.append(" AND date >= ?");
                params.add(filterDateFrom);
            }

            query.append(" ORDER BY date DESC");

            PreparedStatement ps = conn.prepareStatement(query.toString());
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                workouts.add(new Workout(
                        rs.getInt("id"),
                        rs.getInt("user_id"),
                        rs.getString("type"),
                        rs.getInt("duration"),
                        rs.getInt("calories"),
                        rs.getString("date"),
                        rs.getString("notes")));
            }
        } catch (Exception e) {
            throw new ServletException(e);
        }

        request.setAttribute("workouts", workouts);
        request.setAttribute("searchTerm", searchTerm != null ? searchTerm : "");
        request.setAttribute("filterType", filterType != null ? filterType : "");
        request.setAttribute("filterDateFrom", filterDateFrom != null ? filterDateFrom : "");

        request.getRequestDispatcher("workouts.jsp").forward(request, response);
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
            if ("add".equals(action)) {
                String type = request.getParameter("type");
                String durationStr = request.getParameter("duration");
                String caloriesStr = request.getParameter("calories");
                String date = request.getParameter("date");
                String notes = request.getParameter("notes");
                
                if (type == null || type.trim().isEmpty()) {
                    throw new ServletException("Activity type is required");
                }
                
                int duration;
                try {
                    duration = Integer.parseInt(durationStr);
                    if (duration <= 0 || duration > 1440) {
                        throw new ServletException("Duration must be between 1 and 1440 minutes");
                    }
                } catch (NumberFormatException e) {
                    throw new ServletException("Invalid duration format");
                }
                
                int calories;
                try {
                    calories = Integer.parseInt(caloriesStr);
                    if (calories < 0 || calories > 10000) {
                        throw new ServletException("Calories must be between 0 and 10000");
                    }
                } catch (NumberFormatException e) {
                    throw new ServletException("Invalid calories format");
                }
                
                if (date == null || date.trim().isEmpty()) {
                    throw new ServletException("Date is required");
                }
                
                try {
                    java.time.LocalDate workoutDate = java.time.LocalDate.parse(date);
                    java.time.LocalDate today = java.time.LocalDate.now();
                    if (workoutDate.isAfter(today)) {
                        throw new ServletException("Date cannot be in the future");
                    }
                    if (workoutDate.isBefore(today.minusYears(1))) {
                        throw new ServletException("Date cannot be more than 1 year in the past");
                    }
                } catch (java.time.format.DateTimeParseException e) {
                    throw new ServletException("Invalid date format");
                }
                
                PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO workouts (user_id, type, duration, calories, date, notes) VALUES (?, ?, ?, ?, ?, ?)");
                ps.setInt(1, user.getId());
                ps.setString(2, type.trim());
                ps.setInt(3, duration);
                ps.setInt(4, calories);
                ps.setString(5, date);
                ps.setString(6, notes != null ? notes.trim() : null);
                ps.executeUpdate();
            } else if ("edit".equals(action)) {
                String idStr = request.getParameter("id");
                String type = request.getParameter("type");
                String durationStr = request.getParameter("duration");
                String caloriesStr = request.getParameter("calories");
                String date = request.getParameter("date");
                String notes = request.getParameter("notes");
                
                int id;
                try {
                    id = Integer.parseInt(idStr);
                } catch (NumberFormatException e) {
                    throw new ServletException("Invalid workout ID");
                }
                
                if (type == null || type.trim().isEmpty()) {
                    throw new ServletException("Activity type is required");
                }
                
                int duration;
                try {
                    duration = Integer.parseInt(durationStr);
                    if (duration <= 0 || duration > 1440) {
                        throw new ServletException("Duration must be between 1 and 1440 minutes");
                    }
                } catch (NumberFormatException e) {
                    throw new ServletException("Invalid duration format");
                }
                
                int calories;
                try {
                    calories = Integer.parseInt(caloriesStr);
                    if (calories < 0 || calories > 10000) {
                        throw new ServletException("Calories must be between 0 and 10000");
                    }
                } catch (NumberFormatException e) {
                    throw new ServletException("Invalid calories format");
                }
                
                if (date == null || date.trim().isEmpty()) {
                    throw new ServletException("Date is required");
                }
                
                try {
                    java.time.LocalDate workoutDate = java.time.LocalDate.parse(date);
                    java.time.LocalDate today = java.time.LocalDate.now();
                    if (workoutDate.isAfter(today)) {
                        throw new ServletException("Date cannot be in the future");
                    }
                    if (workoutDate.isBefore(today.minusYears(1))) {
                        throw new ServletException("Date cannot be more than 1 year in the past");
                    }
                } catch (java.time.format.DateTimeParseException e) {
                    throw new ServletException("Invalid date format");
                }
                
                PreparedStatement ps = conn.prepareStatement(
                        "UPDATE workouts SET type=?, duration=?, calories=?, date=?, notes=? WHERE id=? AND user_id=?");
                ps.setString(1, type.trim());
                ps.setInt(2, duration);
                ps.setInt(3, calories);
                ps.setString(4, date);
                ps.setString(5, notes != null ? notes.trim() : null);
                ps.setInt(6, id);
                ps.setInt(7, user.getId());
                ps.executeUpdate();
            } else if ("delete".equals(action)) {
                String idStr = request.getParameter("id");
                
                int id;
                try {
                    id = Integer.parseInt(idStr);
                } catch (NumberFormatException e) {
                    throw new ServletException("Invalid workout ID");
                }
                
                PreparedStatement ps = conn.prepareStatement("DELETE FROM workouts WHERE id=? AND user_id=?");
                ps.setInt(1, id);
                ps.setInt(2, user.getId());
                int rowsAffected = ps.executeUpdate();
                
                if (rowsAffected == 0) {
                    throw new ServletException("Workout not found or unauthorized");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new ServletException(e);
        }
        response.sendRedirect("workouts");
    }
}