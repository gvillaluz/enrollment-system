package com.enrollmentsystem.controllers.shared;

import javafx.scene.control.Pagination;

// Hides a list's page buttons while there is only one page.
// Only the buttons go: most lists keep their table inside the Pagination, so it can't be hidden as a whole.
public class PageButtons {
    public static void hideOnOnePage(Pagination pagination) {
        markIfOnePage(pagination);
        pagination.pageCountProperty().addListener((obs, oldCount, newCount) -> markIfOnePage(pagination));
    }

    // "one-page" is in core/main.css
    private static void markIfOnePage(Pagination pagination) {
        pagination.getStyleClass().remove("one-page");
        if (pagination.getPageCount() == 1) {
            pagination.getStyleClass().add("one-page");
        }
    }
}
