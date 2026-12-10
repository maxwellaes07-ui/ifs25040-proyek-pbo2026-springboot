package org.delcom.ifs25040springbootabsensi.domain.entity;

public record AttendanceSummary(
        long totalSessions,
        long openSessions,
        long totalRecords,
        long lowAttendanceSessions
) {}
