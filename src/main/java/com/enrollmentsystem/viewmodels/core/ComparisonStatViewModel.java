package com.enrollmentsystem.viewmodels.core;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

// One number of the comparison area: the active school year's value and the change in plain words.
public class ComparisonStatViewModel {
    private final StringProperty value = new SimpleStringProperty();
    private final StringProperty change = new SimpleStringProperty();

    public StringProperty valueProperty() { return value; }
    public StringProperty changeProperty() { return change; }

    public void showValue(int active) {
        value.set(String.valueOf(active));
    }

    // Summary strip: e.g. "106 more than S.Y. 2025-2026 (+13.2%)" or "Same as S.Y. 2025-2026".
    public void show(int previous, int active, String previousYear) {
        showValue(active);

        int difference = active - previous;
        if (difference == 0) {
            change.set("Same as " + previousYear);
            return;
        }

        String direction = "fewer";
        if (difference > 0) {
            direction = "more";
        }
        String text = Math.abs(difference) + " " + direction + " than " + previousYear;
        if (previous > 0) {
            text = text + percentText(difference, previous);
        }
        change.set(text);
    }

    // Track and strand rows: e.g. "40 more (+15.4%)", "15 fewer (-9.1%)", "5 more (new)", or "No change".
    public void showShort(int previous, int active) {
        showValue(active);

        int difference = active - previous;
        if (difference == 0) {
            change.set("No change");
            return;
        }

        String direction = "fewer";
        if (difference > 0) {
            direction = "more";
        }
        String text = Math.abs(difference) + " " + direction;
        if (previous > 0) {
            text = text + percentText(difference, previous);
        } else if (difference > 0) {
            text = text + " (new)";
        }
        change.set(text);
    }

    private String percentText(int difference, int previous) {
        double percent = (difference * 100.0) / previous;
        String sign = "";
        if (difference > 0) {
            sign = "+";
        }
        return String.format(" (%s%.1f%%)", sign, percent);
    }
}
