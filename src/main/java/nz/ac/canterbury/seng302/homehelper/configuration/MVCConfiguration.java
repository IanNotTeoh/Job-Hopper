package nz.ac.canterbury.seng302.homehelper.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;

@Configuration
public class MVCConfiguration implements WebMvcConfigurer {

    @Value("${app.image-path-directory}")
    private String imagePathDirectory;

    @Value("${app.profile-image-path-directory}")
    private String profileImagePathDirectory;

    @Value("${app.job-image-path-directory}")
    private String jobImagePathDirectory;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String currentDir = new File(System.getProperty("user.dir")).getAbsolutePath();

        // Check directory exists, otherwise make one
        String uploadPathProfile = ("file:" + currentDir + imagePathDirectory + profileImagePathDirectory);

        registry.addResourceHandler("/profilePic/**").addResourceLocations(uploadPathProfile);

        // Job picture
        String uploadPathJob = ("file:" + currentDir + imagePathDirectory + jobImagePathDirectory);

        registry.addResourceHandler("/jobImage/**").addResourceLocations(uploadPathJob);

        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/", "classpath:/public/", "classpath:/resources/", "classpath:/META-INF/resources/");
    }
}