package com.enrollmentsystem.controllers.dashboard.enrollment;

import com.enrollmentsystem.dtos.EnrollmentFormDTO;
import com.enrollmentsystem.dtos.SectionDTO;
import com.enrollmentsystem.dtos.StrandDTO;
import com.enrollmentsystem.dtos.TrackDTO;
import com.enrollmentsystem.enums.Gender;
import com.enrollmentsystem.enums.Semester;
import com.enrollmentsystem.utils.StringFormatter;
import com.enrollmentsystem.utils.ModernDatePickerSkin;
import com.enrollmentsystem.utils.NotificationHelper;
import com.enrollmentsystem.utils.ViewNavigator;
import com.enrollmentsystem.viewmodels.enrollment.addstudent.EnrollmentFormViewModel;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.css.PseudoClass;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.Duration;
import javafx.util.StringConverter;
import org.controlsfx.validation.Severity;
import org.controlsfx.validation.ValidationSupport;
import org.controlsfx.validation.Validator;

public class EnrollmentFormController {
    @FXML private VBox learnerStep, academicStep, requirementStep;
    @FXML private Label titleLabel, step1, step2, step3, lrnHint;

    @FXML private TextField lrnField, lastnameField, firstnameField, middlenameField, extensionField, ageField, lastGradeLvlField, lastSyField, lastSchoolNameField, lastSchoolIdField;
    @FXML private DatePicker dateField;
    @FXML private Label semErrorLabel;

    @FXML private ComboBox<TrackDTO> trackDropdown;
    @FXML private ComboBox<StrandDTO> strandDropdown;
    @FXML private ComboBox<SectionDTO> sectionDropdown;

    @FXML private ComboBox<Gender> sexDropdown;
    @FXML private ToggleGroup semesterGroup;
    @FXML private RadioButton firstRadio, secondRadio;
    @FXML private HBox radioContainer;

    @FXML private CheckBox beefCheck, sf9Check, psaCheck, goodMoralCheck, affidavitCheck, form5Check, alsCheck;

    @FXML private Button backBtn, clearBtn, nextBtn;

    private final EnrollmentFormViewModel viewModel = new EnrollmentFormViewModel();
    private final ValidationSupport learnerValidation = new ValidationSupport();
    private final ValidationSupport academicValidation = new ValidationSupport();
    private int currentStep;

    @FXML
    public void initialize() {
        setupDropdownSelects();
        setupFieldsAndValidation();
        setupRadioButtons();
        setupCheckboxes();
        setupEditModeAutoSelect();
        showStep(1);
    }

    @FXML
    private void exitPopup(ActionEvent event) {
        Button exitBtn = (Button) event.getSource();
        ViewNavigator.exitAddPopup(exitBtn);
    }

    @FXML
    private void nextStep(ActionEvent event) {
        if (currentStep == 1) {
            learnerValidation.redecorate();
            learnerValidation.setErrorDecorationEnabled(true);

            if (!learnerValidation.isInvalid()) {
                showStep(2);
            }
        } else if (currentStep == 2) {
            academicValidation.redecorate();
            academicValidation.setErrorDecorationEnabled(true);

            boolean isSemEmpty = viewModel.getAcademicInformationVM().isSemEmpty();

            semErrorLabel.setVisible(isSemEmpty);

            if (!academicValidation.isInvalid() && !isSemEmpty) {
                showStep(3);
            }
        } else {
            Stage currentStage = (Stage) nextBtn.getScene().getWindow();
            Window mainDashboard = currentStage.getOwner();

            String successMessage = viewModel.isEditing ? "Enrollment successfully updated." : "Enrollment successfully added.";

            viewModel.saveEnrollment()
                    .thenRun(() -> {
                        Platform.runLater(() -> {
                            currentStage.close();
                            NotificationHelper.showToast(mainDashboard, successMessage, "success");
                        });
                    })
                    .exceptionally(ex -> {
                        Platform.runLater(() -> {
                            Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                            NotificationHelper.showToast(mainDashboard, cause.getMessage(), "error");
                        });
                        return null;
                    });
        }
    }

    @FXML
    private void backStep(ActionEvent event) {
        showStep(currentStep - 1);
    }

    private void showStep(int step) {
        currentStep = step;

        learnerStep.setVisible(step == 1);
        academicStep.setVisible(step == 2);
        requirementStep.setVisible(step == 3);

        PseudoClass current = PseudoClass.getPseudoClass("current");
        step1.pseudoClassStateChanged(current, step == 1);
        step2.pseudoClassStateChanged(current, step == 2);
        step3.pseudoClassStateChanged(current, step == 3);

        backBtn.setDisable(step == 1);
        nextBtn.setText(step == 3 ? "Save" : "Next");
    }

    @FXML
    private void clearStep(ActionEvent event) {
        switch (currentStep) {
            case 1:
                String lrn = lrnField.getText();
                viewModel.getLearnerInformationVM().clear();
                // On Edit the LRN is locked and can't be typed back, so it stays
                if (lrnField.isDisabled()) {
                    lrnField.setText(lrn);
                }
                learnerValidation.setErrorDecorationEnabled(false);
                sexDropdown.setPromptText("Select one");
                break;
            case 2:
                viewModel.getAcademicInformationVM().clear();

                trackDropdown.setValue(null);
                trackDropdown.getSelectionModel().clearSelection();
                trackDropdown.setPromptText("Select track");

                strandDropdown.setValue(null);
                strandDropdown.getSelectionModel().clearSelection();
                strandDropdown.setDisable(true);
                strandDropdown.setPromptText("Select strand");

                sectionDropdown.setValue(null);
                sectionDropdown.getSelectionModel().clearSelection();
                sectionDropdown.setDisable(true);
                sectionDropdown.setPromptText("Select section");

                if (semesterGroup.getSelectedToggle() != null) {
                    semesterGroup.getSelectedToggle().setSelected(false);
                }

                // The shortcut's semester is locked and can't be picked again, so it comes back
                if (viewModel.isSecondSemesterShortcut) {
                    viewModel.getAcademicInformationVM().semesterProperty().set(Semester.SECOND);
                }

                academicValidation.setErrorDecorationEnabled(false);
                break;
            default:
                viewModel.clearRequirements();
        }
    }

    public void setGradeLevel(int gradeLevel) {
        viewModel.setGradeLevel(gradeLevel);

        if (!viewModel.isEditing && !viewModel.isSecondSemesterShortcut) {
            titleLabel.setText("New student \u00B7 Grade " + gradeLevel);
        }
    }

    public void setOnSaveSuccess(Runnable onSaveSuccess) {
        viewModel.setOnSaveSuccess(onSaveSuccess);
    }

    public void updateEnrollmentData(EnrollmentFormDTO dto) {
        viewModel.setEditData(dto);

        if (dto != null) {
            titleLabel.setText(fullName(dto));
        }
    }

    private String fullName(EnrollmentFormDTO dto) {
        String name = dto.getFirstName() + " " + dto.getLastName();
        if (dto.getExtensionName() != null && !dto.getExtensionName().isBlank()) {
            name = name + " " + dto.getExtensionName();
        }
        return name;
    }

    public void fillForSecondSemester(EnrollmentFormDTO dto) {
        viewModel.setSecondSemesterData(dto);
        titleLabel.setText(fullName(dto) + " \u00B7 2nd semester");

        // Another LRN would save these details over another student, and the semester is the point of the shortcut
        lrnField.setDisable(true);
        lrnHint.setVisible(false);
        firstRadio.setDisable(true);
        secondRadio.setDisable(true);
    }

    public void applyEditMode() {
        Platform.runLater(() -> {
            lrnField.setDisable(viewModel.isEditing);
            lrnHint.setVisible(!viewModel.isEditing);
        });
    }

    private void setupFieldsAndValidation() {
        PauseTransition debounce = new PauseTransition(Duration.millis(500));

        lrnField.textProperty().addListener((obs, oldVal, newVal) -> {
            debounce.stop();

            // A form filled from an enrollment must not be replaced by the LRN lookup
            if (viewModel.isEditing || viewModel.isSecondSemesterShortcut) return;

            if (newVal != null && newVal.length() == 12) {
                debounce.setOnFinished(event -> {
                    viewModel.getStudentInfoByLRN(newVal);
                });

                debounce.playFromStart();
            }
        });

        lrnField.textProperty().bindBidirectional(viewModel.getLearnerInformationVM().lrnProperty());
        lastnameField.textProperty().bindBidirectional(viewModel.getLearnerInformationVM().lastNameProperty());
        firstnameField.textProperty().bindBidirectional(viewModel.getLearnerInformationVM().firstNameProperty());
        middlenameField.textProperty().bindBidirectional(viewModel.getLearnerInformationVM().middleNameProperty());
        extensionField.textProperty().bindBidirectional(viewModel.getLearnerInformationVM().extensionNameProperty());
        dateField.valueProperty().bindBidirectional(viewModel.getLearnerInformationVM().birthDateProperty());

        dateField.setSkin(new ModernDatePickerSkin(dateField));

        TextFormatter<Integer> ageFormatter = StringFormatter.formatStringToInteger(null);
        TextFormatter<Integer> lastGrLvlFormatter = StringFormatter.formatStringToInteger(null);
        ageField.setTextFormatter(ageFormatter);
        lastGradeLvlField.setTextFormatter(lastGrLvlFormatter);

        ageFormatter.valueProperty().bindBidirectional(viewModel.getLearnerInformationVM().ageProperty());
        lastGrLvlFormatter.valueProperty().bindBidirectional(viewModel.getAcademicInformationVM().lastGrLevelProperty());

        lastSyField.textProperty().bindBidirectional(viewModel.getAcademicInformationVM().lastSchoolYearProperty());
        lastSchoolNameField.textProperty().bindBidirectional(viewModel.getAcademicInformationVM().lastSchoolAttendedProperty());
        lastSchoolIdField.textProperty().bindBidirectional(viewModel.getAcademicInformationVM().lastSchoolIdProperty());

        learnerValidation.registerValidator(lrnField, Validator.combine(
                Validator.createEmptyValidator("This field is required."),
                Validator.createRegexValidator("LRN must be 12 digits", "\\d{12}", Severity.ERROR)
        ));
        learnerValidation.registerValidator(lastnameField, Validator.createEmptyValidator("Last name is required."));
        learnerValidation.registerValidator(firstnameField, Validator.createEmptyValidator("First name is required."));
        learnerValidation.registerValidator(dateField, Validator.createEmptyValidator("Birthdate is required."));
        learnerValidation.registerValidator(ageField, Validator.combine(
                Validator.createRegexValidator("Age must be a digit.", "\\d+", Severity.ERROR),
                Validator.createEmptyValidator("Age is required.")
        ));
        learnerValidation.registerValidator(sexDropdown, Validator.createEmptyValidator("Sex is required."));

        learnerValidation.setErrorDecorationEnabled(false);
        learnerValidation.initInitialDecoration();
    }

    private void setupDropdownSelects() {
        viewModel.loadTracksAndStrands();

        strandDropdown.setDisable(true);
        sectionDropdown.setDisable(true);

        trackDropdown.setItems(viewModel.getTracks());
        trackDropdown.setConverter(new StringConverter<TrackDTO>() {
            @Override
            public String toString(TrackDTO trackDTO) {
                return (trackDTO == null) ? "" : trackDTO.getTrackCode();
            }

            @Override
            public TrackDTO fromString(String s) {
                return null;
            }
        });

        trackDropdown.valueProperty().addListener((obs, oldTrack, newTrack) -> {
            if (newTrack != null) {
                strandDropdown.setDisable(false);
                viewModel.getAcademicInformationVM().trackIdProperty().set(newTrack.getTrackId());

                var filteredStrands = viewModel.getStrandsByTrackId(newTrack.getTrackId());
                strandDropdown.setItems(FXCollections.observableArrayList(filteredStrands));
                strandDropdown.getSelectionModel().clearSelection();
                strandDropdown.setValue(null);
                strandDropdown.setPromptText("Select strand");
            } else {
                strandDropdown.setDisable(true);
            }
        });

        viewModel.getAcademicInformationVM().trackIdProperty().addListener((obs, oldId, newId) -> {
            if (newId != null && newId.intValue() > 0 && !trackDropdown.getItems().isEmpty()) {
                trackDropdown.getItems().stream()
                        .filter(t -> t.getTrackId() == newId.intValue())
                        .findFirst()
                        .ifPresent(t -> trackDropdown.setValue(t));
            }
        });

        trackDropdown.setButtonCell(new ListCell<TrackDTO>() {
            @Override
            protected void updateItem(TrackDTO item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText("Select track");
                } else {
                    setText(item.getTrackCode());
                }
            }
        });

        strandDropdown.valueProperty().addListener((obs, oldStrand, newStrand) -> {
            if (newStrand != null) {
                sectionDropdown.setDisable(false);
                viewModel.getAcademicInformationVM().strandIdProperty().set(newStrand.getStrandId());

                var filteredSections = viewModel.getSectionsByStrandId(newStrand.getStrandId());

                if (filteredSections.isEmpty()) {
                    sectionDropdown.setDisable(true);
                }

                sectionDropdown.setItems(FXCollections.observableArrayList(filteredSections));
                sectionDropdown.getSelectionModel().clearSelection();
                sectionDropdown.setValue(null);
                sectionDropdown.setPromptText("Select section");
            }
        });

        viewModel.getAcademicInformationVM().strandIdProperty().addListener((obs, oldId, newId) -> {
            if (newId != null && newId.intValue() > 0 && !strandDropdown.getItems().isEmpty()) {
                strandDropdown.getItems().stream()
                        .filter(s -> s.getStrandId() == newId.intValue())
                        .findFirst()
                        .ifPresent(s -> strandDropdown.setValue(s));
            }
        });

        strandDropdown.setButtonCell(new ListCell<StrandDTO>() {
            @Override
            protected void updateItem(StrandDTO item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText("Select strand");
                } else {
                    setText(item.getStrandCode());
                }
            }
        });

        strandDropdown.setConverter(new StringConverter<StrandDTO>() {
            @Override
            public String toString(StrandDTO strandDTO) {
                return (strandDTO == null) ? "" : strandDTO.getStrandCode();
            }

            @Override
            public StrandDTO fromString(String s) {
                return null;
            }
        });

        viewModel.getAcademicInformationVM().sectionIdProperty().addListener((obs, oldVal, newId) -> {
            if (newId != null && newId.intValue() > 0 && !sectionDropdown.getItems().isEmpty()) {
                sectionDropdown.getItems().stream()
                        .filter(s -> s.getSectionId() == newId.intValue())
                        .findFirst()
                        .ifPresent(s -> sectionDropdown.setValue(s));
            } else if (newId.intValue() == 0) {
                // The form's section was cleared (a known LRN on Add), so clear the dropdown too.
                sectionDropdown.setValue(null);
            }
        });

        sectionDropdown.valueProperty().addListener((obs, oldSec, newSec) -> {
            // Emptying the box must also drop the section to be saved, not keep the old one
            int sectionId = (newSec == null) ? 0 : newSec.getSectionId();
            viewModel.getAcademicInformationVM().sectionIdProperty().set(sectionId);
        });

        sectionDropdown.setButtonCell(new ListCell<SectionDTO>() {
            @Override
            protected void updateItem(SectionDTO item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText("Select section");
                } else {
                    setText(item.getSectionName());
                }
            }
        });

        sectionDropdown.setConverter(new StringConverter<SectionDTO>() {
            @Override
            public String toString(SectionDTO sectionDTO) {
                return (sectionDTO == null) ? "" : sectionDTO.getSectionName();
            }

            @Override
            public SectionDTO fromString(String s) {
                return null;
            }
        });

        sexDropdown.valueProperty().bindBidirectional(viewModel.getLearnerInformationVM().sexProperty());
        sexDropdown.setItems(FXCollections.observableArrayList(Gender.values()));
        sexDropdown.setConverter(new StringConverter<Gender>() {
            @Override
            public String toString(Gender gender) {
                return (gender == null) ? "" : gender.getGender();
            }

            @Override
            public Gender fromString(String s) {
                return null;
            }
        });

        sexDropdown.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Gender gender, boolean empty) {
                super.updateItem(gender, empty);
                if (empty || gender == null) {
                    setText("Select one");
                } else {
                    setText(gender.getGender());
                }
            }
        });

        academicValidation.registerValidator(trackDropdown, Validator.createEmptyValidator("This field is required."));
        academicValidation.registerValidator(strandDropdown, Validator.createEmptyValidator("This field is required."));

        academicValidation.setErrorDecorationEnabled(false);
        academicValidation.initInitialDecoration();
    }

    private void setupRadioButtons() {
        semErrorLabel.setVisible(false);
        semesterGroup.selectedToggleProperty().addListener((obs, oldV, newV) ->  {
            if (newV != null) {
                Semester semester = newV == secondRadio ? Semester.SECOND : Semester.FIRST;
                viewModel.getAcademicInformationVM().semesterProperty().set(semester);
                academicValidation.redecorate();
            }
        });

        viewModel.getAcademicInformationVM().semesterProperty().addListener((obs, oldSem, newSem) -> {
            if (newSem == null) {
                if (semesterGroup.getSelectedToggle() != null) {
                    semesterGroup.getSelectedToggle().setSelected(false);
                }
            } else if (newSem == Semester.FIRST) {
                firstRadio.setSelected(true);
            } else if (newSem == Semester.SECOND) {
                secondRadio.setSelected(true);
            }
        });
    }

    private void setupCheckboxes() {
        bindReq(beefCheck, 1);
        bindReq(sf9Check, 2);
        bindReq(psaCheck, 3);
        bindReq(goodMoralCheck, 4);
        bindReq(affidavitCheck, 5);
        bindReq(form5Check, 6);
        bindReq(alsCheck, 7);
    }

    private void bindReq(CheckBox cb, Integer key) {
        var reqVM = viewModel.getRequirementMap().get(key);
        if (reqVM != null) {
            cb.selectedProperty().bindBidirectional(reqVM.submittedProperty());

            reqVM.submittedProperty().addListener((obs, old, newVal) -> {
                System.out.println("Requirement " + key + " changed to: " + newVal);
            });
        } else {
            System.out.println("CRITICAL: Map key " + key + " was null during binding!");
        }
    }

    private void setupEditModeAutoSelect() {
        viewModel.getTracks().addListener((javafx.collections.ListChangeListener<TrackDTO>) c -> {
            // Edit and the 2nd semester shortcut both open with saved choices to show
            boolean hasSavedChoices = viewModel.isEditing || viewModel.isSecondSemesterShortcut;

            if (hasSavedChoices && !viewModel.getTracks().isEmpty()) {
                Gender savedGender = viewModel.getLearnerInformationVM().sexProperty().get();
                if (savedGender != null) {
                    sexDropdown.setValue(savedGender);
                }

                TrackDTO savedTrack = viewModel.getTracks().stream()
                        .filter(t -> t.getTrackId() == viewModel.getAcademicInformationVM().trackIdProperty().get())
                        .findFirst()
                        .orElse(null);

                if (savedTrack != null) {
                    trackDropdown.setValue(savedTrack);

                    Platform.runLater(() -> {
                        strandDropdown.getItems().stream()
                                .filter(s -> s.getStrandId() == viewModel.getAcademicInformationVM().strandIdProperty().get())
                                .findFirst()
                                .ifPresent(strand -> {
                                    strandDropdown.setValue(strand);

                                    Platform.runLater(() -> {
                                        sectionDropdown.getItems().stream()
                                                .filter(s -> s.getSectionId() == viewModel.getAcademicInformationVM().sectionIdProperty().get())
                                                .findFirst()
                                                .ifPresent(section -> sectionDropdown.setValue(section));
                                    });
                                });
                    });
                }
            }
        });
    }
}