package nz.ac.canterbury.seng302.homehelper.service;

import jakarta.persistence.OptimisticLockException;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/**
 * Service class to give users daily tickets if they haven't claimed already for the current day
 */
@Service
public class DailyTicketService {
    private static final int BASE_DAILY_TICKET_NUM = 2;
    private static final int MAX_RETRIES = 5;
    private final UserRepository userRepository;

    public DailyTicketService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Gives user daily tickets if they haven't already claimed them for the current day
     * Number of daily tickets is minimum 2 + the level they are on (derived from num points)
     *
     * @param user profile to give tickets to
     * @return True if daily tickets were given on method call
     */
    @Transactional
    public boolean giveDailyTicketsIfNotClaimed(UserProfile user) {
        var today = LocalDate.now();
        Long userId = user.getUid();
        int dailyNumTickets = BASE_DAILY_TICKET_NUM + (user.getLevel() - 1);
        int rows = userRepository.awardDailyTicketsIfNotClaimed(userId, today, dailyNumTickets);
        return rows == 1;
    }

    /**
     * Takes in a user id and attempts to deduct a ticket from the user. If it fails due to the user being changed
     * again whilst the function is still running, retry the transaction up till 5 times
     *
     * @param userId the user id
     */
    @Transactional
    public void deductOneTicketFromUser(long userId) {
        int attempt = 0;
        while (true) {
            try {
                UserProfile user = userRepository.findById(userId).orElse(null);
                if (user != null) {
                    long currentTicketCount = user.getTicketBalance();
                    user.setTicketBalance(currentTicketCount - 1);
                    userRepository.save(user);
                }
                return;
            } catch (OptimisticLockException e) {
                if (++attempt >= MAX_RETRIES) throw e;
            }
        }
    }

    /**
     * Takes in a user id and attempts to grant a ticket to the user. If the transaction fails,
     * retry the transaction, up to 5 attempts.
     *
     * @param userId the user id
     */
    @Transactional
    public void grantOneTicketToUser(long userId) {
        int attempt = 0;
        while (true) {
            try {
                UserProfile user = userRepository.findById(userId).orElse(null);
                if (user != null) {
                    long currentTicketCount = user.getTicketBalance();
                    user.setTicketBalance(currentTicketCount + 1);
                    userRepository.save(user);
                }
                return;
            } catch (OptimisticLockException e) {
                if (++attempt >= MAX_RETRIES) throw e;
            }
        }
    }


    /**
     * Gets the user ticket balance, 0 if the user is null
     */
    public long getUserTicketBalance(long uid) {
        long ticketBalance = 0;
        UserProfile user = userRepository.findById(uid).orElse(null);
        if (user != null) {
            ticketBalance = user.getTicketBalance();
        }
        return ticketBalance;
    }
}