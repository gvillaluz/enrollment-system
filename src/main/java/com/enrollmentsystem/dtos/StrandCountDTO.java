package com.enrollmentsystem.dtos;

// One strand's students in the previous and the active school year.
public class StrandCountDTO {
    private final String track;
    private final String strand;
    private final int previousEnrolled;
    private final int enrolled;
    private final int previousDropped;
    private final int dropped;

    public StrandCountDTO(String track, String strand, int previousEnrolled, int enrolled, int previousDropped, int dropped) {
        this.track = track;
        this.strand = strand;
        this.previousEnrolled = previousEnrolled;
        this.enrolled = enrolled;
        this.previousDropped = previousDropped;
        this.dropped = dropped;
    }

    public String getTrack() { return track; }
    public String getStrand() { return strand; }
    public int getPreviousEnrolled() { return previousEnrolled; }
    public int getEnrolled() { return enrolled; }
    public int getPreviousDropped() { return previousDropped; }
    public int getDropped() { return dropped; }
}
