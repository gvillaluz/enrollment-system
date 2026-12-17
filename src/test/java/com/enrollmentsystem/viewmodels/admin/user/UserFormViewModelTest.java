package com.enrollmentsystem.viewmodels.admin.user;

import com.enrollmentsystem.dtos.UserDTO;
import com.enrollmentsystem.enums.Role;
import com.enrollmentsystem.enums.UserStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CompletionException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Opens Edit User for a made-up saved user and changes one field at a time. No database.
class UserFormViewModelTest {
    private UserFormViewModel viewModel;

    @BeforeEach
    void openFormForASavedUser() {
        viewModel = new UserFormViewModel();
        viewModel.setOriginalUser(new UserViewModel(
                new UserDTO(7, "Reyes", "Ana", "Cruz", "anareyes", null, Role.ENROLLMENT_STAFF, UserStatus.ACTIVE)));
    }

    @Test
    void emptyLastNameIsNamedInTheMessage() {
        viewModel.lastNameProperty().set("");

        assertEquals("Last Name is required.", messageFromSaving());
    }

    @Test
    void emptyFirstNameIsNamedInTheMessage() {
        viewModel.firstNameProperty().set("");

        assertEquals("First Name is required.", messageFromSaving());
    }

    @Test
    void nothingChangedMeansNoChanges() {
        assertFalse(viewModel.hasChanges());
    }

    @Test
    void aNewLastNameIsAChange() {
        viewModel.lastNameProperty().set("Santos");

        assertTrue(viewModel.hasChanges());
    }

    @Test
    void aNewFirstNameIsAChange() {
        viewModel.firstNameProperty().set("Maria");

        assertTrue(viewModel.hasChanges());
    }

    @Test
    void aNewMiddleNameIsAChange() {
        viewModel.middleNameProperty().set("Lopez");

        assertTrue(viewModel.hasChanges());
    }

    @Test
    void aNewUsernameIsAChange() {
        viewModel.usernameProperty().set("ana.reyes");

        assertTrue(viewModel.hasChanges());
    }

    @Test
    void aNewRoleIsAChange() {
        viewModel.roleProperty().set(Role.ADMIN);

        assertTrue(viewModel.hasChanges());
    }

    private String messageFromSaving() {
        CompletionException error = assertThrows(CompletionException.class, () -> viewModel.saveUser().join());
        return error.getCause().getMessage();
    }
}
