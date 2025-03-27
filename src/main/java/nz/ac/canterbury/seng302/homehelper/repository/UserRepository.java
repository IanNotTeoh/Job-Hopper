package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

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
     * Queries the database for a user based on id.
     * The firstName and lastName are then updated.
     * @param email the string email to search by
     * @param firstName the first name of the user which is available to update
     * @param lastName the last name of the user which is available to update
     * @param uid the uid of the user to update
     */
    @Transactional
    @Modifying
    @Query("UPDATE UserProfile user SET user.firstName = :firstName, user.lastName = :lastName, user.email = :email WHERE user.uid = :uid")
    void updateUserProfileById(@Param("firstName") String firstName, @Param("lastName") String lastName, @Param("email") String email, @Param("uid") Long uid);

    /**
     * Queries the database for a user based on uniqueCode.
     * @param uniqueCode the UUID to search for user
     * @return User object if found else null
     */
    @Query("SELECT user FROM UserProfile user WHERE user.uniqueCode = " +
            ":uniqueCode")
    Optional<UserProfile> findByUniqueCode(@Param("uniqueCode") UUID uniqueCode);


    @Query("SELECT user FROM UserProfile user WHERE user.resetCode = " +
            ":resetCode")
    Optional<UserProfile> findByResetCode(@Param("resetCode") UUID resetCode);


    /**
     * Sets the uniqueCode of a user to null based on the user's ID.
     * This can be used only at the moment the user code sing up is confirm.
     *
     * @param uid the ID of the user whose uniqueCode should be cleared
     */
    @Transactional
    @Modifying
    @Query("UPDATE UserProfile user SET user.uniqueCode = NULL WHERE user" +
            ".uid= :uid")
    void clearUniqueCode(@Param("uid") Long uid);


    /**
     * Sets the password of a user to the new password based on the user's ID
     *
     * @param uid e ID of the user whose password is being changed
     * @param password new password being set for the user
     */
    @Transactional
    @Modifying
    @Query("UPDATE UserProfile user SET user.password = :password WHERE user.uid = :uid")
    void updateUserPasswordById(@Param("uid") Long uid, @Param("password") String password);


}