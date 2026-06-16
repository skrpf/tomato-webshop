package controllers;

import models.MenuItem;
import models.Restaurant;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.annotation.PostConstruct;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@RestController
public class MenuController {

    // @PostConstruct tells Spring Boot to run this method the exact second the server turns on
    @PostConstruct
    public void initDatabase() {
        String createRestaurants = "CREATE TABLE IF NOT EXISTS Restaurants (id INTEGER PRIMARY KEY, name TEXT UNIQUE, location TEXT)";
        String createMenuItems = "CREATE TABLE IF NOT EXISTS MenuItems (id INTEGER PRIMARY KEY, restaurant_id INTEGER, name TEXT, price REAL)";

        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:webshop.db");
             Statement stmt = conn.createStatement()) {

            // 1. Ensure tables exist
            stmt.execute(createRestaurants);
            stmt.execute(createMenuItems);

            // 2. Check if the database is empty. If it is, inject our default menu data!
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM Restaurants");
            if (rs.next() && rs.getInt(1) == 0) {
                stmt.execute("INSERT INTO Restaurants (name, location) VALUES ('Pizza Paradise', 'Downtown')");
                stmt.execute("INSERT INTO Restaurants (name, location) VALUES ('Burger Barn', 'Uptown')");

                // Pizza Paradise (ID 1) Menu
                stmt.execute("INSERT INTO MenuItems (restaurant_id, name, price) VALUES (1, 'Margherita', 300)");
                stmt.execute("INSERT INTO MenuItems (restaurant_id, name, price) VALUES (1, 'Pepperoni', 450)");
                
                // Burger Barn (ID 2) Menu
                stmt.execute("INSERT INTO MenuItems (restaurant_id, name, price) VALUES (2, 'Cheese Burger', 150)");
                stmt.execute("INSERT INTO MenuItems (restaurant_id, name, price) VALUES (2, 'Fries', 80)");
                
                System.out.println(" Seeded Database with default Menus!");
            }
        } catch (SQLException e) {
            System.out.println("❌ Menu DB Error: " + e.getMessage());
        }
    }

    // The API endpoint that the Javascript Frontend calls
    @GetMapping("/api/restaurants")
    public List<Restaurant> getRestaurants() {
        List<Restaurant> restaurants = new ArrayList<>();

        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:webshop.db");
             Statement stmt = conn.createStatement();
             ResultSet rsRest = stmt.executeQuery("SELECT * FROM Restaurants")) {

            // Loop through every restaurant in the database
            while (rsRest.next()) {
                int restId = rsRest.getInt("id");
                String name = rsRest.getString("name");
                String location = rsRest.getString("location");

                List<MenuItem> menu = new ArrayList<>();
                
                // Find all menu items that belong to THIS specific restaurant
                try (PreparedStatement itemStmt = conn.prepareStatement("SELECT * FROM MenuItems WHERE restaurant_id = ?")) {
                    itemStmt.setInt(1, restId);
                    ResultSet rsItems = itemStmt.executeQuery();
                    while (rsItems.next()) {
                        menu.add(new MenuItem(rsItems.getString("name"), rsItems.getDouble("price")));
                    }
                }
                
                // Package it up into our Java Object
                restaurants.add(new Restaurant(name, location, menu));
            }
        } catch (SQLException e) {
            System.out.println("Fetch Error: " + e.getMessage());
        }
        
        // Spring Boot automatically converts this Java List into perfect JSON!
        return restaurants;
    }
}