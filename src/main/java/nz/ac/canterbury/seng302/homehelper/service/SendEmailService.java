package nz.ac.canterbury.seng302.homehelper.service;


import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import nz.ac.canterbury.seng302.homehelper.configuration.AsyncConfig;
import nz.ac.canterbury.seng302.homehelper.controller.ForgotPasswordController;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;

@Service
public class SendEmailService {

    private final UserService userService;
    Logger logger = LoggerFactory.getLogger(ForgotPasswordController.class);
    @Autowired
    private JavaMailSender javaMailSender;
    @Autowired
    private AsyncConfig asyncConfig;

    @Autowired
    public SendEmailService(UserService userService) {
        this.userService = userService;
    }

    @Value("$(spring.mail.username)")
    private String fromEmailId;

    /**
     * Responsible for a plaintext email to the user.
     *
     * @param to      the email address to send to
     * @param subject the subject of the email
     * @param body    the text of the email
     */
    @Async("taskExecutor")
    public CompletableFuture<Void> sendEmail(String to, String subject, String body) {
        try {
            SimpleMailMessage simpleMailMessage = new SimpleMailMessage();
            simpleMailMessage.setFrom(fromEmailId);
            simpleMailMessage.setTo(to);
            simpleMailMessage.setText(body);
            simpleMailMessage.setSubject(subject);
            javaMailSender.send(simpleMailMessage);
            return CompletableFuture.completedFuture(null);
        } catch (Exception e) {
            return CompletableFuture.failedFuture(e);
        }
    }

    /**
     * Responsible for sending an html email to the user.
     *
     * @param to      the email address to send to
     * @param subject the subject of the email
     * @param body    the text of the email
     */
    @Async
    public CompletableFuture<Void> sendHtmlEmail(String to, String subject, String body) {
        try {
            MimeMessage mimeMessage = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            helper.setFrom(fromEmailId);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(body, true);

            javaMailSender.send(mimeMessage);
        } catch (MessagingException e) {
            logger.info(e.toString());
        }
        return CompletableFuture.completedFuture(null);
    }

    /**
     * Creates message content including link
     *
     * @param email the email address to send the link to
     */
    public String createMessageContent(String email) {
        Optional<UserProfile> potentialUser = userService.getUserByEmail(email);
        if (potentialUser.isPresent()) {
            UserProfile user = potentialUser.get();
            userService.addResetPasswordCode(user);

            String resetLink = "http://localhost:8080/resetPassword/" + user.getResetPasswordCode();
            String messageContent = "<html><body>"
                    + "<h2>Reset Password</h2>"
                    + "<p>Click the link below to reset your password:</p>"
                    + "<p><a href=\"" + resetLink + "\">Reset Password</a></p>"
                    + "<p>If you did not request this, please ignore this email.</p>"
                    + "</body></html>";
            return messageContent;
        }
        return null;
    }
}