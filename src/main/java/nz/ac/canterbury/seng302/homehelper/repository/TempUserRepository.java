package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.TempUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface TempUserRepository extends JpaRepository<TempUser, String> {
    List<TempUser> findAll();

    /**
     * Queries the database for a user based on uniqueCode.
     *
     * @param uniqueCode the unique sign up code to search for user
     * @return User object if found else null
     */
    @Query("SELECT user FROM TempUser user WHERE user.uniqueCode = " +
            ":uniqueCode")
    Optional<TempUser> findByUniqueCode(@Param("uniqueCode") Integer uniqueCode);

    /**
     * Sets the uniqueCode of a user to null based on the user's ID.
     * This can be used only at the moment the user code sing up is confirm.
     *
     * @param uniqueCode the ID of the user whose uniqueCode should be cleared
     */
    @Transactional
    @Modifying
    @Query("DELETE FROM TempUser user WHERE user.uniqueCode = :uniqueCode")
    void deleteTempUserByUniqueCode(@Param("uniqueCode") Integer uniqueCode);

    /**
     * This gets the temp user with the location loaded. Should be used when needing to access the TempUser's location
     *
     * @param uniqueCode the UUID of the TempUser
     * @return Temp User object if found else null
     */
    @Query("SELECT u FROM TempUser u LEFT JOIN FETCH u.location WHERE u.uniqueCode = :uniqueCode")
    Optional<TempUser> findByUniqueCodeWithLocation(@Param("uniqueCode") Integer uniqueCode);

    /**
     * Queries the database for a user based on email.
     *
     * @param email the string email to search by
     * @return User object if found else null
     */
    @Query("SELECT user FROM TempUser user WHERE user.email = :email")
    Optional<TempUser> findByEmail(@Param("email") String email);
}
