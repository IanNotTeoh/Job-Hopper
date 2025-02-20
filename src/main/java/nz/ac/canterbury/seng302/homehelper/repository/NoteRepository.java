package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.Note;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Note repository accessor using Spring's @link{CrudRepository}.
 * These (basic) methods are provided for us without the need to write our own implementations
 */
@Repository
public interface NoteRepository extends CrudRepository<Note, Long> {
    Optional<Note> findByTitle(String title);
    List<Note> findByTitleContaining(String title); //like

    List<Note>findByTitleContainingIgnoreCase(String title);



    // todo: add required functions
}
