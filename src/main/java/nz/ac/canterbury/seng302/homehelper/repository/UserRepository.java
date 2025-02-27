package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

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
    @Query("SELECT user FROM UserProfile user WHERE user.email LIKE (CONCAT('%', :email, '%'))")
    Optional<UserProfile> findByEmail(@Param("email") String email);
}
