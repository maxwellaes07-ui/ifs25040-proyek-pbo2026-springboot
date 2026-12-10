package org.delcom.ifs25040springbootabsensi.domain.repository;

import org.delcom.ifs25040springbootabsensi.domain.entity.AttendanceRecord;
import java.util.List;
import java.util.Optional;

public interface IAttendanceRecordRepository extends IRepository<AttendanceRecord, Integer> {
    Optional<AttendanceRecord> findBySessionAndUser(Integer sessionId, Integer userId);
    List<AttendanceRecord> findBySessionId(Integer sessionId);
    List<AttendanceRecord> findByUserId(Integer userId);
}
