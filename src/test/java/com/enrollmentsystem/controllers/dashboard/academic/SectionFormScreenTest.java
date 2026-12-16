package com.enrollmentsystem.controllers.dashboard.academic;

import com.enrollmentsystem.App;
import com.enrollmentsystem.dtos.SectionDTO;
import com.enrollmentsystem.dtos.StrandDTO;
import com.enrollmentsystem.dtos.UserDTO;
import com.enrollmentsystem.models.UserSession;
import com.enrollmentsystem.viewmodels.academic.section.SectionViewModel;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;
import org.testfx.util.WaitForAsyncUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

// Opens the real Edit Section popup. No database: the strands are handed to the form
// the way the background load hands them over once it is done.
@ExtendWith(ApplicationExtension.class)
class SectionFormScreenTest {
    private SectionFormController controller;
    private Parent popup;

    @Start
    void start(Stage stage) throws Exception {
        UserSession.login(new UserDTO());

        FXMLLoader loader = new FXMLLoader(App.class.getResource("views/dashboard/academic/SectionForm.fxml"));
        popup = loader.load();
        popup.getStylesheets().add(App.class.getResource("styles/shared/form.css").toExternalForm());
        controller = loader.getController();
        stage.setScene(new Scene(popup));
        stage.show();
    }

    @AfterEach
    void signOut() {
        UserSession.logout();
    }

    @Test
    void editSectionShowsItsStrandAndTheListOfStrands(FxRobot robot) {
        // Saved section "Maharlika" is in strand 3 (STEM)
        SectionViewModel section = new SectionViewModel(
                new SectionDTO(7, "Maharlika", 1, "2026-2027", 3, "STEM", "Room 101"));
        List<StrandDTO> strands = List.of(
                new StrandDTO(2, "ABM", "Accountancy", 1, "ACAD", false),
                new StrandDTO(3, "STEM", "Science", 1, "ACAD", false),
                new StrandDTO(5, "HUMSS", "Humanities", 1, "ACAD", false));

        robot.interact(() -> {
            controller.setOriginalSection(section);
            controller.viewModel.getStrands().setAll(strands);
        });
        WaitForAsyncUtils.waitForFxEvents();

        ComboBox<StrandDTO> dropdown = robot.lookup(".dropdown").queryComboBox();
        assertEquals(3, dropdown.getItems().size());
        StrandDTO shown = dropdown.getValue();
        assertNotNull(shown, "The section's strand should be picked");
        assertEquals("STEM", shown.getStrandCode());
    }
}
