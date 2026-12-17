package com.enrollmentsystem.controllers.shared;

import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.function.Function;

// The group picker from DESIGN.md: "All …" first, then each group with its count.
// It only narrows the rows the screen already loaded; it never loads anything itself.
public class GroupPicker<T> {
    private final VBox box;
    private final String allLabel;
    private final ObservableList<T> rows;
    private final Function<T, String> groupOf;
    private final FilteredList<T> shownRows;

    // null means "All …" is picked
    private String pickedGroup = null;

    public GroupPicker(VBox box, String allLabel, ObservableList<T> rows, Function<T, String> groupOf) {
        this.box = box;
        this.allLabel = allLabel;
        this.rows = rows;
        this.groupOf = groupOf;
        this.shownRows = new FilteredList<>(rows);

        box.getStyleClass().add("group-picker");
        rows.addListener((ListChangeListener<T>) change -> rebuild());
        rebuild();
    }

    // The rows of the picked group, for the table
    public FilteredList<T> getShownRows() { return shownRows; }

    // The picked group's name, or the "All …" label
    public String getPickedName() {
        if (pickedGroup == null) {
            return allLabel;
        }
        return pickedGroup;
    }

    private void pick(String group) {
        pickedGroup = group;
        shownRows.setPredicate(row -> pickedGroup == null || pickedGroup.equals(groupOf.apply(row)));
        rebuild();
    }

    // Counts the rows in each group, sorted by name, and draws one row per group
    private void rebuild() {
        Map<String, Integer> counts = new TreeMap<>();
        for (T row : rows) {
            String group = groupOf.apply(row);
            counts.put(group, counts.getOrDefault(group, 0) + 1);
        }

        // After a reload the picked group may be gone, such as when it was archived
        if (pickedGroup != null && !counts.containsKey(pickedGroup)) {
            pick(null);
            return;
        }

        box.getChildren().clear();
        box.getChildren().add(pickerRow(allLabel, rows.size(), null));
        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            box.getChildren().add(pickerRow(entry.getKey(), entry.getValue(), entry.getKey()));
        }
    }

    private Button pickerRow(String name, int count, String group) {
        Label nameLabel = new Label(name);
        nameLabel.getStyleClass().add("picker-name");
        Label countLabel = new Label(String.valueOf(count));
        countLabel.getStyleClass().add("picker-count");
        Region gap = new Region();
        HBox.setHgrow(gap, Priority.ALWAYS);

        HBox content = new HBox(nameLabel, gap, countLabel);
        Button row = new Button(name, content);
        row.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        // Stretches the contents across the row so the count sits on the right; 20 is the row's left and right padding
        content.prefWidthProperty().bind(row.widthProperty().subtract(20));
        row.setAccessibleText(name + ", " + count);
        row.setMaxWidth(Double.MAX_VALUE);
        row.getStyleClass().add("picker-row");
        if (Objects.equals(group, pickedGroup)) {
            row.getStyleClass().add("picked");
        }
        row.setOnAction(event -> {
            pick(group);
            focusPickedRow();
        });
        return row;
    }

    // Picking draws new rows, so focus moves to the new picked row for keyboard users
    private void focusPickedRow() {
        for (Node child : box.getChildren()) {
            if (child.getStyleClass().contains("picked")) {
                child.requestFocus();
            }
        }
    }
}
