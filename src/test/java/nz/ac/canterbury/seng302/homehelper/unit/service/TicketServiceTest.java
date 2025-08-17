package nz.ac.canterbury.seng302.homehelper.unit.service;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.TicketService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TicketServiceTest {

    private UserRepository userRepository;
    private TicketService service;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        service = new TicketService(userRepository);
    }

    @Test
    void giveDailyTicketsIfNotClaimed_oneRowUpdated_returnsTrue() {
        long userId = 1L;
        when(userRepository.awardDailyTicketsIfNotClaimed(eq(userId), any(LocalDate.class), eq(2)))
                .thenReturn(1);
        assertTrue(service.giveDailyTicketsIfNotClaimed(userId));
    }

    @Test
    void giveDailyTicketsIfNotClaimed_noRowsUpdated_returnsFalse() {
        long userId = 1L;
        when(userRepository.awardDailyTicketsIfNotClaimed(eq(userId), any(LocalDate.class), eq(2)))
                .thenReturn(0);
        assertFalse(service.giveDailyTicketsIfNotClaimed(userId));
    }
}
