package nz.ac.canterbury.seng302.homehelper.service;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;

import java.time.Duration;
import java.util.UUID;

@Service
public class SendEmailService {
    @Autowired
    private JavaMailSender javaMailSender;
    @Autowired
    private TempUserService tempUserService;

    @Value("$(spring.mail.username)")
    private String fromEmailId;

    /**
     * Responsible for an email to the user.
     *
     * @param to      the email address to send to
     * @param subject the subject of the email
     * @param body    the text of the email
     */
    @Async
    public void sendEmail(String to, String subject, String body, UUID userId) {
        SimpleMailMessage simpleMailMessage = new SimpleMailMessage();
        simpleMailMessage.setFrom(fromEmailId);
        simpleMailMessage.setTo(to);
        simpleMailMessage.setText(body);
        simpleMailMessage.setSubject(subject);
        javaMailSender.send(simpleMailMessage);
        tempUserService.scheduleDeleteUser(userId, Duration.ofMinutes(10));
    }
}
