package com.enrollmentsystem.viewmodels.core;

// One pair of sideways bars: a strand's students, or the total of a track's strands.
public class StrandBarViewModel {
    private final String name;
    private final int previous;
    private final int active;
    private final ComparisonStatViewModel change = new ComparisonStatViewModel();

    public StrandBarViewModel(String name, int previous, int active, boolean moreIsGood) {
        this.name = name;
        this.previous = previous;
        this.active = active;
        change.show(previous, active, moreIsGood);
    }

    public String getName() { return name; }
    public int getPrevious() { return previous; }
    public int getActive() { return active; }
    public ComparisonStatViewModel getChange() { return change; }
}
