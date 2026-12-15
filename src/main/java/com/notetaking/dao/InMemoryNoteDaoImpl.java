package com.notetaking.dao;

import org.springframework.stereotype.Repository;

import com.notetaking.model.Note;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryNoteDaoImpl implements NoteDao {

    private final Map<Long, Note> noteStorage = new java.util.concurrent.ConcurrentHashMap<>();
    private final AtomicLong counter = new AtomicLong();

    @Override
    public Note save(Note note) {
        note.setId(counter.incrementAndGet());
        noteStorage.put(note.getId(), note);
        return note;
    }

    @Override
    public List<Note> findAll() {
        return new ArrayList<>(noteStorage.values());
    }

    @Override
    public Optional<Note> findById(Long id) {
        return Optional.ofNullable(noteStorage.get(id));
    }

    @Override
    public Note update(Long id, Note note) {
        note.setId(id);
        noteStorage.put(id, note);
        return note;
    }

    @Override
    public boolean delete(Long id) {
        return noteStorage.remove(id) != null;
    }
}
