package nz.ac.canterbury.seng302.homehelper.unit.service;

import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.TaskRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.SendEmailService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.annotation.DirtiesContext;

import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@EnableAsync
public class SendEmailServiceTest {

    private final String validUserPassword = "Password123!";
    private final UserProfile validUser = new UserProfile("Blah", "Test", "blah@gmail.com", validUserPassword);
    @Value("$(spring.mail.username)")
    private String email;
    @Autowired
    private SendEmailService sendEmailService;

    @MockBean
    private UserService userService;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private TaskRepository taskRepository;

    @MockBean
    private AuthenticationManager authenticationManager;

    @MockBean
    private JavaMailSender javaMailSender;

    @BeforeEach
    void resetRepository() {
        userRepository.deleteAll();
        SecurityContextHolder.clearContext();
    }

    @Test
    public void testSendEmail() {
        // Arrange
        String to = validUser.getEmail();
        String subject = "Test Subject";
        String body = "Test Body";

        // Mock the userService.addUser() to return the validUser when called
        when(userService.addUser(any(UserProfile.class))).thenReturn(validUser);

        // Mock the authenticationManager to return a successful Authentication object
        Authentication authentication = new UsernamePasswordAuthenticationToken(validUser.getEmail(), validUserPassword);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(authentication);

        // Manually set the Authentication in SecurityContextHolder
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // Act
        CompletableFuture<Void> future = sendEmailService.sendEmail(to, subject, body);
        future.join(); // Wait for async execution to complete

        // Assert
        SimpleMailMessage expectedMessage = new SimpleMailMessage();
        expectedMessage.setFrom(email);
        expectedMessage.setTo(to);
        expectedMessage.setText(body);
        expectedMessage.setSubject(subject);

        // Verify that JavaMailSender's send method was called with the correct SimpleMailMessage
        verify(javaMailSender, times(1)).send(expectedMessage);
    }

    @Test
    public void testSendHtmlEmail() throws MessagingException {
        // Arrange
        String to = validUser.getEmail();
        String subject = "HTML Test Subject";
        String body = "<h1>Test Body</h1>";

        // Mock the userService.addUser() to return the validUser when called
        when(userService.addUser(any(UserProfile.class))).thenReturn(validUser);

        // Mock the authenticationManager to return a successful Authentication object
        Authentication authentication = new UsernamePasswordAuthenticationToken(validUser.getEmail(), validUserPassword);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(authentication);

        // Manually set the Authentication in SecurityContextHolder
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // Mock JavaMailSender to return a new MimeMessage when createMimeMessage() is called
        MimeMessage mimeMessage = new MimeMessage(Session.getInstance(System.getProperties()));
        when(javaMailSender.createMimeMessage()).thenReturn(mimeMessage);

        // Act
        CompletableFuture<Void> future = sendEmailService.sendHtmlEmail(to, subject, body);
        future.join(); // Wait for async execution to complete

        // Capture the MimeMessage sent to JavaMailSender
        ArgumentCaptor<MimeMessage> argumentCaptor = ArgumentCaptor.forClass(MimeMessage.class);
        verify(javaMailSender, times(1)).send(argumentCaptor.capture());

        // Assert the details of the captured MimeMessage
        MimeMessage capturedMimeMessage = argumentCaptor.getValue();
        assertEquals(subject, capturedMimeMessage.getSubject());
        assertEquals(to, capturedMimeMessage.getRecipients(MimeMessage.RecipientType.TO)[0].toString());
    }

}
