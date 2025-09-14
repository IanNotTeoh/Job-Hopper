package nz.ac.canterbury.seng302.homehelper.integration.service;

import nz.ac.canterbury.seng302.homehelper.entity.Jackpot;
import nz.ac.canterbury.seng302.homehelper.repository.JackpotRepository;
import nz.ac.canterbury.seng302.homehelper.service.JackpotTransactionService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.annotation.DirtiesContext;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
public class JackpotTransactionServiceTest {
    private static final String JACKPOT_GLOBAL_KEY = "GLOBAL_JACKPOT";
    private static final BigDecimal JACKPOT_STARTING_VALUE = BigDecimal.valueOf(10000L);
    private static final BigDecimal MAX_POINTS = new BigDecimal("1000000000");
    @Autowired
    private JackpotTransactionService jackpotTransactionService;
    @Autowired
    private JackpotRepository jackpotRepository;
    @MockBean
    private JavaMailSender javaMailSender;

    @BeforeEach
    void setUp() {
        Jackpot jackpot = jackpotRepository.findBySingletonKey(JACKPOT_GLOBAL_KEY).orElseGet(() -> jackpotRepository.saveAndFlush(new Jackpot(JACKPOT_STARTING_VALUE)));
        jackpot.setAmount(JACKPOT_STARTING_VALUE);
        jackpotRepository.save(jackpot);
    }

    @Test
    void TestAddToJackpotPool_HighTraffic_TransactionWasAtomic() throws Exception {
        final int threads = 32;
        final int opsPerThread = 200;
        final long addOneToJackpotPerThread = 1L;
        final long expectedAmountAddedToJackpot = threads * opsPerThread * addOneToJackpotPerThread;

        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch ready = new CountDownLatch(threads);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threads);

        List<Throwable> failures = Collections.synchronizedList(new ArrayList<>());
        // method to simulate high traffic provided by chatgpt and modified by tester
        for (int t = 0; t < threads; t++) {
            pool.submit(() -> {
                ready.countDown();
                try {
                    start.await();
                    for (int i = 0; i < opsPerThread; i++) {
                        try {
                            jackpotTransactionService.addToPool(BigDecimal.valueOf(addOneToJackpotPerThread));
                        } catch (Throwable ex) {
                            failures.add(ex);
                        }
                    }
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    failures.add(ie);
                } finally {
                    done.countDown();
                }
            });
        }
        ready.await(5, TimeUnit.SECONDS);
        start.countDown();
        done.await(30, TimeUnit.SECONDS);
        pool.shutdownNow();

        Assertions.assertTrue(failures.isEmpty(), failures.toString());

        BigDecimal finalAmount = jackpotTransactionService.getCurrentJackpotAmount();
        Assertions.assertEquals(0, BigDecimal.valueOf(expectedAmountAddedToJackpot).add(JACKPOT_STARTING_VALUE).compareTo(finalAmount));
    }

    @Test
    void TestResetJackpotPool_NoTraffic_JackpotResetToZero() throws Exception {
        Assertions.assertEquals(0, JACKPOT_STARTING_VALUE.compareTo(jackpotTransactionService.getJackpotCountAndResetToZero()));
        Assertions.assertEquals(0, jackpotTransactionService.getCurrentJackpotAmount().compareTo(BigDecimal.ZERO));
    }

    @Test
    void TestJackpotOverflow_NoTraffic_JackpotSetToLongMax() throws Exception {
        Jackpot jackpot = jackpotRepository.findBySingletonKey(JACKPOT_GLOBAL_KEY).orElseThrow();
        jackpot.setAmount(MAX_POINTS.subtract(BigDecimal.valueOf(100)));
        jackpotRepository.save(jackpot);
        jackpotTransactionService.addToPool(BigDecimal.valueOf(200));
        BigDecimal finalAmount = jackpotTransactionService.getCurrentJackpotAmount();
        Assertions.assertEquals(0, finalAmount.compareTo(MAX_POINTS));
    }

    @Test
    void TestJackpotOverflow_HighTraffic_JackpotSetToLongMax() throws Exception {
        Jackpot jackpot = jackpotRepository.findBySingletonKey(JACKPOT_GLOBAL_KEY).orElseThrow();
        jackpot.setAmount(MAX_POINTS.subtract(BigDecimal.valueOf(500)));
        jackpotRepository.save(jackpot);

        final int threads = 32;
        final int opsPerThread = 200;
        final BigDecimal amountToAdd = BigDecimal.valueOf(1);

        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch ready = new CountDownLatch(threads);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threads);
        List<Throwable> failures = Collections.synchronizedList(new ArrayList<>());

        // method to simulate high traffic provided by chatgpt
        for (int t = 0; t < threads; t++) {
            pool.submit(() -> {
                ready.countDown();
                try {
                    start.await();
                    for (int i = 0; i < opsPerThread; i++) {
                        try {

                            jackpotTransactionService.addToPool(amountToAdd);
                        } catch (Throwable ex) {
                            failures.add(ex);
                        }
                    }
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    failures.add(ie);
                } finally {
                    done.countDown();
                }
            });
        }

        ready.await(5, TimeUnit.SECONDS);
        start.countDown();
        done.await(30, TimeUnit.SECONDS);
        pool.shutdownNow();
        Assertions.assertTrue(failures.isEmpty());
        BigDecimal finalAmount = jackpotTransactionService.getCurrentJackpotAmount();
        Assertions.assertEquals(0, finalAmount.compareTo(MAX_POINTS));
    }

    @Test
    void TestJackpotBelowZero_NoTraffic_JackpotSetToZero() throws Exception {
        Jackpot jackpot = jackpotRepository.findBySingletonKey(JACKPOT_GLOBAL_KEY).orElseThrow();
        jackpot.setAmount(BigDecimal.valueOf(100));
        jackpotRepository.save(jackpot);
        jackpotTransactionService.addToPool(BigDecimal.valueOf(-200));
        BigDecimal finalAmount = jackpotTransactionService.getCurrentJackpotAmount();
        Assertions.assertEquals(0, finalAmount.compareTo(BigDecimal.ZERO));
    }

    @Test
    void TestJackpotBelowZero_HighTraffic_JackpotSetToZero() throws Exception {
        Jackpot jackpot = jackpotRepository.findBySingletonKey(JACKPOT_GLOBAL_KEY).orElseThrow();
        jackpot.setAmount(BigDecimal.valueOf(5000));
        jackpotRepository.save(jackpot);

        final int threads = 32;
        final int opsPerThread = 200;
        final BigDecimal amountToSubtract = BigDecimal.valueOf(-1);

        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch ready = new CountDownLatch(threads);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threads);
        List<Throwable> failures = Collections.synchronizedList(new ArrayList<>());

        // method to simulate high traffic provided by chatgpt
        for (int t = 0; t < threads; t++) {
            pool.submit(() -> {
                ready.countDown();
                try {
                    start.await();
                    for (int i = 0; i < opsPerThread; i++) {
                        try {
                            jackpotTransactionService.addToPool(amountToSubtract);
                        } catch (Throwable ex) {
                            failures.add(ex);
                        }
                    }
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    failures.add(ie);
                } finally {
                    done.countDown();
                }
            });
        }
        ready.await(5, TimeUnit.SECONDS);
        start.countDown();
        done.await(30, TimeUnit.SECONDS);
        pool.shutdownNow();
        Assertions.assertTrue(failures.isEmpty());
        BigDecimal finalAmount = jackpotTransactionService.getCurrentJackpotAmount();
        Assertions.assertEquals(0, finalAmount.compareTo(BigDecimal.ZERO));
    }
}
