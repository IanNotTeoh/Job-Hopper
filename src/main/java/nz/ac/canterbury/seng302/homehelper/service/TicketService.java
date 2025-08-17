package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/**
 * Service class to handle ticket distribution for users
 */
@Service
public class TicketService {
    private static final int DAILY_TICKETS = 2;
    private final UserRepository userRepository;

    public TicketService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Gives user daily tickets if they haven't already claimed them for the current day
     * @param userId of user to give tickets to
     * @return True if daily tickets were given on method call
     */
    @Transactional
    public boolean giveDailyTicketsIfNotClaimed(long userId) {
        var today = LocalDate.now();
        int rows = userRepository.awardDailyTicketsIfNotClaimed(userId, today, DAILY_TICKETS);
        return rows == 1;
    }
}