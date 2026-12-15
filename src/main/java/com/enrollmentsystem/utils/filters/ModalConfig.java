package com.enrollmentsystem.utils.filters;

public class ModalConfig {
    private final String title;
    private final String message;
    private final String confirmText;
    private final boolean serious;
    private final Runnable onConfirm;

    public ModalConfig(String title, String message, Runnable onConfirm) {
        this(title, message, "Delete".equals(title) ? "Delete" : "Continue", "Delete".equals(title), onConfirm);
    }

    public ModalConfig(String title, String message, String confirmText, boolean serious, Runnable onConfirm) {
        this.title = title;
        this.message = message;
        this.confirmText = confirmText;
        this.serious = serious;
        this.onConfirm = onConfirm;
    }

    public String getTitle() { return title; }
    public String getMessage() { return message; }
    public String getConfirmText() { return confirmText; }
    public boolean isSerious() { return serious; }
    public Runnable getOnConfirm() { return onConfirm; }
}
