package nz.ac.canterbury.seng302.homehelper.unit.service;

import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

@Import(UserService.class)
public class UserServiceTest {
    UserProfile validUser = new UserProfile("John", "Walker", "johnwalker@gmail.com", "johnpic", "ThisIsATest123!");
    @Test
    public void AddUser_ValidUser_UserAddedToRepo() {
        UserRepository userProfileRepositorySpy = Mockito.mock(UserRepository.class);
        Mockito.doAnswer(invocationOnMock -> invocationOnMock.getArgument(0)).when(userProfileRepositorySpy).save(Mockito.any(UserProfile.class));
        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

        UserService userService = new UserService(userProfileRepositorySpy, passwordEncoder);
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
}
