package com.notetaking.test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.notetaking.dao.NoteDao;
import com.notetaking.model.Note;
import com.notetaking.service.NoteService;

import java.util.Optional;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class) // For JUnit 5
public class NoteServiceTest {

    @Mock
    private NoteDao noteDao; // Mocking the DAO

    @InjectMocks
    private NoteService noteService; // Injecting mock DAO into the service

    private Note note;

    @BeforeEach
    public void setUp() {
        note = new Note();
        note.setId(1L);
        note.setTitle("Test Note");
        note.setBody("Test Body");
    }

    @Test
    public void createNote_ShouldReturnSavedNote() {
        // Arrange: Mocking the save method
        when(noteDao.save(any(Note.class))).thenReturn(note);

        // Act: Calling the service method
        Note createdNote = noteService.createNote(note);

        // Assert: Verifying results
        assertNotNull(createdNote);
        assertEquals("Test Note", createdNote.getTitle());
        verify(noteDao, times(1)).save(note);
    }

    @Test
    public void getNoteById_ShouldReturnNote_WhenNoteExists() {
        // Arrange: Mocking the findById method
        when(noteDao.findById(1L)).thenReturn(Optional.of(note));

        // Act: Calling the service method
        Note foundNote = noteService.getNoteById(1L);

        // Assert: Verifying results
        assertNotNull(foundNote);
        assertEquals("Test Note", foundNote.getTitle());
        verify(noteDao, times(1)).findById(1L);
    }

    @Test
    public void getNoteById_ShouldThrowException_WhenNoteDoesNotExist() {
        // Arrange: Mocking empty result
        when(noteDao.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert: Expecting NoSuchElementException
        assertThrows(NoSuchElementException.class, () -> noteService.getNoteById(1L));
    }

    @Test
    public void deleteNoteById_ShouldDeleteNote_WhenNoteExists() {
        // Arrange: Mocking delete method
        when(noteDao.delete(1L)).thenReturn(true);

        // Act: Calling service method
        noteService.deleteNoteById(1L);

        // Assert: Verifying delete call
        verify(noteDao, times(1)).delete(1L);
    }
}
