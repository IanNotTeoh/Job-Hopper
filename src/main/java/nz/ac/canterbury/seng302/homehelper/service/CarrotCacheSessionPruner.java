package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.CarrotGame;
import nz.ac.canterbury.seng302.homehelper.repository.CarrotGameRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;

@Service
public class CarrotCacheSessionPruner {
    private final CarrotGameRepository carrotGameRepository;

    @Autowired
    public CarrotCacheSessionPruner(CarrotGameRepository carrotGameRepository) {
        this.carrotGameRepository = carrotGameRepository;
    }

    /**
     * Checks every minute for any game sessions inactive for more than or equal to five minutes and deletes them
     */
    @Scheduled(fixedRateString = "60000")
    private void deleteInactiveCarrotGames() {
        for (CarrotGame carrotGame : carrotGameRepository.findAll()) {
            if (Duration.between(
                    carrotGame.getUpdatedAt().atZone(ZoneId.systemDefault()).toInstant(),
                    Instant.now()
            ).toMinutes() >=5) {
                carrotGameRepository.delete(carrotGame);
            }
        }
    }
}
