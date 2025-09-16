package nz.ac.canterbury.seng302.homehelper.h2repo;

import nz.ac.canterbury.seng302.homehelper.h2entity.CarrotGame;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface CarrotGameRepository extends JpaRepository<CarrotGame, UUID> {
}
