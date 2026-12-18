package org.delcom.ifs25040springbootabsensi.domain;

import org.delcom.ifs25040springbootabsensi.domain.entity.*;
import org.delcom.ifs25040springbootabsensi.domain.exception.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class DomainEntityAndExceptionTest {

    @Test
    void testUserEntity() {
        User u = new User();
        u.setId(1);
        u.setUsername("ifs25040");
        u.setNim("11S25040");
        u.setPasswordHash("$2a$10$hash");
        u.setFullName("Maxwell Alexander");
        u.setRole(Role.USER);
        u.setPhotoPath("/uploads/a.png");
        assertEquals(1, u.getId());
        assertEquals("ifs25040", u.getUsername());
        assertEquals("11S25040", u.getNim());
        assertEquals("$2a$10$hash", u.getPasswordHash());
        assertEquals("Maxwell Alexander", u.getFullName());
        assertEquals(Role.USER, u.getRole());
        assertEquals("/uploads/a.png", u.getPhotoPath());
    }

    @Test
    void testClassSessionEntity() {
        LocalDate today = LocalDate.now();
        LocalDateTime now = LocalDateTime.now();
        ClassSession s = new ClassSession();
        s.setId(10);
        s.setCourseName("PBO");
        s.setMeetingTitle("Pertemuan 1");
        s.setTopic("OOP");
        s.setSessionDate(today);
        s.setTargetAttendance(50);
        s.setOpen(true);
        s.setBannerPath("/uploads/b.png");
        s.setUpdatedAt(now);
        assertEquals(10, s.getId());
        assertEquals("PBO", s.getCourseName());
        assertEquals("Pertemuan 1", s.getMeetingTitle());
        assertEquals("OOP", s.getTopic());
        assertEquals(today, s.getSessionDate());
        assertEquals(50, s.getTargetAttendance());
        assertTrue(s.isOpen());
        assertEquals("/uploads/b.png", s.getBannerPath());
        assertEquals(now, s.getUpdatedAt());
    }

    @Test
    void testAttendanceRecordEntity() {
        LocalDateTime now = LocalDateTime.now();
        AttendanceRecord r = new AttendanceRecord();
        r.setId(5);
        r.setSessionId(10);
        r.setUserId(1);
        r.setStatus(AttendanceStatus.HADIR);
        r.setNote("Tepat waktu");
        r.setProofPath("/uploads/p.png");
        r.setCreatedAt(now);
        r.setStudentNim("11S25040");
        r.setStudentName("Maxwell");
        r.setCourseName("PBO");
        r.setMeetingTitle("Pertemuan 1");
        assertEquals(5, r.getId());
        assertEquals(10, r.getSessionId());
        assertEquals(1, r.getUserId());
        assertEquals(AttendanceStatus.HADIR, r.getStatus());
        assertEquals("Tepat waktu", r.getNote());
        assertEquals("/uploads/p.png", r.getProofPath());
        assertEquals(now, r.getCreatedAt());
        assertEquals("11S25040", r.getStudentNim());
        assertEquals("Maxwell", r.getStudentName());
        assertEquals("PBO", r.getCourseName());
        assertEquals("Pertemuan 1", r.getMeetingTitle());
    }

    @Test
    void testSuggestionAndSummaryRecords() {
        AiSessionSuggestion ai = new AiSessionSuggestion("PBO", "M1", "Topic", 45, "Reason");
        assertEquals("PBO", ai.courseName());
        AttendanceSummary sum = new AttendanceSummary(4, 2, 100, 1);
        assertEquals(4, sum.totalSessions());
    }

    @Test
    void testDomainExceptions() {
        DomainException d1 = new DomainException("err");
        DomainException d2 = new DomainException("err2", d1);
        EntityNotFoundException e1 = new EntityNotFoundException("not found");
        ValidationException v1 = new ValidationException("invalid");

        assertEquals("err", d1.getMessage());
        assertEquals(d1, d2.getCause());
        assertEquals("not found", e1.getMessage());
        assertEquals("invalid", v1.getMessage());
    }
}
