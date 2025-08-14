package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * User repository accessor using Spring's @link{CrudRepository}.
 */
@Repository
public interface UserRepository extends JpaRepository<UserProfile, Long> {
    List<UserProfile> findAll();

    /**
     * Queries the database for a user based on email.
     *
     * @param email the string email to search by
     * @return User object if found else null
     */
    @Query("SELECT user FROM UserProfile user WHERE user.email = :email")
    Optional<UserProfile> findByEmail(@Param("email") String email);

    /**
     * Queries the database for a user based on id.
     * The firstName and lastName are then updated.
     *
     * @param email     the string email to search by
     * @param firstName the first name of the user which is available to update
     * @param lastName  the last name of the user which is available to update
     * @param uid       the uid of the user to update
     */
    @Transactional
    @Modifying
    @Query("UPDATE UserProfile user SET user.firstName = :firstName, user.lastName = :lastName, user.email = :email WHERE user.uid = :uid")
    void updateUserProfileById(@Param("firstName") String firstName, @Param("lastName") String lastName, @Param("email") String email, @Param("uid") Long uid);

    @Query("SELECT user FROM UserProfile user WHERE user.resetCode = " +
            ":resetCode")
    Optional<UserProfile> findByResetCode(@Param("resetCode") UUID resetCode);

    /**
     * Sets the password of a user to the new password based on the user's ID
     *
     * @param uid      e ID of the user whose password is being changed
     * @param password new password being set for the user
     */
    @Transactional
    @Modifying
    @Query("UPDATE UserProfile user SET user.password = :password WHERE user.uid = :uid")
    void updateUserPasswordById(@Param("uid") Long uid, @Param("password") String password);

    /**
     * Checks, and updates users ticket balance on daily ticket updates.
     * Got help from ChatGPT to make it an atomic transaction, rather than 2 transactions,
     * reducing chance for race conditions
     *
     * @param userId of user to check and update
     * @param today the current day they are trying to claim tickets
     * @param tickets number of tickets to give
     * @return int row that is updated, if tickets are given
     */
    @Transactional
    @Modifying
    @Query("""
        UPDATE UserProfile u SET u.ticketBalance = u.ticketBalance + :tickets, u.lastDailyTicketDate = :today 
                WHERE u.uid = :userId AND (u.lastDailyTicketDate IS NULL OR u.lastDailyTicketDate < :today)""")
    int awardDailyTicketsIfNotClaimed(@Param("userId") Long userId,
                                      @Param("today") LocalDate today,
                                      @Param("tickets") int tickets);
}