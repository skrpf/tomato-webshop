package controllers;

import models.OrderRequest;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

@RestController
public class OrderController {

    private static final String DB_URL = "jdbc:sqlite:webshop.db?busy_timeout=5000";

    @PostMapping("/api/orders")
    public String receiveOrder(@RequestBody OrderRequest order) {
        
        System.out.println("\n>>> NEW WEB ORDER RECEIVED! <<<");
        System.out.println("Customer: " + order.getCustomerName());
        System.out.println("Restaurant: " + order.getRestaurantName());
        System.out.println("Address: " + order.getAddress());
        System.out.println("Total: ₹" + order.getTotalAmount());
        
        // 1. Calculate the ETA based on the address
        String address = order.getAddress().toLowerCase();
        String calculatedEta = "45 Minutes"; // Default
        
        if (address.contains("iit") || address.contains("campus")) {
            calculatedEta = "15 Minutes (Priority Route)";
        } else if (address.contains("downtown")) {
            calculatedEta = "25 Minutes";
        }
        System.out.println("Assigned ETA: " + calculatedEta);

        // 2. Save the order permanently to SQLite
        saveOrderToDatabase(order, calculatedEta);
        
        // 3. Send the real ETA back to the browser as JSON
        return "{\"message\": \"Order confirmed!\", \"eta\": \"" + calculatedEta + "\"}";
    }

    // The JDBC Database Logic
    private void saveOrderToDatabase(OrderRequest order, String eta) {
        
        // FIXED: Column names now EXACTLY match what AdminController is looking for!
        String createTableSQL = "CREATE TABLE IF NOT EXISTS WebOrders (" +
                                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                                "customerName TEXT, " +
                                "restaurantName TEXT, " +
                                "address TEXT, " +
                                "totalAmount REAL, " +
                                "eta TEXT)";
                                
        String insertSQL = "INSERT INTO WebOrders (customerName, restaurantName, address, totalAmount, eta) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            
            // 1. Create the table FIRST using a basic Statement
            try (var stmt = conn.createStatement()) {
                stmt.execute(createTableSQL);
            }
            
            // 2. NOW it is safe to prepare and execute the INSERT statement
            try (PreparedStatement insertStmt = conn.prepareStatement(insertSQL)) {
                insertStmt.setString(1, order.getCustomerName());
                insertStmt.setString(2, order.getRestaurantName());
                insertStmt.setString(3, order.getAddress());
                insertStmt.setDouble(4, order.getTotalAmount());
                insertStmt.setString(5, eta);
                insertStmt.executeUpdate();
            }
            
            System.out.println(" Order successfully written to SQLite Database!");
            System.out.println("-------------------------------\n");

        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }
}