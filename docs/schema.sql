-- Table structure of the local enrollment_db (no rows, no stored procedures).
-- Refresh after each table change, from Git Bash in the project folder:
--   /c/xampp/mysql/bin/mysqldump.exe -u <user> -p --no-data --skip-comments --skip-add-drop-table --skip-triggers enrollment_db | sed 's/ AUTO_INCREMENT=[0-9]*//' > docs/schema.sql
-- then put these four lines back on top.

/*M!999999\- enable the sandbox mode */ 

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `academic_information` (
  `academic_information_id` int(11) NOT NULL AUTO_INCREMENT,
  `student_lrn` varchar(50) NOT NULL,
  `last_gr_lvl` int(11) DEFAULT NULL,
  `last_schl_yr` varchar(50) DEFAULT NULL,
  `last_schl_name` varchar(255) DEFAULT NULL,
  `last_schl_id` varchar(50) DEFAULT NULL,
  PRIMARY KEY (`academic_information_id`),
  KEY `student_lrn` (`student_lrn`),
  CONSTRAINT `academic_information_ibfk_1` FOREIGN KEY (`student_lrn`) REFERENCES `student` (`student_lrn`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `audit_log` (
  `log_id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` int(11) NOT NULL,
  `action_type` varchar(255) NOT NULL,
  `module_affected` varchar(255) NOT NULL,
  `target_key` varchar(255) NOT NULL,
  `description` varchar(255) NOT NULL,
  `timestamp` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`log_id`),
  KEY `user_id` (`user_id`),
  CONSTRAINT `audit_log_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `enrollments` (
  `enrollment_id` int(11) NOT NULL AUTO_INCREMENT,
  `student_lrn` varchar(50) NOT NULL,
  `section_id` int(11) DEFAULT NULL,
  `sem_term` varchar(10) NOT NULL,
  `shs_track_id` int(11) NOT NULL,
  `shs_strand_id` int(11) NOT NULL,
  `school_year_id` int(11) NOT NULL,
  `grade_level` int(11) NOT NULL,
  `enrollment_status` varchar(255) NOT NULL,
  `date_enrolled` date NOT NULL,
  `user_id` int(11) NOT NULL,
  PRIMARY KEY (`enrollment_id`),
  KEY `school_year_id` (`school_year_id`),
  KEY `section_id` (`section_id`),
  KEY `user_id` (`user_id`),
  KEY `student_lrn` (`student_lrn`),
  KEY `shs_track_id` (`shs_track_id`),
  KEY `shs_strand_id` (`shs_strand_id`),
  CONSTRAINT `enrollments_ibfk_1` FOREIGN KEY (`school_year_id`) REFERENCES `school_year` (`school_year_id`),
  CONSTRAINT `enrollments_ibfk_2` FOREIGN KEY (`section_id`) REFERENCES `sections` (`section_id`),
  CONSTRAINT `enrollments_ibfk_3` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `enrollments_ibfk_4` FOREIGN KEY (`student_lrn`) REFERENCES `student` (`student_lrn`),
  CONSTRAINT `enrollments_ibfk_5` FOREIGN KEY (`shs_track_id`) REFERENCES `shs_track` (`shs_track_id`),
  CONSTRAINT `enrollments_ibfk_6` FOREIGN KEY (`shs_strand_id`) REFERENCES `shs_strand` (`shs_strand_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `requirement_notes` (
  `requirement_note_id` int(11) NOT NULL AUTO_INCREMENT,
  `note` varchar(255) NOT NULL,
  `is_resolved` tinyint(1) NOT NULL,
  `student_lrn` varchar(255) NOT NULL,
  `user_id` int(11) NOT NULL,
  `date_added` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  PRIMARY KEY (`requirement_note_id`),
  KEY `student_lrn` (`student_lrn`),
  KEY `user_id` (`user_id`),
  CONSTRAINT `requirement_notes_ibfk_1` FOREIGN KEY (`student_lrn`) REFERENCES `student` (`student_lrn`),
  CONSTRAINT `requirement_notes_ibfk_2` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `requirement_reference` (
  `requirement_ref_id` int(11) NOT NULL AUTO_INCREMENT,
  `requirement_name` varchar(255) NOT NULL,
  `is_mandatory` tinyint(1) NOT NULL,
  PRIMARY KEY (`requirement_ref_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `school_year` (
  `school_year_id` int(11) NOT NULL AUTO_INCREMENT,
  `start_year` int(50) NOT NULL,
  `end_year` int(50) NOT NULL,
  `status` varchar(100) NOT NULL,
  PRIMARY KEY (`school_year_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `sections` (
  `section_id` int(11) NOT NULL AUTO_INCREMENT,
  `name` varchar(255) NOT NULL,
  `school_year_id` int(11) NOT NULL,
  `shs_strand_id` int(11) NOT NULL,
  `room_assignment` varchar(255) NOT NULL,
  PRIMARY KEY (`section_id`),
  KEY `school_year_id` (`school_year_id`),
  KEY `shs_strand_id` (`shs_strand_id`),
  CONSTRAINT `sections_ibfk_1` FOREIGN KEY (`school_year_id`) REFERENCES `school_year` (`school_year_id`),
  CONSTRAINT `sections_ibfk_2` FOREIGN KEY (`shs_strand_id`) REFERENCES `shs_strand` (`shs_strand_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `shs_strand` (
  `shs_strand_id` int(11) NOT NULL AUTO_INCREMENT,
  `strand_code` varchar(50) NOT NULL,
  `strand_description` varchar(255) NOT NULL,
  `shs_track_id` int(11) NOT NULL,
  `is_archived` tinyint(1) NOT NULL,
  PRIMARY KEY (`shs_strand_id`),
  KEY `shs_track_id` (`shs_track_id`),
  CONSTRAINT `shs_strand_ibfk_1` FOREIGN KEY (`shs_track_id`) REFERENCES `shs_track` (`shs_track_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `shs_track` (
  `shs_track_id` int(11) NOT NULL AUTO_INCREMENT,
  `track_code` varchar(50) NOT NULL,
  `track_description` varchar(255) NOT NULL,
  `is_archived` tinyint(1) NOT NULL,
  PRIMARY KEY (`shs_track_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `student` (
  `student_lrn` varchar(20) NOT NULL,
  `last_name` varchar(255) NOT NULL,
  `first_name` varchar(255) NOT NULL,
  `middle_name` varchar(255) NOT NULL,
  `extension_name` varchar(10) DEFAULT NULL,
  `birthdate` date NOT NULL,
  `age` int(11) NOT NULL,
  `sex` varchar(10) NOT NULL,
  PRIMARY KEY (`student_lrn`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `student_requirements` (
  `student_requirement_id` int(11) NOT NULL AUTO_INCREMENT,
  `student_lrn` varchar(255) NOT NULL,
  `requirement_ref_id` int(11) NOT NULL,
  `is_submitted` tinyint(1) NOT NULL,
  `date_submitted` date DEFAULT NULL,
  PRIMARY KEY (`student_requirement_id`),
  KEY `student_lrn` (`student_lrn`),
  KEY `requirement_ref_id` (`requirement_ref_id`),
  CONSTRAINT `student_requirements_ibfk_1` FOREIGN KEY (`student_lrn`) REFERENCES `student` (`student_lrn`),
  CONSTRAINT `student_requirements_ibfk_2` FOREIGN KEY (`requirement_ref_id`) REFERENCES `requirement_reference` (`requirement_ref_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `user_id` int(11) NOT NULL AUTO_INCREMENT,
  `last_name` varchar(255) NOT NULL,
  `first_name` varchar(255) NOT NULL,
  `middle_name` varchar(255) NOT NULL,
  `username` varchar(15) NOT NULL,
  `password` varchar(255) NOT NULL,
  `role` varchar(20) NOT NULL,
  `status` varchar(11) NOT NULL,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

