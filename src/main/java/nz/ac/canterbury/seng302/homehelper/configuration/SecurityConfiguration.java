package nz.ac.canterbury.seng302.homehelper.configuration;

import nz.ac.canterbury.seng302.homehelper.service.CustomAuthenticationProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Custom Security Configuration
 * Such functionality was previously handled by WebSecurityConfigurerAdapter
 * 4
 */
@Configuration
@EnableWebSecurity
public class SecurityConfiguration {
    /**
     * Defines the password encoder bean using BCrypt hashing.
     *
     * @return an instance of {@link BCryptPasswordEncoder}
     **/
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Create an Authentication Manager with our {@link CustomAuthenticationProvider}
     *
     * @param http                         http security configuration object from Spring
     * @param customAuthenticationProvider a custom authentication provider for validating user credentials
     * @return a new authentication manager instance
     * @throws Exception if the AuthenticationManager can not be built
     */
    @Bean
    public AuthenticationManager authManager(HttpSecurity http, CustomAuthenticationProvider customAuthenticationProvider) throws Exception {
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
        // Allow h2 console through security.
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/h2/**").permitAll() // allows access to H2 database
                        .requestMatchers("/", "/register", "/login", "/index"
                                , "/sign-up-code", "/forgot-password",
                                "/reset-password/**"
                        ).permitAll() // Allow "/", "/register", and "/login" to anyone (permitAll)
                        .requestMatchers("/css/**", "/js/**", "/images/**", "/webjars/**").permitAll()
                        .requestMatchers("/main").hasRole("USER")
                        .requestMatchers("/profile/**", "redirect-user-profile", "/renovation/**", "/redirect-all-renovations").authenticated()
                        .anyRequest().permitAll()
                )
                .headers(headers -> headers
                        .contentSecurityPolicy(csp -> csp
                                .policyDirectives(
                                        "default-src 'self'; " +
                                                "script-src 'self' https://code.jquery.com; " +
                                                "style-src 'self' 'unsafe-inline' https://fonts.googleapis.com https://cdn.jsdelivr.net https://code.jquery.com; " +
                                                "font-src 'self' https://fonts.gstatic.com https://cdn.jsdelivr.net; " +
                                                "img-src 'self' data:; " +
                                                "connect-src 'self'; " +
                                                "object-src 'none'; " +
                                                "base-uri 'self'; " +
                                                "form-action 'self';"
                                )
                        )
                )

                .csrf(csrf -> csrf.ignoringRequestMatchers("/h2/**", "/edit-profile", "redirect-user-profile"))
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
                        // Add failure handler here
                        .failureHandler((request, response, exception) -> {
                            String email = request.getParameter("email");
                            request.getSession().setAttribute("email", email);  // Store the email in the session
                            request.getSession().setAttribute("SPRING_SECURITY_LAST_EXCEPTION", exception);  // Store the exception
                            response.sendRedirect("/login?error=true");  // Redirect to login page with error
                        })
                )
                // Define logging out, a POST "/logout" endpoint now exists under the hood, redirect to "/index", invalidate
                //session and remove cookie
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/index")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                )
                .exceptionHandling(exception -> exception.accessDeniedPage("/index"));
        return http.build();
    }
}