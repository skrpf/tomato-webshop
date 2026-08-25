package controllers;

import models.MenuItem;
import models.Restaurant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.annotation.PostConstruct;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
public class MenuController {

    // Spring Boot automatically injects the HikariCP Connection Pool here!
    @Autowired
    private DataSource dataSource;

    // @PostConstruct tells Spring Boot to run this method the exact second the server turns on
    @PostConstruct
    public void initDatabase() {
        // PostgreSQL uses SERIAL instead of INTEGER PRIMARY KEY for auto-incrementing IDs
        String createRestaurants = "CREATE TABLE IF NOT EXISTS Restaurants (id SERIAL PRIMARY KEY, name TEXT UNIQUE, location TEXT)";
        String createMenuItems = "CREATE TABLE IF NOT EXISTS MenuItems (id SERIAL PRIMARY KEY, restaurant_id INTEGER, name TEXT, price REAL)";

        // Grab a connection from the pool instead of using the raw DriverManager
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {

            // 1. Ensure tables exist
            stmt.execute(createRestaurants);
            stmt.execute(createMenuItems);

            // 2. Check if the database is empty. If it is, inject our default menu data!
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM Restaurants");
            if (rs.next() && rs.getInt(1) == 0) {
                // Hardcoding IDs here to ensure they match the restaurant_id foreign keys below
                stmt.execute("INSERT INTO Restaurants (id, name, location) VALUES (1, 'Pizza Paradise', 'Downtown')");
                stmt.execute("INSERT INTO Restaurants (id, name, location) VALUES (2, 'Burger Barn', 'Uptown')");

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
        // We use a LinkedHashMap to group items by Restaurant name instantly
        Map<String, Restaurant> restaurantMap = new LinkedHashMap<>();
        
        // The Optimized JOIN Query: Grabs all restaurants and their menus in exactly 1 database call
        String sql = "SELECT r.name AS rest_name, r.location, m.name AS item_name, m.price " +
                     "FROM Restaurants r LEFT JOIN MenuItems m ON r.id = m.restaurant_id";

        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String restName = rs.getString("rest_name");
                String location = rs.getString("location");
                String itemName = rs.getString("item_name");
                double price = rs.getDouble("price");

                // If the restaurant isn't in our map yet, add it with an empty menu list
                restaurantMap.putIfAbsent(restName, new Restaurant(restName, location, new ArrayList<>()));
                
                // If there is a menu item attached to this row, add it to the specific restaurant's menu
                if (itemName != null) {
                    restaurantMap.get(restName).getMenu().add(new MenuItem(itemName, price));
                }
            }
        } catch (SQLException e) {
            System.out.println("Fetch Error: " + e.getMessage());
        }
        
        // Spring Boot automatically converts this Java List into perfect JSON!
        return new ArrayList<>(restaurantMap.values());
    }
}