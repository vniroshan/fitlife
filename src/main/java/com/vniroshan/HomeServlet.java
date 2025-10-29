package com.vniroshan;

import javax.servlet.*;
import javax.servlet.http.*;
import java.io.*;
import com.vniroshan.model.User;

public class HomeServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        if (session != null && session.getAttribute("user") != null) {
            User user = (User) session.getAttribute("user");
            out.println("<!DOCTYPE html><html><head><title>Home</title>");
            out.println("<link rel='stylesheet' href='https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css'></head><body>");
            out.println("<div class='container mt-5'>");
            out.println("<div class='card shadow'>");
            out.println("<div class='card-body'>");
            out.println("<h2 class='card-title'>Welcome, " + user.getName() + "!</h2>");
            out.println("<p>Your user ID: " + user.getId() + "</p>");
            out.println("<a href='logout' class='btn btn-danger'>Logout</a>");
            out.println("</div></div></div></body></html>");
        } else {
            response.sendRedirect("login.jsp");
        }
    }
}