package com.vniroshan;

import javax.servlet.*;
import javax.servlet.http.*;
import java.io.*;
import java.util.*;

public class RegisterServlet extends HttpServlet {
    static Map<String, String> users = new HashMap<>();

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        if (users.containsKey(username)) {
            out.println("<div class='alert alert-danger'>Username already exists!</div>");
            request.getRequestDispatcher("register.html").include(request, response);
        } else {
            users.put(username, password);
            out.println("<div class='alert alert-success'>Registration successful! Please login.</div>");
            request.getRequestDispatcher("login.html").include(request, response);
        }
    }
}