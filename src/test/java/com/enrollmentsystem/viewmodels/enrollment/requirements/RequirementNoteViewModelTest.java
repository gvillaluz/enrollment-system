package com.enrollmentsystem.viewmodels.enrollment.requirements;

import com.enrollmentsystem.dtos.RequirementNoteDTO;
import com.enrollmentsystem.dtos.UserDTO;
import com.enrollmentsystem.models.UserSession;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.util.WaitForAsyncUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// No database connection exists here, so every save fails.
@ExtendWith(ApplicationExtension.class)
class RequirementNoteViewModelTest {
    private final RequirementNoteViewModel viewModel = new RequirementNoteViewModel();
    private final List<String> messages = new ArrayList<>();

    @BeforeEach
    void signIn() {
        UserSession.login(new UserDTO());
        viewModel.setOnError(messages::add);
    }

    @AfterEach
    void signOut() {
        UserSession.logout();
    }

    @Test
    void aNewNoteOfOnlySpacesIsRefused() {
        viewModel.noteProperty().set("   ");

        viewModel.saveNote();
        waitForTheDatabaseWork();

        assertEquals(List.of("Type a note before saving."), messages);
        assertTrue(viewModel.getNotes().isEmpty());
    }

    // Nothing has been typed yet, so the box holds no text at all.
    @Test
    void savingWithNothingTypedIsRefused() {
        viewModel.saveNote();
        waitForTheDatabaseWork();

        assertEquals(List.of("Type a note before saving."), messages);
    }

    @Test
    void anEditedNoteOfOnlySpacesIsRefused() {
        NoteViewModel note = showOneNote(false);
        viewModel.setEditNote(note);
        viewModel.noteProperty().set("   ");

        viewModel.saveNote();
        waitForTheDatabaseWork();

        assertEquals(List.of("Type a note before saving."), messages);
        assertEquals("Bring the report card", note.noteProperty().get());
    }

    @Test
    void aNewNoteThatFailsToSaveShowsAMessageAndKeepsTheText() {
        viewModel.noteProperty().set("Needs a new copy");

        viewModel.saveNote();
        waitForTheDatabaseWork();

        assertEquals(List.of("Couldn't save the note. Try again."), messages);
        assertEquals("Needs a new copy", viewModel.noteProperty().get());
        assertTrue(viewModel.getNotes().isEmpty());
    }

    @Test
    void anEditThatFailsToSaveShowsAMessage() {
        NoteViewModel note = showOneNote(false);
        viewModel.setEditNote(note);
        viewModel.noteProperty().set("Needs a new copy");

        viewModel.saveNote();
        waitForTheDatabaseWork();

        assertEquals(List.of("Couldn't save the note. Try again."), messages);
        assertEquals("Bring the report card", note.noteProperty().get());
    }

    @Test
    void aFailedResolveShowsAMessage() {
        NoteViewModel note = showOneNote(false);

        viewModel.markAsResolved(note);
        waitForTheDatabaseWork();

        assertEquals(List.of("Couldn't resolve the note. Try again."), messages);
        assertFalse(note.resolvedProperty().get());
    }

    @Test
    void aFailedUndoShowsAMessage() {
        NoteViewModel note = showOneNote(true);

        viewModel.undoResolved(note);
        waitForTheDatabaseWork();

        assertEquals(List.of("Couldn't undo. Try again."), messages);
        assertTrue(note.resolvedProperty().get());
    }

    private NoteViewModel showOneNote(boolean resolved) {
        RequirementNoteDTO dto = new RequirementNoteDTO();
        dto.setRequirementNoteId(1);
        dto.setNote("Bring the report card");
        dto.setResolved(resolved);
        dto.setLrn("TEST-0000000001");
        dto.setDateAdded(LocalDateTime.of(1990, 6, 1, 8, 0));

        NoteViewModel note = new NoteViewModel(dto);
        viewModel.setNotes(List.of(note), "TEST-0000000001");
        return note;
    }

    // Waits for the background work, then for what it sends back to the screen.
    private void waitForTheDatabaseWork() {
        ForkJoinPool.commonPool().awaitQuiescence(5, TimeUnit.SECONDS);
        WaitForAsyncUtils.waitForFxEvents();
    }
}
