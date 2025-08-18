package nz.ac.canterbury.seng302.homehelper.repository;

import jakarta.persistence.LockModeType;
import jakarta.persistence.QueryHint;
import nz.ac.canterbury.seng302.homehelper.entity.Jackpot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface JackpotRepository extends JpaRepository<Jackpot, Long> {

    Optional<Jackpot> findBySingletonKey(String singletonKey);

    /**
     * To quote the Baeldung spring documentation:
     * <p>
     * """
     * <br>
     * Any transaction that needs to acquire a lock on data and make changes to it should obtain the PESSIMISTIC_WRITE
     * lock. According to the JPA specification, holding PESSIMISTIC_WRITE lock will prevent other transactions from
     * reading, updating or deleting the data.
     * <br>
     * """
     * <p>
     * The timeout is there to essentially the number of milliseconds that we want to wait for obtaining a lock
     * until the LockTimeoutException occurs.
     * <p>
     * Use this method exclusively for updating the jackpot value.
     *
     * @param key single ton key
     * @return an Optional {@link Jackpot}
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints(@QueryHint(name = "jakarta.persistence.lock.timeout", value = "5000")) // 5 seconds
    @Query("select jackpot from Jackpot jackpot where jackpot.singletonKey = :key")
    Optional<Jackpot> findForUpdate(@Param("key") String key);
}