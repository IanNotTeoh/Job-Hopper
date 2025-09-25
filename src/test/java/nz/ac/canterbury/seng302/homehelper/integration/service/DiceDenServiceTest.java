package nz.ac.canterbury.seng302.homehelper.integration.service;


import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.enums.HopRollGameStatus;
import nz.ac.canterbury.seng302.homehelper.record.*;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.DailyTicketService;
import nz.ac.canterbury.seng302.homehelper.service.DiceDenService;
import nz.ac.canterbury.seng302.homehelper.service.PointsService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.doReturn;


@SpringBootTest
class DiceDenServiceTest {
    @Autowired
    private PointsService pointsService;
    @Autowired
    private DailyTicketService dailyTicketService;
    @Autowired
    UserService userService;
    @Autowired
    UserRepository userRepository;
    @MockBean
    private JavaMailSender mailSender;
    @SpyBean
    DiceDenService diceDenService;

    private static final String VALID_USER_PASSWORD = "Password123!";
    private static final BigDecimal USER_POINTS = BigDecimal.valueOf(50L);


    private UserProfile createUserProfile() {
        String uniqueEmail = "grey.rat+" + java.util.UUID.randomUUID() + "@gmail.com";
        return new UserProfile("Grey rat", "Lucy", uniqueEmail, VALID_USER_PASSWORD, USER_POINTS);
    }

    private void saveUser(UserProfile user) {
        userRepository.save(user);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(user.getEmail(), user.getPassword()));
    }

    @Test
    void TestHandleValidDiceDenRequest_UserNotFound_ExpectedError() {
        long missingUserId = 9_999_999L;
        DiceDenGameRequest req = new DiceDenGameRequest(
                new BigDecimal("10"),
                missingUserId,
                50
        );
        DiceDenGameResponse resp = diceDenService.handleValidDiceDenRequest(req);
        assertTrue(resp instanceof InvalidDiceDenGameResponse);
        InvalidDiceDenGameResponse invalid = (InvalidDiceDenGameResponse) resp;
        assertNotNull(invalid.errorMessage());
    }

    @Test
    void DeductedPoints_NoWin_UserDB_NoWinnings() {
        doReturn(42).when(diceDenService).drawNumber();
        UserProfile user = createUserProfile();
        user.setPoints(new BigDecimal("10"));
        saveUser(user);
        DiceDenGameRequest req = new DiceDenGameRequest(
                new BigDecimal("4"),
                user.getUid(),
                50
        );
        DiceDenGameResponse resp = diceDenService.handleValidDiceDenRequest(req);
        assertTrue(resp instanceof ValidDiceDenResponse);
        ValidDiceDenResponse validDiceDenResponse = (ValidDiceDenResponse) resp;
        BigDecimal six = BigDecimal.valueOf(6);
        BigDecimal zero = BigDecimal.valueOf(0);
        assertEquals(six,validDiceDenResponse.userPointBalance());
        assertEquals(validDiceDenResponse.winnings(),zero);
        assertEquals(validDiceDenResponse.status(), HopRollGameStatus.LOST);

        UserProfile userDb= userService.getUserById(user.getUid()).get();
        assertEquals(userDb.getPoints() , six);
    }

    @Test
    void DeductedPoints_Win_UserDB_NoWinnings() {
        doReturn(100).when(diceDenService).drawNumber();
        UserProfile user = createUserProfile();
        user.setPoints(new BigDecimal("10"));
        saveUser(user);
        DiceDenGameRequest req = new DiceDenGameRequest(
                new BigDecimal("4"),
                user.getUid(),
                2
        );
        DiceDenGameResponse resp = diceDenService.handleValidDiceDenRequest(req);
        assertTrue(resp instanceof ValidDiceDenResponse);
        ValidDiceDenResponse validDiceDenResponse = (ValidDiceDenResponse) resp;
        assertEquals(validDiceDenResponse.status(), HopRollGameStatus.WON);
        BigDecimal six = BigDecimal.valueOf(6);
        BigDecimal win = BigDecimal.valueOf(198);
        assertEquals(six,validDiceDenResponse.userPointBalance());
        assertEquals(validDiceDenResponse.winnings(),win);
        UserProfile userDb= userService.getUserById(user.getUid()).get();
        assertEquals(userDb.getPoints() , six.add(win));
    }
}
