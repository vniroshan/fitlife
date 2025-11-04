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
                int duration = Integer.parseInt(request.getParameter("duration"));
                int calories = Integer.parseInt(request.getParameter("calories"));
                String date = request.getParameter("date");
                String notes = request.getParameter("notes");
                PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO workouts (user_id, type, duration, calories, date, notes) VALUES (?, ?, ?, ?, ?, ?)");
                ps.setInt(1, user.getId());
                ps.setString(2, type);
                ps.setInt(3, duration);
                ps.setInt(4, calories);
                ps.setString(5, date);
                ps.setString(6, notes);
                ps.executeUpdate();
            } else if ("edit".equals(action)) {
                int id = Integer.parseInt(request.getParameter("id"));
                String type = request.getParameter("type");
                int duration = Integer.parseInt(request.getParameter("duration"));
                int calories = Integer.parseInt(request.getParameter("calories"));
                String date = request.getParameter("date");
                String notes = request.getParameter("notes");
                PreparedStatement ps = conn.prepareStatement(
                        "UPDATE workouts SET type=?, duration=?, calories=?, date=?, notes=? WHERE id=? AND user_id=?");
                ps.setString(1, type);
                ps.setInt(2, duration);
                ps.setInt(3, calories);
                ps.setString(4, date);
                ps.setString(5, notes);
                ps.setInt(6, id);
                ps.setInt(7, user.getId());
                ps.executeUpdate();
            } else if ("delete".equals(action)) {
                int id = Integer.parseInt(request.getParameter("id"));
                PreparedStatement ps = conn.prepareStatement("DELETE FROM workouts WHERE id=? AND user_id=?");
                ps.setInt(1, id);
                ps.setInt(2, user.getId());
                ps.executeUpdate();
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new ServletException(e);
        }
        response.sendRedirect("workouts");
    }
}