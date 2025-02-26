package nz.ac.canterbury.seng302.homehelper;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;

/**
 * Home Helper web app entry-point
 * Note @link{SpringBootApplication} annotation
 * The Spring Security's auto-configurations
 */
@SpringBootApplication(exclude = { SecurityAutoConfiguration.class })
// We exclude the Security's auto-configurations so we can implement our own Spring Security configuration manually
public class HomeHelperApplication {

	/**
	 * Main entry point, runs the Spring application
	 * @param args command line arguments
	 */
	public static void main(String[] args) {
		SpringApplication.run(HomeHelperApplication.class, args);
	}

}
