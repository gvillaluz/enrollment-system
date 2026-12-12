package com.enrollmentsystem.services;

import com.enrollmentsystem.dtos.ComparisonDTO;
import com.enrollmentsystem.dtos.DashboardDTO;
import com.enrollmentsystem.dtos.StrandCountDTO;
import com.enrollmentsystem.models.UserSession;
import com.enrollmentsystem.repositories.DashboardRepository;
import com.enrollmentsystem.repositories.SchoolYearRepository;
import com.enrollmentsystem.utils.DatabaseConnection;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class DashboardService {
    private final DashboardRepository _repo;
    private final SchoolYearRepository _syRepo;

    public DashboardService(DashboardRepository repo, SchoolYearRepository syRepo) {
        _repo = repo;
        _syRepo = syRepo;
    }

    public CompletableFuture<DashboardDTO> getDashboardData() {
        if (UserSession.getInstance() == null)
            return CompletableFuture.failedFuture(
                    new SecurityException("Unauthorized access.")
            );

        boolean isAdmin = UserSession.getInstance().isAdmin();

        return CompletableFuture.supplyAsync(() -> {
            try (Connection conn = DatabaseConnection.getConnection()) {
                var schoolYearId = _syRepo.getActiveSchoolYearId(conn);
                if (schoolYearId == null) throw new RuntimeException("Failed to get active records");

                DashboardDTO data = _repo.getData(conn, schoolYearId);
                if (isAdmin) {
                    data.setComparison(getComparison(conn, schoolYearId));
                }
                return data;
            } catch (SQLException e) {
                System.out.println(e.getMessage());
                throw new RuntimeException("Failed to load data");
            }
        });
    }

    // The active school year and its enrolled counts, without the Admin's comparison with last year
    public CompletableFuture<DashboardDTO> getEnrolledTotals() {
        if (UserSession.getInstance() == null)
            return CompletableFuture.failedFuture(
                    new SecurityException("Unauthorized access.")
            );

        return CompletableFuture.supplyAsync(() -> {
            try (Connection conn = DatabaseConnection.getConnection()) {
                var schoolYearId = _syRepo.getActiveSchoolYearId(conn);
                if (schoolYearId == null) throw new RuntimeException("Failed to get active records");

                return _repo.getData(conn, schoolYearId);
            } catch (SQLException e) {
                System.out.println(e.getMessage());
                throw new RuntimeException("Failed to load data");
            }
        });
    }

    private ComparisonDTO getComparison(Connection conn, int schoolYearId) throws SQLException {
        DashboardDTO previous = null;
        int previousDroppedGrade11 = 0;
        int previousDroppedGrade12 = 0;
        List<StrandCountDTO> strandCounts = new ArrayList<>();

        Integer previousId = _syRepo.getPreviousSchoolYearId(conn, schoolYearId);
        if (previousId != null) {
            previous = _repo.getData(conn, previousId);
            previousDroppedGrade11 = _repo.getDroppedCount(conn, previousId, 11);
            previousDroppedGrade12 = _repo.getDroppedCount(conn, previousId, 12);
            strandCounts = _repo.getStrandCounts(conn, previousId, schoolYearId);
        }

        return new ComparisonDTO(
                previous,
                _repo.getDroppedCount(conn, schoolYearId, 11),
                _repo.getDroppedCount(conn, schoolYearId, 12),
                previousDroppedGrade11,
                previousDroppedGrade12,
                _repo.hasSecondSemester(conn, schoolYearId),
                strandCounts
        );
    }
}
