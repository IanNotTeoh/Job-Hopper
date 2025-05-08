package nz.ac.canterbury.seng302.homehelper.repository;

import jakarta.transaction.Transactional;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {

    @Modifying
    @Transactional
    @Query("DELETE FROM Room r WHERE r.renovationRecord.renovationId = :renovationId")
    void deleteRoomsByRenovationId(@Param("renovationId") Long renovationId);

    /**
     * Gets all Rooms from renovation Id
     *
     * @return all rooms of renovation
     */
    @Query("SELECT f FROM Room f WHERE f.renovationRecord.renovationId = :renovation_id")
    Optional<List<Room>> findAllRoomsByRenovationId(@Param("renovation_id") Long renovation_id);
}