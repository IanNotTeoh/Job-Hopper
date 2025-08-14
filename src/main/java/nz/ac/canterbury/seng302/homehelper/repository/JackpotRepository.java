package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.Jackpot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface JackpotRepository extends JpaRepository<Jackpot, Long> {

    Optional<Jackpot> findBySingletonKey(String singletonKey);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update Jackpot j set j.amount = :amount, j.updatedAt = CURRENT_TIMESTAMP where j.singletonKey = 'GLOBAL_JACKPOT'")
    int setAmount(long amount);
}