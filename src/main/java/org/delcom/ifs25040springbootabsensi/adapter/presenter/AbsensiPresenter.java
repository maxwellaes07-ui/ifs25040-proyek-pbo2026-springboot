package org.delcom.ifs25040springbootabsensi.adapter.presenter;

import org.delcom.ifs25040springbootabsensi.domain.entity.AttendanceRecord;
import org.delcom.ifs25040springbootabsensi.domain.entity.AttendanceStatus;
import org.delcom.ifs25040springbootabsensi.domain.entity.ClassSession;

import java.util.List;

public class AbsensiPresenter {
    public String formatSessionStatus(ClassSession session) {
        return session.isOpen() ? "DIBUKA" : "DITUTUP";
    }

    public String formatSessionAttendanceProgress(ClassSession session, List<AttendanceRecord> records) {
        long hadir = records.stream()
                .filter(r -> r.getSessionId().equals(session.getId()) && r.getStatus() == AttendanceStatus.HADIR)
                .count();
        String flag = hadir < session.getTargetAttendance() ? " (Di bawah target)" : " (Tercapai)";
        return hadir + " / " + session.getTargetAttendance() + " Hadir" + flag;
    }

    public String formatStatusBadge(AttendanceStatus status) {
        return switch (status) {
            case HADIR -> "HADIR";
            case IZIN -> "IZIN";
            case SAKIT -> "SAKIT";
            case ALPA -> "ALPA";
        };
    }
}
