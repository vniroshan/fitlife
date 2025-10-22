package com.vniroshan;

import javax.servlet.*;
import javax.servlet.http.*;
import java.io.*;

public class HomeServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        if (session != null && session.getAttribute("username") != null) {
            String username = (String) session.getAttribute("username");
            out.println("<!DOCTYPE html><html><head><title>Home</title>");
            out.println("<link rel='stylesheet' href='https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css'></head><body>");
            out.println("<div class='container'><h2>Welcome, " + username + "!</h2>");
            out.println("<a href='logout' class='btn btn-danger'>Logout</a></div></body></html>");
        } else {
            response.sendRedirect("login.html");
        }
    }
}