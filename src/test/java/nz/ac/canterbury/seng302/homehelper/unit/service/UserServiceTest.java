package nz.ac.canterbury.seng302.homehelper.unit.service;

import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.LocationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.CustomAuthenticationProvider;
import nz.ac.canterbury.seng302.homehelper.service.LocationService;
import nz.ac.canterbury.seng302.homehelper.service.SendEmailService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.concurrent.ScheduledExecutorService;

@SpringBootTest
public class UserServiceTest {
    UserProfile validUser = new UserProfile("John", "Walker", "johnwalker@gmail.com", "johnpic", "ThisIsATest123!");
    @Autowired
    private UserService userService;
    @MockBean
    private PasswordEncoder passwordEncoder;
    @MockBean
    private UserRepository userRepository;
    @MockBean
    private CustomAuthenticationProvider authProvider;
    @MockBean
    private JavaMailSender javaMailSender;
    @MockBean
    private SendEmailService sendEmailService;
    @MockBean
    private ScheduledExecutorService scheduledExecutorService;
    @Autowired
    private LocationService locationService;
    @Autowired
    private LocationRepository locationRepository;

    @Test
    public void AddUser_ValidUser_UserAddedToRepo() {
        UserRepository userProfileRepositorySpy = Mockito.mock(UserRepository.class);
        Mockito.doAnswer(invocationOnMock -> invocationOnMock.getArgument(0)).when(userProfileRepositorySpy).save(Mockito.any(UserProfile.class));
        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

        UserService userService = new UserService(userProfileRepositorySpy, passwordEncoder, sendEmailService, scheduledExecutorService, locationRepository);
        userService.addUser(validUser);

        ArgumentCaptor<UserProfile> userProfileCaptor = ArgumentCaptor.forClass(UserProfile.class);
        Mockito.verify(userProfileRepositorySpy).save(userProfileCaptor.capture());

        UserProfile capturedUserProfile = userProfileCaptor.getValue();
        Assertions.assertNotNull(capturedUserProfile);
        Assertions.assertEquals("John", capturedUserProfile.getFirstName());
        Assertions.assertEquals("Walker", capturedUserProfile.getLastName());
        Assertions.assertEquals("johnwalker@gmail.com", capturedUserProfile.getEmail());
        Assertions.assertTrue(passwordEncoder.matches("ThisIsATest123!", capturedUserProfile.getPassword()));
        Assertions.assertEquals("johnpic", capturedUserProfile.getProfilePicFilePath());

        Assertions.assertNotNull(capturedUserProfile.getCreatedTimestamp());
        Assertions.assertEquals(LocalDateTime.now().toLocalDate(), capturedUserProfile.getCreatedTimestamp());
    }


    @Test
    public void GenerateResetCode_ValidUser_CodeAddedToUserInRepo() {
        UserRepository userProfileRepositorySpy = Mockito.mock(UserRepository.class);
        Mockito.doAnswer(invocationOnMock -> invocationOnMock.getArgument(0)).when(userProfileRepositorySpy).save(Mockito.any(UserProfile.class));
        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

        UserService userService = new UserService(userProfileRepositorySpy, passwordEncoder, sendEmailService, scheduledExecutorService, locationRepository);
        userService.addUser(validUser);

        ArgumentCaptor<UserProfile> userProfileCaptor = ArgumentCaptor.forClass(UserProfile.class);
        Mockito.verify(userProfileRepositorySpy).save(userProfileCaptor.capture());
        UserProfile capturedUserProfile = userProfileCaptor.getValue();

        userService.addResetPasswordCode(capturedUserProfile);
        Assertions.assertNotNull(capturedUserProfile.getResetPasswordCode());
    }
}
