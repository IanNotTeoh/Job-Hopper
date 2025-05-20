package nz.ac.canterbury.seng302.homehelper.service;


import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import nz.ac.canterbury.seng302.homehelper.controller.PasswordController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Service
public class SendEmailService {
    Logger logger = LoggerFactory.getLogger(PasswordController.class);
    @Autowired
    private JavaMailSender javaMailSender;

    @Value("${server.servlet.contextPath:}")
    private String contextPath;

    @Value("${app.base-url}")
    private String baseUrl;

    @Value("$(spring.mail.username)")
    private String fromEmailId;

    @Value("$(spring.mail.password)")
    private String emailPassword;

    /**
     * Responsible for a plaintext email to the user.
     *
     * @param to      the email address to send to
     * @param subject the subject of the email
     * @param body    the text of the email
     * @return A completed {@link CompletableFuture} if the email is sent successfully.
     */
    @Async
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
            logger.info("Email username is {}", fromEmailId);
            logger.info("Email password is {}", emailPassword);
            logger.error("Failed to send email to {}", to, e);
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
     * @param resetCode the email address to send the link to
     */
    public String createResetPasswordMessage(UUID resetCode) {
        String resetLink = baseUrl + contextPath + "/reset-password/" + resetCode;
        return "<html><body>"
                + "<h2>Reset Password</h2>"
                + "<p>Click the link below to reset your password:</p>"
                + "<p><a href=\"" + resetLink + "\">Reset Password</a></p>"
                + "<p>If you did not request this, please ignore this email.</p>"
                + "</body></html>";
    }

    /**
     * Creates message for reset password confirmation email
     */
    public String createResetPasswordConfirmationMessage() {
        return "<html><body>"
                + "<h2>Password Reset</h2>"
                + "<p>You're password has been updated, you may now login as usual with your new password.</p>"
                + "</body></html>";
    }
}