package nz.ac.canterbury.seng302.homehelper.configuration;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

@Configuration
@PropertySource("classpath:env.properties")
public class AppConfig {
    // Configuration beans can be added here if needed
}
