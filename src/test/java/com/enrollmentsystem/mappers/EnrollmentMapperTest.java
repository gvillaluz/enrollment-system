package com.enrollmentsystem.mappers;

import com.enrollmentsystem.dtos.EnrollmentFormDTO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class EnrollmentMapperTest {

    @Test
    void anEditWithNoSectionKeepsTheSectionEmpty() {
        EnrollmentFormDTO dto = new EnrollmentFormDTO();
        dto.setSectionId(0); // what the popup sends when no section is chosen

        assertNull(EnrollmentMapper.toExistingModel(dto).getSectionId());
    }

    @Test
    void anEditKeepsTheChosenSection() {
        EnrollmentFormDTO dto = new EnrollmentFormDTO();
        dto.setSectionId(7);

        assertEquals(7, EnrollmentMapper.toExistingModel(dto).getSectionId());
    }
}
