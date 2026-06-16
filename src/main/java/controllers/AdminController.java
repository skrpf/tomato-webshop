package controllers;

import org.springframework.web.bind.annotation.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    // Using our newly upgraded connection string!
    private static final String DB_URL = "jdbc:sqlite:webshop.db?busy_timeout=5000";

    @GetMapping("/orders")
    public List<Map<String, Object>> getAllOrders() {
        List<Map<String, Object>> allOrders = new ArrayList<>();
        
        // We select everything from the WebOrders table
        String sql = "SELECT * FROM WebOrders ORDER BY id DESC"; 
        
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
             
            while (rs.next()) {
                Map<String, Object> order = new HashMap<>();
                order.put("id", rs.getInt("id"));
                order.put("customerName", rs.getString("customerName"));
                order.put("restaurantName", rs.getString("restaurantName"));
                order.put("address", rs.getString("address"));
                order.put("totalAmount", rs.getDouble("totalAmount"));
                
                // Add the order to our list
                allOrders.add(order);
            }
            
        } catch (SQLException e) {
            System.out.println(" Admin Fetch Error: " + e.getMessage());
        }
        
        return allOrders; // Spring Boot automatically converts this List of Maps into a JSON Array!
    }
}