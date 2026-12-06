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

@WebServlet(name = "ComplaintController", urlPatterns = {"/ComplaintController"})
public class ComplaintController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        
        StringBuilder json = new StringBuilder("[");
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM complaints");
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                if (json.length() > 1) json.append(",");
                json.append(String.format(
                    "{\"complaint_id\":\"CMP%03d\",\"submission_date\":\"%s\",\"complaint_type\":\"%s\",\"complaint_detail\":\"%s\",\"complaint_status\":\"%s\",\"submitting_tenant_id\":\"%s\"}",
                    rs.getInt("complaint_id"), rs.getDate("submission_date").toString(), rs.getString("complaint_type"),
                    rs.getString("complaint_detail"), rs.getString("complaint_status"), rs.getString("submitting_tenant_id")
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
        String cmpIdStr = request.getParameter("complaint_id"); 
        String type = request.getParameter("complaint_type");
        String detail = request.getParameter("complaint_detail");
        String status = request.getParameter("complaint_status");
        String tenantId = request.getParameter("submitting_tenant_id");

        try (Connection conn = DatabaseConnection.getConnection()) {
            if ("delete".equals(action)) {
                int id = Integer.parseInt(cmpIdStr.replace("CMP", ""));
                String sql = "DELETE FROM complaints WHERE complaint_id = ?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, id);
                    ps.executeUpdate();
                }
            } else if ("updateStatus".equals(action)) {
                int id = Integer.parseInt(cmpIdStr.replace("CMP", ""));
                String sql = "UPDATE complaints SET complaint_status=? WHERE complaint_id=?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, status);
                    ps.setInt(2, id);
                    ps.executeUpdate();
                }
            } else {
                // Insert New
                String sql = "INSERT INTO complaints (submission_date, complaint_type, complaint_detail, complaint_status, submitting_tenant_id) VALUES (CURDATE(), ?, ?, 'Pending', ?)";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, type);
                    ps.setString(2, detail);
                    ps.setString(3, tenantId);
                    ps.executeUpdate();
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}