package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.CarrotGame;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CarrotGameRepository extends JpaRepository<CarrotGame, UUID> {
    /**
     * Returns the game session object based on the given UUID
     *
     * @param gameSessionID the game session id
     * @return the corresponding {@link CarrotGame} with the given UUID
     */
    @Query("SELECT n FROM CarrotGame n WHERE n.gameSessionID = :gameSessionId")
    Optional<CarrotGame> findCarrotGameByUUID(@Param("gameSessionId") UUID gameSessionID);
}
