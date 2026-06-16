package controllers;

import models.User;
import org.springframework.web.bind.annotation.*;
import jakarta.annotation.PostConstruct;

import java.sql.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/users") // This adds "/api/users" to the start of all routes below!
public class UserController {

    private static final String DB_URL = "jdbc:sqlite:webshop.db?busy_timeout=5000";

    // 1. Initialize the Table
    @PostConstruct
    public void initDatabase() {
        String createTableSQL = "CREATE TABLE IF NOT EXISTS Users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "username TEXT UNIQUE NOT NULL, " +
                "password TEXT NOT NULL, " +
                "fullName TEXT, " +
                "defaultAddress TEXT)";
                
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {
            stmt.execute(createTableSQL);
            System.out.println(" Users database table is ready!");
        } catch (SQLException e) {
            System.out.println(" User DB Error: " + e.getMessage());
        }
    }

    // 2. Registration Endpoint
    @PostMapping("/register")
    public Map<String, Object> registerUser(@RequestBody User user) {
        Map<String, Object> response = new HashMap<>();
        String sql = "INSERT INTO Users (username, password, fullName, defaultAddress) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
             
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getPassword()); // *Pro-tip: In a real production app, we would encrypt this!*
            pstmt.setString(3, user.getFullName());
            pstmt.setString(4, user.getDefaultAddress());
            pstmt.executeUpdate();
            
            response.put("success", true);
            response.put("message", "User registered successfully!");
        } catch (SQLException e) {
            response.put("success", false);
            // Catch the specific error if two people try to use the same username
            if (e.getMessage().contains("UNIQUE constraint failed")) {
                response.put("message", "Username already exists!");
            } else {
                response.put("message", "Database error: " + e.getMessage());
            }
        }
        return response;
    }

    // 3. Login Endpoint
    @PostMapping("/login")
    public Map<String, Object> loginUser(@RequestBody User loginAttempt) {
        Map<String, Object> response = new HashMap<>();
        String sql = "SELECT * FROM Users WHERE username = ? AND password = ?";
        
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
             
            pstmt.setString(1, loginAttempt.getUsername());
            pstmt.setString(2, loginAttempt.getPassword());
            
            ResultSet rs = pstmt.executeQuery();
            
            // If rs.next() is true, it means we found a matching row in the database!
            if (rs.next()) {
                response.put("success", true);
                response.put("message", "Login successful!");
                
                // Package up the user's data (BUT NOT THE PASSWORD) to send back to the frontend
                Map<String, String> userData = new HashMap<>();
                userData.put("fullName", rs.getString("fullName"));
                userData.put("defaultAddress", rs.getString("defaultAddress"));
                userData.put("username", rs.getString("username"));
                
                response.put("user", userData);
            } else {
                response.put("success", false);
                response.put("message", "Invalid username or password.");
            }
        } catch (SQLException e) {
            response.put("success", false);
            response.put("message", "Database error: " + e.getMessage());
        }
        return response;
    }
}
