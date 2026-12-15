package com.notetaking.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.notetaking.dao.NoteDao;
import com.notetaking.model.Note;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class NoteService {

    private final NoteDao noteDao;

    @Autowired
    public NoteService(NoteDao noteDao) {
        this.noteDao = noteDao;
    }

    public Note createNote(Note note) {
        return noteDao.save(note);
    }

    public List<Note> getAllNotes() {
        return noteDao.findAll();
    }

    public Note getNoteById(Long id) throws NoSuchElementException {
        return noteDao.findById(id)
            .orElseThrow(() -> new NoSuchElementException("Note not found"));
    }

    public Note updateNote(Long id, Note note) {
        if (!noteDao.findById(id).isPresent()) {
            throw new NoSuchElementException("Note not found");
        }
        return noteDao.update(id, note);
    }

    public void deleteNoteById(Long id) {
        if (!noteDao.delete(id)) {
            throw new NoSuchElementException("Note not found");
        }
    }
}
