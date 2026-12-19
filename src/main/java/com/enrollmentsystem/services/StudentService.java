package com.enrollmentsystem.services;

import com.enrollmentsystem.dtos.StudentRecordDTO;
import com.enrollmentsystem.enums.AuditAction;
import com.enrollmentsystem.enums.AuditModule;
import com.enrollmentsystem.mappers.AuditLogBuilder;
import com.enrollmentsystem.models.SchoolYear;
import com.enrollmentsystem.models.UserSession;
import com.enrollmentsystem.repositories.AuditRepository;
import com.enrollmentsystem.repositories.SchoolYearRepository;
import com.enrollmentsystem.repositories.StudentRepository;
import com.enrollmentsystem.utils.DatabaseConnection;
import com.enrollmentsystem.utils.ExcelHelper;
import com.enrollmentsystem.utils.filters.StudentFilter;

import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class StudentService {
    public record RecordsPage(int schoolYearId, String schoolYear, int totalRows, List<StudentRecordDTO> records) {}

    private final StudentRepository _repo;
    private final SchoolYearRepository _syRepo;
    private final AuditRepository _auditRepo;

    public StudentService(StudentRepository repository, SchoolYearRepository syRepo, AuditRepository auditRepo) {
        _repo = repository;
        _syRepo = syRepo;
        _auditRepo = auditRepo;
    }

    public CompletableFuture<RecordsPage> loadRecords(StudentFilter filter) {
        if (UserSession.getInstance() == null)
            return CompletableFuture.failedFuture(
                    new IllegalArgumentException("Unauthorized access. Please log in.")
            );

        return CompletableFuture.supplyAsync(() -> {
            try (Connection conn = DatabaseConnection.getConnection()) {
                Integer schoolYearId = _syRepo.getActiveSchoolYearId(conn);
                if (schoolYearId == null) {
                    throw new IllegalArgumentException("Failed to get active school year.");
                }

                SchoolYear schoolYear = _syRepo.getSchoolYearById(conn, schoolYearId);
                if (schoolYear == null) {
                    throw new IllegalArgumentException("Failed to get active school year.");
                }

                String yearLabel = "S.Y. " + schoolYear.getStartYear() + "-" + schoolYear.getEndYear();
                int totalRows = _repo.countRecords(conn, filter, schoolYearId);
                List<StudentRecordDTO> records = _repo.getLatestStudentRecords(conn, filter, schoolYearId);
                return new RecordsPage(schoolYearId, yearLabel, totalRows, records);
            } catch (SQLException e) {
                throw new IllegalStateException("Failed to load records.", e);
            }
        });
    }

    public CompletableFuture<Void> exportRecords(StudentFilter filter, File file, RecordsPage page, String summaryText) {
        UserSession session = UserSession.getInstance();
        if (session == null)
            return CompletableFuture.failedFuture(
                    new IllegalArgumentException("Unauthorized access. Please log in.")
            );

        int userId = session.getUser().getUserId();
        return CompletableFuture.runAsync(() -> {
            try (Connection conn = DatabaseConnection.getConnection()) {
                List<StudentRecordDTO> records = _repo.getAllStudentRecords(conn, filter, page.schoolYearId());
                if (records.isEmpty()) {
                    throw new IllegalArgumentException("No student records to export.");
                }

                ExcelHelper.generateStudentRecords(records, file, page.schoolYear(), summaryText);
                try {
                    _auditRepo.log(conn, new AuditLogBuilder()
                            .user(userId)
                            .action(AuditAction.EXPORT)
                            .module(AuditModule.STUDENT_RECORDS)
                            .target(file.getName())
                            .description("Exported student records.")
                            .build());
                } catch (SQLException e) {
                    throw new IllegalStateException(
                            "The Excel file was saved. The Audit Trail entry failed. Ask an Administrator.", e
                    );
                }
            } catch (IOException | SQLException e) {
                throw new IllegalStateException(
                        "Couldn't export student records. Try again. If it keeps failing, ask an Administrator.", e
                );
            }
        });
    }
}
