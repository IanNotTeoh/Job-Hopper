package nz.ac.canterbury.seng302.homehelper.repository;

import jakarta.transaction.Transactional;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.swing.text.html.Option;
import java.util.List;
import java.util.Optional;

/**
 * User repository accessor using Spring's @link{CrudRepository}.
 */
@Repository
public interface UserRepository extends CrudRepository<UserProfile, Long> {
    List<UserProfile> findAll();

    /**
     * Queries the database for a user based on email.
     * @param email the string email to search by
     * @return User object if found else null
     */
    @Query("SELECT user FROM UserProfile user WHERE user.email = :email")
    Optional<UserProfile> findByEmail(@Param("email") String email);

    /**
     * Queries the database for a user based on email.
     * The firstName and lastName are then updated.
     * @param email the string email to search by
     * @param firstName the first name of the user which is available to update
     * @param lastName the last name of the user which is available to update
     */
    @Transactional
    @Modifying
    @Query("UPDATE UserProfile user SET user.firstName = :firstName, user.lastName = :lastName WHERE user.email = :email")
    void updateFirstName(@Param("firstName") String firstName, @Param("lastName") String lastName, @Param("email") String email);
}