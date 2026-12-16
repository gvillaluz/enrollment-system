package com.enrollmentsystem.services;

import com.enrollmentsystem.dtos.StudentRecordDTO;
import com.enrollmentsystem.enums.AuditAction;
import com.enrollmentsystem.enums.AuditModule;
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

public class StudentService extends BaseService {
    private final StudentRepository _repo;
    private final SchoolYearRepository _syRepo;

    public StudentService(StudentRepository repository, SchoolYearRepository syRepo, AuditRepository auditRepo) {
        super(auditRepo);
        _repo = repository;
        _syRepo = syRepo;
    }

    public CompletableFuture<Integer> getRecordCount(StudentFilter filter) {
        if (UserSession.getInstance() == null)
            return CompletableFuture.failedFuture(
                    new IllegalArgumentException("Unauthorized access. Please log in.")
            );

        return CompletableFuture.supplyAsync(() -> {
            try (Connection conn = DatabaseConnection.getConnection()) {
                var schoolYearId = _syRepo.getActiveSchoolYearId(conn);

                if (schoolYearId == null)
                    throw new IllegalArgumentException("Failed to get students.");

                return _repo.countRecords(conn, filter, schoolYearId);
            } catch (SQLException e) {
                System.out.println(e.getMessage());
                throw new RuntimeException("Failed to get row count.");
            }
        });
    }

    public CompletableFuture<List<StudentRecordDTO>> getLatest20Records(StudentFilter filter) {
        if (UserSession.getInstance() == null)
            return CompletableFuture.failedFuture(
                    new IllegalArgumentException("Unauthorized access. Please log in.")
            );

        return CompletableFuture.supplyAsync(() -> {
            try (Connection conn = DatabaseConnection.getConnection()) {
                var schoolYearId = _syRepo.getActiveSchoolYearId(conn);

                if (schoolYearId == null)
                    throw new IllegalArgumentException("Failed to get students.");

                return _repo.getLatestStudentRecords(conn, filter, schoolYearId);
            } catch (SQLException e) {
                System.out.println(e.getMessage());
                throw new RuntimeException("Failed to load records.");
            }
        });
    }

    public CompletableFuture<String> getActiveSchoolYear() {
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

                return "S.Y. " + schoolYear.getStartYear() + "-" + schoolYear.getEndYear();
            } catch (SQLException e) {
                System.out.println(e.getMessage());
                throw new RuntimeException("Failed to get active school year.");
            }
        });
    }

    public CompletableFuture<Boolean> exportRecords(StudentFilter filter, File file, String schoolYear, String summaryText) {
        if (UserSession.getInstance() == null)
            return CompletableFuture.failedFuture(
                    new IllegalArgumentException("Unauthorized access. Please log in.")
            );

        if (file == null)
            return CompletableFuture.failedFuture(
                    new IllegalArgumentException("No file selected.")
            );

        return CompletableFuture.supplyAsync(() -> {
            try (Connection conn = DatabaseConnection.getConnection()) {
                Integer schoolYearId = _syRepo.getActiveSchoolYearId(conn);
                if (schoolYearId == null) {
                    throw new IllegalArgumentException("No active school year found.");
                }

                List<StudentRecordDTO> records = _repo.getAllStudentRecords(conn, filter, schoolYearId);
                if (records.isEmpty()) {
                    throw new IllegalArgumentException("No student records to export.");
                }

                ExcelHelper.generateStudentRecords(records, file, schoolYear, summaryText);

                logActivity(
                        conn,
                        file.getName(),
                        AuditAction.EXPORT,
                        AuditModule.STUDENT_RECORDS,
                        "Exported student records: " + file.getName()
                );
                return true;
            } catch (IOException | SQLException e) {
                System.out.println(e.getMessage());
                throw new RuntimeException("Couldn't export student records. Try again. If it keeps failing, ask an Admin.");
            }
        });
    }
}
