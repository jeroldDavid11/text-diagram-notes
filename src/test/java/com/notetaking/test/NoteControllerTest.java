package com.notetaking.test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.notetaking.controller.NoteController;
import com.notetaking.model.Note;
import com.notetaking.service.NoteService;

import java.util.Collections;
import java.util.NoSuchElementException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class) // Use ExtendWith for JUnit 5
@WebMvcTest(NoteController.class) // WebMvcTest only loads controller layer
public class NoteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private NoteService noteService;

    private Note note;

    @BeforeEach
    public void setUp() {
        note = new Note();
        note.setId(1L);
        note.setTitle("Test Note");
        note.setBody("Test Body");
        
        mockMvc = MockMvcBuilders.standaloneSetup(new NoteController(noteService)).build();
    }

    @Test
    public void createNote_ShouldReturnCreatedNote() throws Exception {
        // Arrange
        when(noteService.createNote(any(Note.class))).thenReturn(note);

        // Act & Assert
        mockMvc.perform(post("/notes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{ \"title\": \"Test Note\", \"body\": \"Test Body\" }"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Test Note"))
                .andExpect(jsonPath("$.body").value("Test Body"));
    }

    @Test
    public void getAllNotes_ShouldReturnListOfNotes() throws Exception {
        // Arrange
        when(noteService.getAllNotes()).thenReturn(Collections.singletonList(note));

        // Act & Assert
        mockMvc.perform(get("/notes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Test Note"))
                .andExpect(jsonPath("$[0].body").value("Test Body"));
    }

    @Test
    public void getNoteById_ShouldReturnNote_WhenNoteExists() throws Exception {
        // Arrange
        when(noteService.getNoteById(1L)).thenReturn(note);

        // Act & Assert
        mockMvc.perform(get("/notes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Test Note"))
                .andExpect(jsonPath("$.body").value("Test Body"));
    }

    @Test
    public void getNoteById_ShouldReturnNotFound_WhenNoteDoesNotExist() throws Exception {
        // Arrange
        when(noteService.getNoteById(1L)).thenThrow(new NoSuchElementException());

        // Act & Assert
        mockMvc.perform(get("/notes/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    public void deleteNoteById_ShouldReturnNoContent_WhenNoteDeleted() throws Exception {
        // Arrange
        Mockito.doNothing().when(noteService).deleteNoteById(1L);

        // Act & Assert
        mockMvc.perform(delete("/notes/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    public void deleteNoteById_ShouldReturnNotFound_WhenNoteDoesNotExist() throws Exception {
        // Arrange
        Mockito.doThrow(new NoSuchElementException()).when(noteService).deleteNoteById(1L);

        // Act & Assert
        mockMvc.perform(delete("/notes/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    public void createNote_ShouldReturnBadRequest_WhenTitleIsBlank() throws Exception {
        // Act & Assert
        mockMvc.perform(post("/notes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{ \"title\": \"  \", \"body\": \"Body without a title\" }"))
                .andExpect(status().isBadRequest());
    }
}

