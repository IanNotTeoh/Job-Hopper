package nz.ac.canterbury.seng302.homehelper.configuration;

import nz.ac.canterbury.seng302.homehelper.service.CustomAuthenticationProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
/**
 * Custom Security Configuration
* Such functionality was previously handled by WebSecurityConfigurerAdapter
 4 */
@Configuration
@EnableWebSecurity
//@ComponentScan("nz.ac.canterbury.seng302.homehelper.security")
//check
public class SecurityConfiguration {

//    @Autowired
//    private CustomAuthenticationProvider authProvider;
    /** Defines the password encoder bean using BCrypt hashing.
     * @return an instance of {@link BCryptPasswordEncoder}
     **/
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    /**
     * Create an Authentication Manager with our {@link CustomAuthenticationProvider}
     * @param http http security configuration object from Spring
     * @param customAuthenticationProvider a custom authentication provider for validating user credentials
     * @return a new authentication manager instance
     * @throws Exception if the AuthenticationManager can not be built
     */
// it is disposable for authenticating users, it injects and register the
// CustomAuthenticationProvider  our custom logic fo r authenticating user
// email and password. This function is used when Spring Security processes
// login requests (POST /login), it inside using the default authenticator
// provider it users teh custom authenticator we made


    @Bean
    public AuthenticationManager authManager(HttpSecurity http , CustomAuthenticationProvider customAuthenticationProvider) throws Exception {
        //HttpSecurity http is to configure security settings in Spring
        // Security.
        AuthenticationManagerBuilder authenticationManagerBuilder = http.getSharedObject(AuthenticationManagerBuilder.class);
        //Retrieves an instance of AuthenticationManagerBuilder from HttpSecurity
        authenticationManagerBuilder.authenticationProvider(customAuthenticationProvider);
        // Register the CustomAuthenticationProvider  with the
        // AuthenticationManagerBuilder, so we can use it when authenticating.
        return authenticationManagerBuilder.build();

    }

    /**
     * Configures security settings for HTTP requests, authentication, and authorization.
     * - Allows public access to specific endpoints (e.g., login,
     * registration, index).
     * - Requires authentication for all other endpoints.
     * - Configures login and logout behavior.
     *
     * @param http the HttpSecurity configuration object
     * @return an instance of {@link SecurityFilterChain}
     * @throws Exception if security configuration fails
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        // Allow h2 console through security. Note: Spring 6 broke the nicer
        // way to do this (i.e. how the authorisation is handled below)
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/h2/**").permitAll() // allows access to H2 database
                        .requestMatchers("/", "/register", "/login","/index",
                                "/main"
                                ).permitAll() // Allow "/", "/register", and "/login" to anyone (permitAll)
                        .requestMatchers("/css/**", "/js/**", "/images/**", "/webjars/**").permitAll()
                        .requestMatchers("/profile/**", "/redirectToUserProfile").permitAll()
                        //// Any other request requires authentication
                        .anyRequest().authenticated()
                )
                .headers(headers -> headers.frameOptions(frameOptions -> frameOptions.disable()))
                .csrf(csrf -> csrf.ignoringRequestMatchers("/h2/**"))
                //Define logging in, a POST "/login" endpoint now exists under the hood, after login redirect to user page
                .formLogin(form -> form
                        .loginPage("/login") // current login page using Get
                        // /login
                        .loginProcessingUrl("/login") //// Specifies what url to validate the credentials, in this case POST /login is handled for us by Spring Security
                                .usernameParameter("email")  //Matches login
                                // form input name
                                .passwordParameter("password")  //Matches login form input name
                        //// Redirect to /user if log in is successful
                        .defaultSuccessUrl("/main")
//                        .failureHandler(failureHandler)
                )
                // Define logging out, a POST "/logout" endpoint now exists under the hood, redirect to "/login", invalidate
                //session and remove cookie
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                );
        return http.build();
    }


}
