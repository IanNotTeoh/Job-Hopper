package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.LoginInfo;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Note repository accessor using Spring's @link{CrudRepository}.
 */
@Repository
public interface UserRepository extends CrudRepository<LoginInfo, Long> {
    Optional<LoginInfo> findById(long id);
    List<LoginInfo> findAll();

    @Query("SELECT f FROM LoginInfo f WHERE LOWER(f.email) LIKE LOWER(CONCAT('%', :email, '%'))")
    List<LoginInfo> findByNameContainingIgnoreCase(@Param("email") String email);
}
