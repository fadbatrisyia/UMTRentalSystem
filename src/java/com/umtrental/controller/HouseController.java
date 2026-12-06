package com.umtrental.controller;

import com.umtrental.dao.DatabaseConnection;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(name = "HouseController", urlPatterns = {"/HouseController"})
public class HouseController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        
        StringBuilder json = new StringBuilder("[");
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM houses");
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                if (json.length() > 1) json.append(",");
                json.append(String.format(
                    "{\"house_id\":\"%s\",\"location\":\"%s\",\"rental_price\":%.2f,\"facilities\":\"%s\",\"availability\":%b}",
                    rs.getString("house_id"), rs.getString("location"), rs.getBigDecimal("rental_price"),
                    rs.getString("facilities"), rs.getBoolean("availability")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        json.append("]");
        out.print(json.toString());
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        String houseId = request.getParameter("house_id");
        String location = request.getParameter("location");
        String priceStr = request.getParameter("rental_price");
        String facilities = request.getParameter("facilities");
        String availabilityStr = request.getParameter("availability");

        try (Connection conn = DatabaseConnection.getConnection()) {
            if ("delete".equals(action)) {
                String sql = "DELETE FROM houses WHERE house_id = ?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, houseId);
                    ps.executeUpdate();
                }
            } else {
                // Check if exist for Update, else Insert
                String checkSql = "SELECT COUNT(*) FROM houses WHERE house_id = ?";
                boolean exists = false;
                try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
                    ps.setString(1, houseId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next() && rs.getInt(1) > 0) exists = true;
                    }
                }

                if (exists) {
                    String sql = "UPDATE houses SET location=?, rental_price=?, facilities=?, availability=? WHERE house_id=?";
                    try (PreparedStatement ps = conn.prepareStatement(sql)) {
                        ps.setString(1, location);
                        ps.setDouble(2, Double.parseDouble(priceStr));
                        ps.setString(3, facilities);
                        ps.setBoolean(4, Boolean.parseBoolean(availabilityStr));
                        ps.setString(5, houseId);
                        ps.executeUpdate();
                    }
                } else {
                    String sql = "INSERT INTO houses VALUES (?, ?, ?, ?, ?)";
                    try (PreparedStatement ps = conn.prepareStatement(sql)) {
                        ps.setString(1, houseId);
                        ps.setString(2, location);
                        ps.setDouble(3, Double.parseDouble(priceStr));
                        ps.setString(4, facilities);
                        ps.setBoolean(5, Boolean.parseBoolean(availabilityStr));
                        ps.executeUpdate();
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}