package com.enrollmentsystem.viewmodels.core;

import com.enrollmentsystem.dtos.ComparisonDTO;
import com.enrollmentsystem.dtos.DashboardDTO;
import com.enrollmentsystem.dtos.StrandCountDTO;
import com.enrollmentsystem.models.UserSession;
import javafx.scene.chart.XYChart;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.util.WaitForAsyncUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Feeds made-up numbers in and checks what the screen would show. No database.
// ApplicationExtension starts JavaFX, which a load needs to report back to the screen.
@ExtendWith(ApplicationExtension.class)
class DashboardViewModelTest {
    private final DashboardViewModel viewModel = new DashboardViewModel();

    // Arguments of DashboardDTO: school year, Grade 11 sections, Grade 12 sections, Grade 11, Grade 12, then boys and girls.
    // Active school year: 430 + 481 = 911 enrolled in 9 + 10 = 19 sections.
    private final DashboardDTO active = new DashboardDTO("S.Y. 2026-2027", 9, 10, 430, 481, 205, 225, 236, 245);
    // Previous school year: 410 + 395 = 805 enrolled in 8 + 9 = 17 sections.
    private final DashboardDTO previous = new DashboardDTO("S.Y. 2025-2026", 8, 9, 410, 395, 200, 210, 188, 207);

    @Test
    void changesShowTheDifferenceAndThePercent() {
        // Dropped: 12 + 7 = 19 in the active school year, 15 + 9 = 24 in the previous one.
        show(active, new ComparisonDTO(previous, 12, 7, 15, 9, true, List.of()));

        assertEquals("911", viewModel.getEnrolledStat().valueProperty().get());
        assertEquals("from 805", viewModel.getEnrolledStat().fromProperty().get());
        assertEquals("+106 (+13.2%)", viewModel.getEnrolledStat().changeProperty().get());
        assertEquals("19", viewModel.getDroppedStat().valueProperty().get());
        assertEquals("from 24", viewModel.getDroppedStat().fromProperty().get());
        assertEquals("-5 (-20.8%)", viewModel.getDroppedStat().changeProperty().get());
        assertEquals("19", viewModel.getSectionsStat().valueProperty().get());
        assertEquals("from 17", viewModel.getSectionsStat().fromProperty().get());
        assertEquals("+2 (+11.8%)", viewModel.getSectionsStat().changeProperty().get());
    }

    @Test
    void moreEnrolledAndFewerDroppedAreGood() {
        show(active, new ComparisonDTO(previous, 12, 7, 15, 9, true, List.of()));

        assertTrue(viewModel.getEnrolledStat().goodProperty().get());
        assertTrue(viewModel.getDroppedStat().goodProperty().get());
        assertTrue(viewModel.getSectionsStat().goodProperty().get());
    }

    @Test
    void fewerEnrolledAndMoreDroppedAreBad() {
        // The two school years swapped: enrolled goes from 911 to 805 and dropped from 19 to 24.
        show(previous, new ComparisonDTO(active, 15, 9, 12, 7, true, List.of()));

        assertEquals("-106 (-11.6%)", viewModel.getEnrolledStat().changeProperty().get());
        assertEquals("+5 (+26.3%)", viewModel.getDroppedStat().changeProperty().get());
        assertFalse(viewModel.getEnrolledStat().goodProperty().get());
        assertFalse(viewModel.getDroppedStat().goodProperty().get());
        assertFalse(viewModel.getSectionsStat().goodProperty().get());
    }

    @Test
    void noChangeIsGood() {
        show(active, new ComparisonDTO(active, 2, 2, 2, 2, true, List.of()));

        assertEquals("0 (0.0%)", viewModel.getEnrolledStat().changeProperty().get());
        assertTrue(viewModel.getEnrolledStat().goodProperty().get());
        assertTrue(viewModel.getDroppedStat().goodProperty().get());
    }

    @Test
    void previousValueOfZeroShowsNoPercent() {
        show(active, new ComparisonDTO(previous, 3, 2, 0, 0, true, List.of()));

        assertEquals("+5 (new)", viewModel.getDroppedStat().changeProperty().get());
        assertFalse(viewModel.getDroppedStat().goodProperty().get());
    }

    @Test
    void zeroInBothYearsShowsZero() {
        show(active, new ComparisonDTO(previous, 0, 0, 0, 0, true, List.of()));

        assertEquals("0", viewModel.getDroppedStat().changeProperty().get());
        assertTrue(viewModel.getDroppedStat().goodProperty().get());
    }

    @Test
    void dropoutRateIsDroppedOutOfEveryoneWhoStarted() {
        // 19 of 911 + 19 = 2.0%, and in the previous school year 24 of 805 + 24 = 2.9%.
        show(active, new ComparisonDTO(previous, 12, 7, 15, 9, true, List.of()));

        assertEquals("2.0%", viewModel.dropoutRateProperty().get());
        assertEquals("from 2.9%", viewModel.previousDropoutRateProperty().get());
    }

    @Test
    void dropoutRateIsZeroWhenThereAreNoStudents() {
        DashboardDTO empty = new DashboardDTO("S.Y. 2026-2027", 0, 0, 0, 0, 0, 0, 0, 0);

        show(empty, new ComparisonDTO(previous, 0, 0, 15, 9, false, List.of()));

        assertEquals("0.0%", viewModel.dropoutRateProperty().get());
    }

    @Test
    void activeYearIsLabelledWhileItHasNoSecondSemester() {
        show(active, new ComparisonDTO(previous, 12, 7, 15, 9, false, List.of()));

        assertEquals("S.Y. 2026-2027 (1st semester so far) compared with S.Y. 2025-2026",
                viewModel.comparisonSubtitleProperty().get());
    }

    @Test
    void labelGoesAwayOnceThereIsASecondSemester() {
        show(active, new ComparisonDTO(previous, 12, 7, 15, 9, true, List.of()));

        assertEquals("S.Y. 2026-2027 compared with S.Y. 2025-2026", viewModel.comparisonSubtitleProperty().get());
    }

    @Test
    void withoutAPreviousYearThisYearsNumbersStillShow() {
        show(active, new ComparisonDTO(null, 12, 7, 0, 0, false, List.of()));

        assertTrue(viewModel.comparisonShownProperty().get());
        assertFalse(viewModel.previousYearShownProperty().get());
        assertEquals("S.Y. 2026-2027 (1st semester so far)", viewModel.comparisonSubtitleProperty().get());
        assertEquals("There is no school year before S.Y. 2026-2027 in the system, so there is nothing to compare yet. "
                + "The comparison appears once the next school year starts.", viewModel.noPreviousYearTextProperty().get());
        assertEquals("911", viewModel.getEnrolledStat().valueProperty().get());
        assertEquals("19", viewModel.getDroppedStat().valueProperty().get());
        assertEquals("2.0%", viewModel.dropoutRateProperty().get());
    }

    @Test
    void chartsShowThePreviousYearBesideThisYear() {
        show(active, new ComparisonDTO(previous, 12, 7, 15, 9, true, List.of()));

        assertTrue(viewModel.previousYearShownProperty().get());
        assertEquals("S.Y. 2025-2026", viewModel.previousYearNameProperty().get());
        assertEquals("S.Y. 2026-2027", viewModel.activeYearNameProperty().get());
        assertEquals("Grade 11=410, Grade 12=395", bars(viewModel.getEnrolledSeries().get(0)));
        assertEquals("Grade 11=430, Grade 12=481", bars(viewModel.getEnrolledSeries().get(1)));
        assertEquals("Grade 11=15, Grade 12=9", bars(viewModel.getDroppedSeries().get(0)));
        assertEquals("Grade 11=12, Grade 12=7", bars(viewModel.getDroppedSeries().get(1)));
        // Boys: 200 + 188 = 388 then 205 + 236 = 441. Girls: 210 + 207 = 417 then 225 + 245 = 470.
        assertEquals("Boys=388, Girls=417 then Boys=441, Girls=470", bothYears(viewModel.getSexSeries()));
        assertEquals("Grade 11=8, Grade 12=9 then Grade 11=9, Grade 12=10", bothYears(viewModel.getSectionSeries()));
    }

    @Test
    void areaStaysHiddenWithoutComparisonNumbers() {
        viewModel.showData(active);

        assertFalse(viewModel.comparisonShownProperty().get());
    }

    @Test
    void loadingEndsWhenTheLoadFails() {
        // With nobody logged in, the service refuses the load.
        UserSession.logout();

        viewModel.loadData();
        WaitForAsyncUtils.waitForFxEvents();

        assertFalse(viewModel.loadingProperty().get());
    }

    // Arguments of StrandCountDTO: track, strand, then enrolled previous and active, dropped previous and active.
    private final List<StrandCountDTO> strandCounts = List.of(
            new StrandCountDTO("Academic", "ABM", 165, 150, 4, 7),
            new StrandCountDTO("Academic", "STEM", 260, 300, 5, 4),
            new StrandCountDTO("TVL", "ICT", 55, 75, 0, 0));

    @Test
    void strandsAreGroupedUnderTheirTrackWithTheTracksTotal() {
        show(active, new ComparisonDTO(previous, 12, 7, 15, 9, true, strandCounts));

        assertEquals("Academic 425 to 450 +25 (+5.9%) good\n"
                + "- ABM 165 to 150 -15 (-9.1%) bad\n"
                + "- STEM 260 to 300 +40 (+15.4%) good\n"
                + "TVL 55 to 75 +20 (+36.4%) good\n"
                + "- ICT 55 to 75 +20 (+36.4%) good", tracks(viewModel.getEnrolledTracks()));
    }

    @Test
    void forDroppedStudentsFewerIsGood() {
        show(active, new ComparisonDTO(previous, 12, 7, 15, 9, true, strandCounts));

        assertEquals("Academic 9 to 11 +2 (+22.2%) bad\n"
                + "- ABM 4 to 7 +3 (+75.0%) bad\n"
                + "- STEM 5 to 4 -1 (-20.0%) good\n"
                + "TVL 0 to 0 0 good\n"
                + "- ICT 0 to 0 0 good", tracks(viewModel.getDroppedTracks()));
    }

    // One line for each track, then one for each of its strands.
    private String tracks(List<TrackBarsViewModel> tracks) {
        String text = "";
        for (TrackBarsViewModel track : tracks) {
            if (!text.isEmpty()) {
                text = text + "\n";
            }
            text = text + bar(track.getTotal());
            for (StrandBarViewModel strand : track.getStrands()) {
                text = text + "\n- " + bar(strand);
            }
        }
        return text;
    }

    private String bar(StrandBarViewModel bar) {
        String verdict = "bad";
        if (bar.getChange().goodProperty().get()) {
            verdict = "good";
        }
        return bar.getName() + " " + bar.getPrevious() + " to " + bar.getActive() + " "
                + bar.getChange().changeProperty().get() + " " + verdict;
    }

    private void show(DashboardDTO activeYear, ComparisonDTO comparison) {
        activeYear.setComparison(comparison);
        viewModel.showData(activeYear);
    }

    // The previous year's bars, then this year's.
    private String bothYears(List<XYChart.Series<String, Number>> series) {
        String text = "";
        for (XYChart.Series<String, Number> year : series) {
            if (!text.isEmpty()) {
                text = text + " then ";
            }
            text = text + bars(year);
        }
        return text;
    }

    // For example "Grade 11=410, Grade 12=395"
    private String bars(XYChart.Series<String, Number> series) {
        String text = "";
        for (XYChart.Data<String, Number> bar : series.getData()) {
            if (!text.isEmpty()) {
                text = text + ", ";
            }
            text = text + bar.getXValue() + "=" + bar.getYValue();
        }
        return text;
    }
}
