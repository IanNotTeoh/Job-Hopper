package nz.ac.canterbury.seng302.homehelper.service;

import jakarta.persistence.OptimisticLockException;
import nz.ac.canterbury.seng302.homehelper.entity.Jackpot;
import nz.ac.canterbury.seng302.homehelper.repository.JackpotRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JackpotTransactionService {
    private static final String JACKPOT_GLOBAL_KEY = "GLOBAL_JACKPOT";
    private static final int MAX_RETRIES = 5;

    private final JackpotRepository jackpotRepository;

    @Autowired
    public JackpotTransactionService(JackpotRepository jackpotRepository) {
        this.jackpotRepository = jackpotRepository;
    }

    /**
     * Adds or subtract from the jackpot amount based on delta
     *
     * @param delta the value to be added to the jackpot pool
     */
    @Transactional
    public long addToPool(long delta) {
        int attempt = 0;
        while (true) {
            try {
                Jackpot jackpot = jackpotRepository.findBySingletonKey(JACKPOT_GLOBAL_KEY).orElseThrow();
                jackpot.add(delta);
                jackpotRepository.saveAndFlush(jackpot);
                return jackpot.getAmount();
            } catch (OptimisticLockException e) {
                if (++attempt >= MAX_RETRIES) throw e;
            }
        }
    }

    /**
     * Resets the jackpot amount to zero
     */
    @Transactional
    public long resetToZero() {
        int attempt = 0;
        while (true) {
            try {
                Jackpot jackpot = jackpotRepository.findBySingletonKey(JACKPOT_GLOBAL_KEY).orElseThrow();
                jackpot.setAmount(0L);
                jackpotRepository.saveAndFlush(jackpot);
                return 0L;
            } catch (OptimisticLockException e) {
                if (++attempt >= MAX_RETRIES) throw e;
            }
        }
    }

    /**
     * Checks to see if the jackpot entity has been created, if not, create one
     */
    @Transactional
    protected void ensureSingletonRow() {
        jackpotRepository.findBySingletonKey(JACKPOT_GLOBAL_KEY).orElseGet(() -> jackpotRepository.saveAndFlush(new Jackpot(10000L)));
    }

    /**
     * Fetches the current jackpot amount
     *
     * @return current jackpot amount
     */
    @Transactional(readOnly = true)
    public long getCurrentJackpotAmount() {
        return jackpotRepository.findBySingletonKey(JACKPOT_GLOBAL_KEY).map(Jackpot::getAmount).orElse(0L);
    }
}
