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
        String name = request.getParameter("username");
        String password = request.getParameter("password");

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        try (Connection conn = DB.get()) {
            PreparedStatement ps = conn.prepareStatement("SELECT id FROM users WHERE username = ?");
            ps.setString(1, name);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                out.println("<div class='alert alert-danger'>Username already exists!</div>");
                request.getRequestDispatcher("register.jsp").include(request, response);
            } else {
                PreparedStatement insertStmt = conn.prepareStatement(
                        "INSERT INTO users (username, password) VALUES (?, ?)", Statement.RETURN_GENERATED_KEYS);
                insertStmt.setString(1, name);
                insertStmt.setString(2, password);
                insertStmt.executeUpdate();

                ResultSet keys = insertStmt.getGeneratedKeys();
                Integer id = null;
                if (keys.next())
                    id = keys.getInt(1);

                User user = new User(id, name, password);
                request.getSession().setAttribute("user", user);

                out.println("<div class='alert alert-success'>Registration successful! Please login.</div>");
                request.getRequestDispatcher("login.jsp").include(request, response);
            }
        } catch (Exception e) {
            out.println("<div class='alert alert-danger'>Error: " + e.getMessage() + "</div>");
            request.getRequestDispatcher("register.jsp").include(request, response);
        }
    }
}