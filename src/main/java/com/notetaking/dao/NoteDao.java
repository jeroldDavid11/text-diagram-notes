package com.notetaking.dao;

import java.util.List;
import java.util.Optional;

import com.notetaking.model.Note;

public interface NoteDao {
    Note save(Note note);
    List<Note> findAll();
    Optional<Note> findById(Long id);
    Note update(Long id, Note note);
    boolean delete(Long id);
}
