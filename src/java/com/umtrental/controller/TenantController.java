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

@WebServlet(name = "TenantController", urlPatterns = {"/TenantController"})
public class TenantController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        
        StringBuilder json = new StringBuilder("[");
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM tenants");
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                if (json.length() > 1) json.append(",");
                json.append(String.format(
                    "{\"tenant_id\":\"%s\",\"name\":\"%s\",\"contact_details\":\"%s\",\"identification\":\"%s\",\"assigned_house_id\":\"%s\"}",
                    rs.getString("tenant_id"), rs.getString("name"), rs.getString("contact_details"),
                    rs.getString("identification"), rs.getString("assigned_house_id")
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
        String tenantId = request.getParameter("tenant_id");
        String name = request.getParameter("name");
        String contact = request.getParameter("contact_details");
        String ic = request.getParameter("identification");
        String houseId = request.getParameter("assigned_house_id");

        try (Connection conn = DatabaseConnection.getConnection()) {
            if ("delete".equals(action)) {
                String sql = "DELETE FROM tenants WHERE tenant_id = ?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, tenantId);
                    ps.executeUpdate();
                }
            } else {
                String checkSql = "SELECT COUNT(*) FROM tenants WHERE tenant_id = ?";
                boolean exists = false;
                try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
                    ps.setString(1, tenantId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next() && rs.getInt(1) > 0) exists = true;
                    }
                }

                if (exists) {
                    String sql = "UPDATE tenants SET name=?, contact_details=?, identification=?, assigned_house_id=? WHERE tenant_id=?";
                    try (PreparedStatement ps = conn.prepareStatement(sql)) {
                        ps.setString(1, name);
                        ps.setString(2, contact);
                        ps.setString(3, ic);
                        ps.setString(4, houseId);
                        ps.setString(5, tenantId);
                        ps.executeUpdate();
                    }
                } else {
                    String sql = "INSERT INTO tenants VALUES (?, ?, ?, ?, ?)";
                    try (PreparedStatement ps = conn.prepareStatement(sql)) {
                        ps.setString(1, tenantId);
                        ps.setString(2, name);
                        ps.setString(3, contact);
                        ps.setString(4, ic);
                        ps.setString(5, houseId);
                        ps.executeUpdate();
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
