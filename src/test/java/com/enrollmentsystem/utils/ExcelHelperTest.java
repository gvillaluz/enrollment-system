package com.enrollmentsystem.utils;

import com.enrollmentsystem.dtos.StudentRecordDTO;
import com.enrollmentsystem.enums.Gender;
import com.enrollmentsystem.enums.Semester;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

// Writes to a temporary folder and reads the file back. No database.
class ExcelHelperTest {

    @Test
    void studentRecordsWorkbookContainsTitleSummaryHeadersAndAllRows(@TempDir Path tempDir) throws IOException {
        File output = tempDir.resolve("student-records.xlsx").toFile();

        StudentRecordDTO assigned = new StudentRecordDTO(
                1, "999900001201", "Dela Cruz", "Juan", "Santos",
                Gender.MALE, 11, Semester.FIRST,
                1, "ACAD", 1, "STEM", 10, "STEM 11-A"
        );
        StudentRecordDTO unassigned = new StudentRecordDTO(
                2, "999900001202", "Reyes", "Maria", null,
                Gender.FEMALE, 12, Semester.SECOND,
                2, "TVL", 2, "ICT", 0, null
        );

        ExcelHelper.generateStudentRecords(
                List.of(assigned, unassigned),
                output,
                "S.Y. 2026-2027",
                "Showing Grade 11 · ACAD students"
        );

        try (FileInputStream fis = new FileInputStream(output);
             Workbook workbook = new XSSFWorkbook(fis)) {
            Sheet sheet = workbook.getSheet("Student Records");
            assertNotNull(sheet);

            Row titleRow = sheet.getRow(0);
            assertNotNull(titleRow);
            assertEquals("Student Records - S.Y. 2026-2027", titleRow.getCell(0).getStringCellValue());

            Row summaryRow = sheet.getRow(1);
            assertNotNull(summaryRow);
            assertEquals("Showing Grade 11 · ACAD students", summaryRow.getCell(0).getStringCellValue());

            Row headerRow = sheet.getRow(3);
            assertNotNull(headerRow);
            assertEquals("LRN", headerRow.getCell(0).getStringCellValue());
            assertEquals("Last name", headerRow.getCell(1).getStringCellValue());
            assertEquals("First name", headerRow.getCell(2).getStringCellValue());
            assertEquals("Middle name", headerRow.getCell(3).getStringCellValue());
            assertEquals("Gender", headerRow.getCell(4).getStringCellValue());
            assertEquals("Grade", headerRow.getCell(5).getStringCellValue());
            assertEquals("Semester", headerRow.getCell(6).getStringCellValue());
            assertEquals("Track", headerRow.getCell(7).getStringCellValue());
            assertEquals("Strand", headerRow.getCell(8).getStringCellValue());
            assertEquals("Section", headerRow.getCell(9).getStringCellValue());

            Row firstDataRow = sheet.getRow(4);
            assertEquals("999900001201", firstDataRow.getCell(0).getStringCellValue());
            assertEquals("Dela Cruz", firstDataRow.getCell(1).getStringCellValue());
            assertEquals("Juan", firstDataRow.getCell(2).getStringCellValue());
            assertEquals("Santos", firstDataRow.getCell(3).getStringCellValue());
            assertEquals("Male", firstDataRow.getCell(4).getStringCellValue());
            assertEquals(11, (int) firstDataRow.getCell(5).getNumericCellValue());
            assertEquals("1st", firstDataRow.getCell(6).getStringCellValue());
            assertEquals("ACAD", firstDataRow.getCell(7).getStringCellValue());
            assertEquals("STEM", firstDataRow.getCell(8).getStringCellValue());
            assertEquals("STEM 11-A", firstDataRow.getCell(9).getStringCellValue());

            Row secondDataRow = sheet.getRow(5);
            assertEquals("999900001202", secondDataRow.getCell(0).getStringCellValue());
            assertEquals("", secondDataRow.getCell(3).getStringCellValue());
            assertEquals("Female", secondDataRow.getCell(4).getStringCellValue());
            assertEquals(12, (int) secondDataRow.getCell(5).getNumericCellValue());
            assertEquals("2nd", secondDataRow.getCell(6).getStringCellValue());
            assertEquals("Unassigned", secondDataRow.getCell(9).getStringCellValue());
        }
    }
}
