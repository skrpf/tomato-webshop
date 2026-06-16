package models;

import java.util.List;

public class Restaurant {
    private String name;
    private String location;
    private List<MenuItem> menu;

    public Restaurant(String name, String location, List<MenuItem> menu) {
        this.name = name;
        this.location = location;
        this.menu = menu;
    }

    public String getName() { return name; }
    public String getLocation() { return location; }
    public List<MenuItem> getMenu() { return menu; }
}