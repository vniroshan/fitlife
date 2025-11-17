package com.vniroshan;

import javax.servlet.*;
import javax.servlet.http.*;
import java.io.*;
import java.sql.*;
import com.vniroshan.model.User;
import com.vniroshan.db.DB;

public class RegisterServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String ageStr = request.getParameter("age");
        String gender = request.getParameter("gender");
        String heightStr = request.getParameter("height");
        String weightStr = request.getParameter("weight");

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        // Validation
        StringBuilder errors = new StringBuilder();
        
        if (name == null || name.trim().isEmpty()) {
            errors.append("Name is required.<br>");
        } else if (name.trim().length() < 2) {
            errors.append("Name must be at least 2 characters long.<br>");
        }
        
        if (email == null || email.trim().isEmpty()) {
            errors.append("Email is required.<br>");
        } else if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            errors.append("Invalid email format.<br>");
        }
        
        if (password == null || password.isEmpty()) {
            errors.append("Password is required.<br>");
        } else if (password.length() < 6) {
            errors.append("Password must be at least 6 characters long.<br>");
        }
        
        Integer age = null;
        if (ageStr != null && !ageStr.trim().isEmpty()) {
            try {
                age = Integer.parseInt(ageStr);
                if (age < 13 || age > 120) {
                    errors.append("Age must be between 13 and 120.<br>");
                }
            } catch (NumberFormatException e) {
                errors.append("Invalid age format.<br>");
            }
        }
        
        Double height = null;
        if (heightStr != null && !heightStr.trim().isEmpty()) {
            try {
                height = Double.parseDouble(heightStr);
                if (height <= 0 || height > 300) {
                    errors.append("Height must be between 0 and 300 cm.<br>");
                }
            } catch (NumberFormatException e) {
                errors.append("Invalid height format.<br>");
            }
        }
        
        Double weight = null;
        if (weightStr != null && !weightStr.trim().isEmpty()) {
            try {
                weight = Double.parseDouble(weightStr);
                if (weight <= 0 || weight > 500) {
                    errors.append("Weight must be between 0 and 500 kg.<br>");
                }
            } catch (NumberFormatException e) {
                errors.append("Invalid weight format.<br>");
            }
        }
        
        if (errors.length() > 0) {
            out.println("<div class='alert alert-danger'>" + errors.toString() + "</div>");
            request.getRequestDispatcher("register.jsp").include(request, response);
            return;
        }

        try (Connection conn = DB.get()) {
            PreparedStatement ps = conn.prepareStatement("SELECT id FROM users WHERE email = ?");
            ps.setString(1, email.trim().toLowerCase());
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                out.println("<div class='alert alert-danger'>Email already exists!</div>");
                request.getRequestDispatcher("register.jsp").include(request, response);
            } else {
                PreparedStatement insertStmt = conn.prepareStatement(
                        "INSERT INTO users (name, email, password, age, gender, height, weight) VALUES (?, ?, ?, ?, ?, ?, ?)", 
                        Statement.RETURN_GENERATED_KEYS);
                insertStmt.setString(1, name.trim());
                insertStmt.setString(2, email.trim().toLowerCase());
                insertStmt.setString(3, password);
                insertStmt.setObject(4, age);
                insertStmt.setString(5, gender);
                insertStmt.setObject(6, height);
                insertStmt.setObject(7, weight);
                insertStmt.executeUpdate();

                response.sendRedirect("login.jsp?registered=true");
            }
        } catch (Exception e) {
            out.println("<div class='alert alert-danger'>Error: " + e.getMessage() + "</div>");
            request.getRequestDispatcher("register.jsp").include(request, response);
        }
    }
}