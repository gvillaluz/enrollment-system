package com.enrollmentsystem.viewmodels.core;

import java.util.List;

// A track's heading (its total) and the strands under it.
public class TrackBarsViewModel {
    private final StrandBarViewModel total;
    private final List<StrandBarViewModel> strands;

    public TrackBarsViewModel(StrandBarViewModel total, List<StrandBarViewModel> strands) {
        this.total = total;
        this.strands = strands;
    }

    public StrandBarViewModel getTotal() { return total; }
    public List<StrandBarViewModel> getStrands() { return strands; }
}
