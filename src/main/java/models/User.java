package models;

public class User {
    private int id;
    private String username;
    private String password;
    private String fullName;
    private String defaultAddress;

    // Default constructor needed for Spring Boot JSON parsing
    public User() {}

    // Constructor for creating new users
    public User(String username, String password, String fullName, String defaultAddress) {
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.defaultAddress = defaultAddress;
    }

    // Getters
    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getFullName() { return fullName; }
    public String getDefaultAddress() { return defaultAddress; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setUsername(String username) { this.username = username; }
    public void setPassword(String password) { this.password = password; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setDefaultAddress(String defaultAddress) { this.defaultAddress = defaultAddress; }
}