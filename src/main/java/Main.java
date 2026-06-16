import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"controllers", "managers", "models"})
public class Main {

    public static void main(String[] args) {
        System.out.println("Starting the Webshop Server...");
        SpringApplication.run(Main.class, args);
    }
}