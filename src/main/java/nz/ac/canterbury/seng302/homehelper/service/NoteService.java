package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.Note;
import nz.ac.canterbury.seng302.homehelper.repository.NoteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class NoteService {

    private final NoteRepository noteRepository;

    @Autowired
    public NoteService(NoteRepository noteRepository) {
        this.noteRepository = noteRepository;
    }

    public List<Note> getNotes(){
        List<Note> notes = new ArrayList<>();
        for (Note note : noteRepository.findAll()) {
            notes.add(note);
        }
        return notes;
    }

    public Note createNote(Note note) throws IllegalArgumentException {
        List<String> errors = new ArrayList<>();

        if (note.getTitle() == null || note.getTitle().trim().isEmpty() ) {
            errors.add("Please provide a valid title.");
        }
        if (note.getId() == null|| note.getId()==0L) {
            errors.add("Please provide a valid id.");
        }
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(String.join(" ", errors));
        }


        return noteRepository.save(note);
    }

}
