package com.vniroshan;

import javax.servlet.*;
import javax.servlet.http.*;
import java.io.*;
import java.sql.*;
import com.vniroshan.model.User;

public class LoginServlet extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        try (Connection conn = com.vniroshan.db.DB.get()) {
            PreparedStatement stmt = conn.prepareStatement(
                "SELECT id, name, email, password, age, gender, height, weight, goal_workouts, goal_calories, goal_duration, created_at " +
                "FROM users WHERE email = ? AND password = ?");
            stmt.setString(1, email);
            stmt.setString(2, password); 
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                User user = new User();
                user.setId(rs.getInt("id"));
                user.setName(rs.getString("name"));
                user.setEmail(rs.getString("email"));
                user.setPassword(rs.getString("password"));
                user.setAge(rs.getObject("age") != null ? rs.getInt("age") : null);
                user.setGender(rs.getString("gender"));
                user.setHeight(rs.getObject("height") != null ? rs.getDouble("height") : null);
                user.setWeight(rs.getObject("weight") != null ? rs.getDouble("weight") : null);
                user.setGoalWorkouts(rs.getObject("goal_workouts") != null ? rs.getInt("goal_workouts") : 7);
                user.setGoalCalories(rs.getObject("goal_calories") != null ? rs.getInt("goal_calories") : 3000);
                user.setGoalDuration(rs.getObject("goal_duration") != null ? rs.getInt("goal_duration") : 500);
                user.setCreatedAt(rs.getString("created_at"));

                HttpSession session = request.getSession();
                session.setAttribute("user", user);

                Cookie userCookie = new Cookie("email", email);
                userCookie.setMaxAge(60 * 60); 
                response.addCookie(userCookie);

                response.sendRedirect("home");
            } else {
                out.println("<div class='alert alert-danger'>Invalid credentials!</div>");
                request.getRequestDispatcher("login.jsp").include(request, response);
            }
        } catch (Exception e) {
            out.println("<div class='alert alert-danger'>Error: " + e.getMessage() + "</div>");
            request.getRequestDispatcher("login.jsp").include(request, response);
        }
    }
}