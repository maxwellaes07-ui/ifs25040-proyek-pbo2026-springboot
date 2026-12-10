package org.delcom.ifs25040springbootabsensi.domain.entity;

public record AiSessionSuggestion(
        String courseName,
        String meetingTitle,
        String topic,
        int targetAttendance,
        String reason
) {}
