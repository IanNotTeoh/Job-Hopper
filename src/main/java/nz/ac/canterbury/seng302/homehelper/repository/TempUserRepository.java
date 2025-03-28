package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.TempUser;
import nz.ac.canterbury.seng302.homehelper.entity.TempUser;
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

@Repository
public interface TempUserRepository extends CrudRepository<TempUser, String> {
    List<TempUser> findAll();

    /**
     * Queries the database for a user based on uniqueCode.
     *
     * @param uniqueCode the UUID to search for user
     * @return User object if found else null
     */
    @Query("SELECT user FROM TempUser user WHERE user.uniqueCode = " +
            ":uniqueCode")
    Optional<TempUser> findByUniqueCode(@Param("uniqueCode") UUID uniqueCode);

    /**
     * Sets the uniqueCode of a user to null based on the user's ID.
     * This can be used only at the moment the user code sing up is confirm.
     *
     * @param uuid the ID of the user whose uniqueCode should be cleared
     */
    @Transactional
    @Modifying
    @Query("DELETE FROM TempUser user WHERE user.uniqueCode = :uuid")
    void deleteTempUserByUUID(@Param("uuid") UUID uuid);

    /**
     * Queries the database for a user based on email.
     *
     * @param email the string email to search by
     * @return User object if found else null
     */
    @Query("SELECT user FROM TempUser user WHERE user.email = :email")
    Optional<TempUser> findByEmail(@Param("email") String email);
}
