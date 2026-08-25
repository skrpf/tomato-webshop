package controllers;

import models.OrderRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import jakarta.annotation.PostConstruct;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

@RestController
public class OrderController {

    // Spring Boot automatically injects the HikariCP Connection Pool here
    @Autowired
    private DataSource dataSource;

    // Run this exactly once when the server starts to prevent bottlenecking the API
    @PostConstruct
    public void initDatabase() {
        String createTableSQL = "CREATE TABLE IF NOT EXISTS WebOrders (" +
                                "id SERIAL PRIMARY KEY, " +
                                "customerName TEXT, " +
                                "restaurantName TEXT, " +
                                "address TEXT, " +
                                "totalAmount REAL, " +
                                "eta TEXT)";
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(createTableSQL);
        } catch (SQLException e) {
            System.out.println("Order DB Init Error: " + e.getMessage());
        }
    }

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
        
        // Excellent logic for testing priority routing based on local campus deliveries
        if (address.contains("iit") || address.contains("campus")) {
            calculatedEta = "15 Minutes (Priority Route)";
        } else if (address.contains("downtown")) {
            calculatedEta = "25 Minutes";
        }
        System.out.println("Assigned ETA: " + calculatedEta);

        // 2. Save the order permanently to PostgreSQL
        saveOrderToDatabase(order, calculatedEta);
        
        // 3. Send the real ETA back to the browser as JSON
        return "{\"message\": \"Order confirmed!\", \"eta\": \"" + calculatedEta + "\"}";
    }

    // The JDBC Database Logic
    private void saveOrderToDatabase(OrderRequest order, String eta) {
        String insertSQL = "INSERT INTO WebOrders (customerName, restaurantName, address, totalAmount, eta) VALUES (?, ?, ?, ?, ?)";

        // Grab a connection from the pool instead of using the raw DriverManager
        try (Connection conn = dataSource.getConnection();
             PreparedStatement insertStmt = conn.prepareStatement(insertSQL)) {
             
            insertStmt.setString(1, order.getCustomerName());
            insertStmt.setString(2, order.getRestaurantName());
            insertStmt.setString(3, order.getAddress());
            insertStmt.setDouble(4, order.getTotalAmount());
            insertStmt.setString(5, eta);
            insertStmt.executeUpdate();
            
            System.out.println(" Order successfully written to PostgreSQL Database!");
            System.out.println("-------------------------------\n");

        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }
}