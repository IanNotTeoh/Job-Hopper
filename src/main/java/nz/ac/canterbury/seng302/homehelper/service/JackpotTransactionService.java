package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.Jackpot;
import nz.ac.canterbury.seng302.homehelper.repository.JackpotRepository;
import org.hibernate.PessimisticLockException;
import org.hibernate.exception.LockTimeoutException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.concurrent.ThreadLocalRandom;

/**
 * This is a service class made to ensure secure read/write to the jackpot entity.
 * All functions that write to the database will check the version of the database each time.
 * <p>
 * Before each write, it fetches a snapshot of the {@link Jackpot}, it then does the changes locally
 * and attempts to save it to the database
 * <p>
 * When it saves, it checks to see if the version in the database has changed, if so, it repeats the read/write process
 */
@Service
public class JackpotTransactionService {
    private static final String JACKPOT_GLOBAL_KEY = "GLOBAL_JACKPOT";
    private static final int MAX_RETRIES = 5;
    private static final BigDecimal MAX_POINTS = new BigDecimal("1000000000");
    private final JackpotRepository jackpotRepository;

    @Autowired
    public JackpotTransactionService(JackpotRepository jackpotRepository) {
        this.jackpotRepository = jackpotRepository;
    }

    /**
     * Adds or subtract from the jackpot amount based on delta.
     * <p>
     * If there is a lock, wait for a few milliseconds, increasing the wait time per attempt
     * before trying to access the jackpot again.
     * Also checks to make sure points don't overflow or go below 0
     *
     * @param delta the value to be added to the jackpot pool
     */
    @Transactional
    public BigDecimal addToPool(BigDecimal delta) {
        int attempt = 0;
        while (true) {
            try {
                Jackpot j = jackpotRepository.findForUpdate(JACKPOT_GLOBAL_KEY).orElseThrow();

                    BigDecimal newAmount = j.getAmount().add(delta);
                    if (newAmount.compareTo(BigDecimal.ZERO) < 0) {
                        j.setAmount(BigDecimal.ZERO);
                    } else if (newAmount.compareTo(MAX_POINTS) > 0) {
                        j.setAmount(MAX_POINTS);
                    } else {
                        j.setAmount(newAmount);
                    }
                    return j.getAmount();
            } catch (PessimisticLockException | LockTimeoutException e) {
                if (++attempt > MAX_RETRIES) throw e;
                try {
                    Thread.sleep(10L * attempt + ThreadLocalRandom.current().nextInt(10));
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw e;
                }
            }
        }
    }

    /**
     * Checks to see if the jackpot entity has been created, if not, create one
     */
    @Transactional
    protected void ensureSingletonRow() {
        jackpotRepository.findBySingletonKey(JACKPOT_GLOBAL_KEY).orElseGet(() -> jackpotRepository.saveAndFlush(new Jackpot(BigDecimal.valueOf(10000L))));
    }

    /**
     * Gets the current jackpot amount, then attempts to set the jackpot to 0.
     * <p>
     * If there is a lock, wait for a few milliseconds, increasing the wait time per attempt
     * before trying to access the jackpot again.
     *
     * @return the current jackpot count
     */
    @Transactional
    public BigDecimal getJackpotCountAndResetToZero() {
        int attempt = 0;
        while (true) {
            try {
                Jackpot j = jackpotRepository.findForUpdate(JACKPOT_GLOBAL_KEY).orElseThrow();
                BigDecimal payout = j.getAmount();
                j.setAmount(BigDecimal.ZERO);
                return payout;
            } catch (PessimisticLockException | LockTimeoutException e) {
                if (++attempt > MAX_RETRIES) throw e;
                try {
                    Thread.sleep(10L * attempt + ThreadLocalRandom.current().nextInt(10));
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw e;
                }
            }
        }
    }

    /**
     * Fetches the current jackpot amount
     *
     * @return current jackpot amount
     */
    @Transactional(readOnly = true)
    public BigDecimal getCurrentJackpotAmount() {
        return jackpotRepository.findBySingletonKey(JACKPOT_GLOBAL_KEY).map(Jackpot::getAmount).orElse(BigDecimal.ZERO);
    }
}
