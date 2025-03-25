package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.TempUser;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.validator.UserValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Custom Authentication Provider for handling authentication using a custom
 * user profile object. This overrides Spring Security's default authentication mechanism
 * This class implements {@link AuthenticationProvider} to authenticate users based on
 * their email and password, leveraging {@link UserProfile}, {@link UserService}, and {@link PasswordEncoder}.
 */
@Component
public class CustomAuthenticationProvider implements AuthenticationProvider {
    /**
     * Autowired UserService for fetching user details.
     */
    @Autowired
    private UserService userService;
    /**
     * Autowired UserValidator for handling user field validation checks
     */
    @Autowired
    private UserValidator userValidator;
    /**
     * Autowired PasswordEncoder to verify hashed password during verification .
     */
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private TempUserService tempUserService;

    /**
     * Default Constructor
     **/
    public CustomAuthenticationProvider() {
        super();
    }

    /**
     * Custom authentication implementation
     * This method is automatically called by Spring Security when a user
     * trys to log in (POST/login)
     *
     * @param authentication An implementation object that must have non-empty email (name) and password (credentials)
     * @return A new {@link UsernamePasswordAuthenticationToken} if email and password are valid with users authorities
     * @throws BadCredentialsException if authentication fails due to incorrect credentials.
     */
    @Override
    public Authentication authenticate(Authentication authentication) {
        // Retrieve the email and the hashed password form authentication
        // object and convert them to a string
        String email = String.valueOf(authentication.getName());
        String password = String.valueOf(authentication.getCredentials());
        // Validates email
        if (email == null || email.isEmpty() || !this.userValidator.isValidEmail(email)) {
            throw new BadCredentialsException("Email address must be in the " +
                    "form ‘jane@doe.nz'");
        }
        //Check if the password is empty
        if (password == null || password.isEmpty()) {
            throw new BadCredentialsException("The email address is unknown, " +
                    "or the password is invalid");
        }
        //Retrieve the user profile from the database using the email
        Optional<UserProfile> u = this.userService.getUserByEmail(email);
        TempUser tempUser = this.tempUserService.getTempUserByEmail(email);
        // Check to see if the user has fully registered
        if (tempUser != null) {
            throw new BadCredentialsException("User not registered, please try again");
        }
        // Check if user exists
        if (u.isEmpty()) {
            throw new BadCredentialsException("The email address is unknown, or the password is invalid");
        }
        // If not empty we will get the user profile
        UserProfile user = u.get();
        //Validate password
        if (!this.passwordEncoder.matches(password, user.getPassword())) {
            throw new BadCredentialsException("The email address is unknown, or the password is invalid");
        }
        //Return authenticated token with user authorities
        return new UsernamePasswordAuthenticationToken(user.getEmail(), null, user.getAuthorities());
    }

    /**
     * This method checks if the provider used supports the authentication type,
     * makes sure Customer provider only handles
     * UsernamePasswordAuthenticationToken authentication request
     * It is used before calling authenticate()
     *
     * @param authentication class to authenticate the userprofile email and the
     *                       password
     * @return boolean true if the provider support the given authentication
     */
    @Override
    public boolean supports(Class<?> authentication) {
        return authentication.equals(UsernamePasswordAuthenticationToken.class);
    }
}