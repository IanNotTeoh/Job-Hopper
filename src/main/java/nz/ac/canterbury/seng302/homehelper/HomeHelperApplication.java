package nz.ac.canterbury.seng302.homehelper;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import io.github.cdimascio.dotenv.Dotenv;

/**
 * Home Helper web app entry-point
 * Note @link{SpringBootApplication} annotation
 */
@SpringBootApplication
public class HomeHelperApplication {

    /**
     * Main entry point, runs the Spring application
     *
     * @param args command line arguments
     */
    public static void main(String[] args) {
        Dotenv dotenv = Dotenv.load();

        // Set environment variables manually
        System.setProperty("MAIL_USER", dotenv.get("MAIL_USER"));
        System.setProperty("MAIL_PASS", dotenv.get("MAIL_PASS"));

        SpringApplication.run(HomeHelperApplication.class, args);
    }

}
