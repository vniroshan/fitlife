package com.vniroshan;

import javax.servlet.*;
import javax.servlet.http.*;
import java.io.*;
import java.sql.*;
import com.vniroshan.model.User;

public class LoginServlet extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String name = request.getParameter("username");
        String password = request.getParameter("password");

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        try (Connection conn = com.vniroshan.db.DB.get()) {
            PreparedStatement stmt = conn.prepareStatement("SELECT id, username, password FROM users WHERE username = ? AND password = ?");
            stmt.setString(1, name);
            stmt.setString(2, password); 
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Integer id = rs.getInt("id");
                String username = rs.getString("username");
                String pwd = rs.getString("password");
                User user = new User(id, username, pwd);

                HttpSession session = request.getSession();
                session.setAttribute("user", user);

                Cookie userCookie = new Cookie("username", username);
                userCookie.setMaxAge(60 * 60); 
                response.addCookie(userCookie);

                response.sendRedirect("home.jsp");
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