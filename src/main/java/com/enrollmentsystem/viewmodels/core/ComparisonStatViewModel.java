package com.enrollmentsystem.viewmodels.core;

import javafx.beans.property.*;

// One number of the comparison area: the active school year's value, the previous one's and the change between them.
public class ComparisonStatViewModel {
    private final StringProperty value = new SimpleStringProperty();
    private final StringProperty from = new SimpleStringProperty();
    private final StringProperty change = new SimpleStringProperty();
    private final BooleanProperty good = new SimpleBooleanProperty();

    public StringProperty valueProperty() { return value; }
    public StringProperty fromProperty() { return from; }
    public StringProperty changeProperty() { return change; }
    public BooleanProperty goodProperty() { return good; }

    public void showValue(int active) {
        value.set(String.valueOf(active));
    }

    public void show(int previous, int active, boolean moreIsGood) {
        showValue(active);
        from.set("from " + previous);

        int difference = active - previous;
        if (moreIsGood) {
            good.set(difference >= 0);
        } else {
            good.set(difference <= 0);
        }

        // For example "+106 (+13.2%)". With a previous value of 0 there is no percent to show.
        String sign = "";
        if (difference > 0) {
            sign = "+";
        }
        String text = sign + difference;
        if (previous > 0) {
            double percent = (difference * 100.0) / previous;
            text = text + String.format(" (%s%.1f%%)", sign, percent);
        } else if (difference > 0) {
            text = text + " (new)";
        }
        change.set(text);
    }
}
