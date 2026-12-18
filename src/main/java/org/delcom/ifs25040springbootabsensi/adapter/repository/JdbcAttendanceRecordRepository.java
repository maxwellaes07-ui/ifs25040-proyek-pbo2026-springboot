package org.delcom.ifs25040springbootabsensi.adapter.repository;

import org.delcom.ifs25040springbootabsensi.domain.entity.AttendanceRecord;
import org.delcom.ifs25040springbootabsensi.domain.entity.AttendanceStatus;
import org.delcom.ifs25040springbootabsensi.domain.repository.IAttendanceRecordRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

public class JdbcAttendanceRecordRepository implements IAttendanceRecordRepository {
    private final JdbcTemplate jdbcTemplate;

    private static final String BASE_SELECT =
            "SELECT r.id, r.session_id, r.user_id, r.status, r.note, r.proof_path, r.created_at, " +
            "u.nim AS student_nim, u.full_name AS student_name, " +
            "s.course_name AS course_name, s.meeting_title AS meeting_title " +
            "FROM attendance_records r " +
            "JOIN users u ON r.user_id = u.id " +
            "JOIN class_sessions s ON r.session_id = s.id ";

    private final RowMapper<AttendanceRecord> rowMapper = (rs, rowNum) -> {
        AttendanceRecord rec = new AttendanceRecord(
                rs.getInt("id"),
                rs.getInt("session_id"),
                rs.getInt("user_id"),
                AttendanceStatus.valueOf(rs.getString("status")),
                rs.getString("note"),
                rs.getString("proof_path"),
                rs.getTimestamp("created_at").toLocalDateTime()
        );
        rec.setStudentNim(rs.getString("student_nim"));
        rec.setStudentName(rs.getString("student_name"));
        rec.setCourseName(rs.getString("course_name"));
        rec.setMeetingTitle(rs.getString("meeting_title"));
        return rec;
    };

    public JdbcAttendanceRecordRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public AttendanceRecord save(AttendanceRecord attendanceRecord) {
        if (attendanceRecord.getId() != null) {
            jdbcTemplate.update(
                    "UPDATE attendance_records SET status = ?, note = ?, proof_path = ?, created_at = ? WHERE id = ?",
                    attendanceRecord.getStatus().name(),
                    attendanceRecord.getNote(),
                    attendanceRecord.getProofPath(),
                    Timestamp.valueOf(attendanceRecord.getCreatedAt()),
                    attendanceRecord.getId()
            );
            return attendanceRecord;
        }
        String sql = "INSERT INTO attendance_records (session_id, user_id, status, note, proof_path, created_at) VALUES (?, ?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, attendanceRecord.getSessionId());
            ps.setInt(2, attendanceRecord.getUserId());
            ps.setString(3, attendanceRecord.getStatus().name());
            ps.setString(4, attendanceRecord.getNote());
            ps.setString(5, attendanceRecord.getProofPath());
            ps.setTimestamp(6, Timestamp.valueOf(attendanceRecord.getCreatedAt()));
            return ps;
        }, keyHolder);
        Number key = GeneratedKeySupport.requiredId(keyHolder, "attendance record");
        attendanceRecord.setId(key.intValue());
        return attendanceRecord;
    }

    @Override
    public Optional<AttendanceRecord> findById(Integer id) {
        return jdbcTemplate.query(BASE_SELECT + "WHERE r.id = ?", rowMapper, id).stream().findFirst();
    }

    @Override
    public Optional<AttendanceRecord> findBySessionAndUser(Integer sessionId, Integer userId) {
        return jdbcTemplate.query(
                BASE_SELECT + "WHERE r.session_id = ? AND r.user_id = ?",
                rowMapper, sessionId, userId
        ).stream().findFirst();
    }

    @Override
    public List<AttendanceRecord> findBySessionId(Integer sessionId) {
        return jdbcTemplate.query(
                BASE_SELECT + "WHERE r.session_id = ? ORDER BY u.nim ASC",
                rowMapper, sessionId
        );
    }

    @Override
    public List<AttendanceRecord> findByUserId(Integer userId) {
        return jdbcTemplate.query(
                BASE_SELECT + "WHERE r.user_id = ? ORDER BY r.created_at DESC",
                rowMapper, userId
        );
    }

    @Override
    public List<AttendanceRecord> findAll() {
        return jdbcTemplate.query(BASE_SELECT + "ORDER BY r.created_at DESC, u.nim ASC", rowMapper);
    }

    @Override
    public void deleteById(Integer id) {
        jdbcTemplate.update("DELETE FROM attendance_records WHERE id = ?", id);
    }
}
