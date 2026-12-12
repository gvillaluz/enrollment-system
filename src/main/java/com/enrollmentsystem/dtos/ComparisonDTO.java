package com.enrollmentsystem.dtos;

import java.util.List;

// The extra numbers Admins see to compare the active school year with the previous one.
public class ComparisonDTO {
    private final DashboardDTO previous;
    private final int droppedGrade11;
    private final int droppedGrade12;
    private final int previousDroppedGrade11;
    private final int previousDroppedGrade12;
    private final boolean hasSecondSemester;
    private final List<StrandCountDTO> strandCounts;

    // previous is null and strandCounts is empty when there is no previous school year.
    public ComparisonDTO(DashboardDTO previous, int droppedGrade11, int droppedGrade12, int previousDroppedGrade11, int previousDroppedGrade12, boolean hasSecondSemester, List<StrandCountDTO> strandCounts) {
        this.previous = previous;
        this.droppedGrade11 = droppedGrade11;
        this.droppedGrade12 = droppedGrade12;
        this.previousDroppedGrade11 = previousDroppedGrade11;
        this.previousDroppedGrade12 = previousDroppedGrade12;
        this.hasSecondSemester = hasSecondSemester;
        this.strandCounts = strandCounts;
    }

    public DashboardDTO getPrevious() { return previous; }
    public int getDroppedGrade11() { return droppedGrade11; }
    public int getDroppedGrade12() { return droppedGrade12; }
    public int getPreviousDroppedGrade11() { return previousDroppedGrade11; }
    public int getPreviousDroppedGrade12() { return previousDroppedGrade12; }
    public boolean hasSecondSemester() { return hasSecondSemester; }
    public List<StrandCountDTO> getStrandCounts() { return strandCounts; }
}
