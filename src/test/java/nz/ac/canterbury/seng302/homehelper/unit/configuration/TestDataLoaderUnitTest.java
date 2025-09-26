package nz.ac.canterbury.seng302.homehelper.unit.configuration;

import nz.ac.canterbury.seng302.homehelper.configuration.TestDataLoader;
import nz.ac.canterbury.seng302.homehelper.entity.Theme;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.PointsTransactionService;
import nz.ac.canterbury.seng302.homehelper.service.ThemeService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;

@ExtendWith(MockitoExtension.class)
class TestDataLoaderUnitTest {
    @Mock
    UserService userService;
    @Mock
    ThemeService themeService;
    @Mock
    PointsTransactionService pointsTransactionService;

    TestDataLoader testDataLoader;

    @BeforeEach
    void setup() {
        testDataLoader = new TestDataLoader(userService, themeService, pointsTransactionService);
    }

    @Test
    void TestDataLoadsOnlyWhenTold_LoadTestDataFlagIsFalse_NoDataLoaded() {
        ReflectionTestUtils.setField(testDataLoader, "loadTestData", false);

        testDataLoader.init();

        Mockito.verifyNoInteractions(themeService);
        Mockito.verifyNoInteractions(userService);
        Mockito.verifyNoInteractions(pointsTransactionService);
    }

    @Test
    void init_whenFlagTrue_createsThemesAndUsers_whereMissing() {
        ReflectionTestUtils.setField(testDataLoader, "loadTestData", true);

        Mockito.when(themeService.getThemeByName(anyString())).thenReturn(Optional.empty());

        Mockito.when(userService.getUserByEmail("testemail@gmail.com")).thenReturn(Optional.empty());
        Mockito.when(userService.getUserByEmail("homehelper942@gmail.com")).thenReturn(Optional.of(new UserProfile()));
        Mockito.when(userService.getUserByEmail("john@example.com")).thenReturn(Optional.empty());
        Mockito.when(userService.getUserByEmail("jane@example.com")).thenReturn(Optional.empty());
        Mockito.when(userService.getUserByEmail("testrecords@gmail.com")).thenReturn(Optional.of(new UserProfile()));

        testDataLoader.init();

        // Themes: saved 10 times (all missing)
        Mockito.verify(themeService, Mockito.times(10)).saveTheme(Mockito.any(Theme.class));

        Mockito.verify(pointsTransactionService, Mockito.times(3)).updateUserLevel(Mockito.any(UserProfile.class), Mockito.any(BigDecimal.class));
        Mockito.verify(userService, Mockito.times(3)).addUser(Mockito.any(UserProfile.class));

        // This here tests that the users are not added if they already exist
        Mockito.verify(userService, Mockito.never()).addUser(Mockito.argThat(u ->
                "homehelper942@gmail.com".equals(u.getEmail()) ||
                        "testrecords@gmail.com".equals(u.getEmail())
        ));
    }

    @Test
    void init_whenThemeAlreadyExists_doesNotSaveIt() {
        ReflectionTestUtils.setField(testDataLoader, "loadTestData", true);

        // Return present for a specific theme name, empty for others
        Mockito.when(themeService.getThemeByName("Carrot")).thenReturn(Optional.of(new Theme()));
        Mockito.when(themeService.getThemeByName(Mockito.argThat(themeName -> !"Carrot".equals(themeName)))).thenReturn(Optional.empty());

        testDataLoader.init();

        // Saved for 9 missing themes, NOT for "Carrot"
        Mockito.verify(themeService, Mockito.times(9)).saveTheme(any(Theme.class));
        Mockito.verify(themeService, Mockito.never()).saveTheme(Mockito.argThat(theme -> "Carrot".equals(theme.getName())));
    }
}
