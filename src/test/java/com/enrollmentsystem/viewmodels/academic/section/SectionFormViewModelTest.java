package com.enrollmentsystem.viewmodels.academic.section;

import com.enrollmentsystem.dtos.SectionDTO;
import com.enrollmentsystem.dtos.UserDTO;
import com.enrollmentsystem.models.UserSession;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.framework.junit5.ApplicationExtension;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Opens Edit Section for a made-up saved section and changes one field at a time. No database.
// ApplicationExtension starts JavaFX, which the form's strand load needs to report back.
@ExtendWith(ApplicationExtension.class)
class SectionFormViewModelTest {
    private SectionFormViewModel viewModel;

    @BeforeEach
    void openFormForASavedSection() {
        UserSession.login(new UserDTO());
        viewModel = new SectionFormViewModel();
        // Saved section: "Maharlika", strand 3 (STEM), "Room 101"
        viewModel.setOriginalSection(new SectionViewModel(
                new SectionDTO(7, "Maharlika", 1, "2026-2027", 3, "STEM", "Room 101")));
    }

    @AfterEach
    void signOut() {
        UserSession.logout();
    }

    @Test
    void nothingChangedMeansNoChanges() {
        assertFalse(viewModel.hasChanges());
    }

    @Test
    void aNewNameIsAChange() {
        viewModel.sectionNameProperty().set("Rizal");

        assertTrue(viewModel.hasChanges());
    }

    @Test
    void aNewRoomIsAChange() {
        viewModel.roomAssignmentProperty().set("Room 202");

        assertTrue(viewModel.hasChanges());
    }

    @Test
    void aNewStrandIsAChange() {
        viewModel.strandIdProperty().set(4);

        assertTrue(viewModel.hasChanges());
    }
}
