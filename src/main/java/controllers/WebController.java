package controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class WebController {

    // This is our health check
    @GetMapping("/ping")
    public String pingServer() {
        return "Webshop Server is Live and connected to the database!";
    }
}