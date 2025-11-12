package com.vniroshan;

import javax.servlet.*;
import javax.servlet.http.*;
import java.io.*;
import java.sql.*;
import java.util.*;
import java.time.*;
import java.time.format.*;
import com.vniroshan.model.User;
import com.vniroshan.model.Workout;

public class HomeServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);

        if (session != null && session.getAttribute("user") != null) {
            User user = (User) session.getAttribute("user");
            
            try (Connection conn = com.vniroshan.db.DB.get()) {
                // Get all workouts for statistics
                PreparedStatement ps = conn.prepareStatement(
                    "SELECT * FROM workouts WHERE user_id = ? ORDER BY date DESC");
                ps.setInt(1, user.getId());
                ResultSet rs = ps.executeQuery();
                
                List<Workout> allWorkouts = new ArrayList<>();
                int totalCalories = 0;
                int totalDuration = 0;
                Map<String, Integer> activityCount = new HashMap<>();
                
                while (rs.next()) {
                    Workout w = new Workout(
                        rs.getInt("id"),
                        rs.getInt("user_id"),
                        rs.getString("type"),
                        rs.getInt("duration"),
                        rs.getInt("calories"),
                        rs.getString("date"),
                        rs.getString("notes")
                    );
                    allWorkouts.add(w);
                    totalCalories += w.getCalories();
                    totalDuration += w.getDuration();
                    activityCount.put(w.getType(), activityCount.getOrDefault(w.getType(), 0) + 1);
                }
                
                // Get this week's workouts
                LocalDate today = LocalDate.now();
                LocalDate weekStart = today.minusDays(today.getDayOfWeek().getValue() - 1);
                int weekWorkouts = 0;
                
                for (Workout w : allWorkouts) {
                    try {
                        LocalDate workoutDate = LocalDate.parse(w.getDate());
                        if (!workoutDate.isBefore(weekStart)) {
                            weekWorkouts++;
                        }
                    } catch (Exception e) {
                        // Skip invalid dates
                    }
                }
                
                // Get recent 5 workouts
                List<Workout> recentWorkouts = allWorkouts.size() > 5 
                    ? allWorkouts.subList(0, 5) 
                    : allWorkouts;
                
                // Get last 7 days data for chart
                Map<String, Integer> weeklyCalories = new LinkedHashMap<>();
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                
                for (int i = 6; i >= 0; i--) {
                    LocalDate date = today.minusDays(i);
                    weeklyCalories.put(date.format(formatter), 0);
                }
                
                for (Workout w : allWorkouts) {
                    if (weeklyCalories.containsKey(w.getDate())) {
                        weeklyCalories.put(w.getDate(), weeklyCalories.get(w.getDate()) + w.getCalories());
                    }
                }
                
                // Set attributes
                request.setAttribute("totalWorkouts", allWorkouts.size());
                request.setAttribute("totalCalories", totalCalories);
                request.setAttribute("totalDuration", totalDuration);
                request.setAttribute("weekWorkouts", weekWorkouts);
                request.setAttribute("recentWorkouts", recentWorkouts);
                request.setAttribute("activityCount", activityCount);
                request.setAttribute("weeklyCalories", weeklyCalories);
                
                request.getRequestDispatcher("home.jsp").forward(request, response);
                
            } catch (Exception e) {
                throw new ServletException(e);
            }
        } else {
            response.sendRedirect("login.jsp");
        }
    }
}