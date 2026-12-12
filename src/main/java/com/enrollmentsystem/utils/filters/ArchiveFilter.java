package com.enrollmentsystem.utils.filters;

import com.enrollmentsystem.enums.EnrollmentStatus;

public class ArchiveFilter {
    private int gradeLevel;
    private int schoolYearId;
    private String searchValue;
    private EnrollmentStatus status; // null means both Dropped and Archived
    private int offset;

    public ArchiveFilter(int gradeLevel, int schoolYearId, String searchValue, EnrollmentStatus status, int offset) {
        this.gradeLevel = gradeLevel;
        this.schoolYearId = schoolYearId;
        this.searchValue = searchValue;
        this.status = status;
        this.offset = offset;
    }

    public int getGradeLevel() { return gradeLevel; }
    public void setGradeLevel(int gradeLevel) { this.gradeLevel = gradeLevel; }

    public int getSchoolYearId() { return schoolYearId; }
    public void setSchoolYearId(int schoolYearId) { this.schoolYearId = schoolYearId; }

    public String getSearchValue() { return searchValue; }
    public void setSearchValue(String searchValue) { this.searchValue = searchValue; }

    public EnrollmentStatus getStatus() { return status; }
    public void setStatus(EnrollmentStatus status) { this.status = status; }

    public int getOffset() { return offset; }
    public void setOffset(int offset) { this.offset = offset; }
}
