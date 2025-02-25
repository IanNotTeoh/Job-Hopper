package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.User;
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
public interface UserRepository extends CrudRepository<User, Long> {
    List<User> findAll();

    /**
     * Queries the database for a user based on email.
     * @param email the string email to search by
     * @return User object if found else null
     */
    @Query("SELECT user FROM User user WHERE user.email LIKE (CONCAT('%', :email, '%'))")
    Optional<User> findByEmail(@Param("email") String email);
}
