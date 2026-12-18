package org.delcom.ifs25040springbootabsensi.adapter.repository;

import org.delcom.ifs25040springbootabsensi.domain.entity.ClassSession;
import org.delcom.ifs25040springbootabsensi.domain.repository.IClassSessionRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

public class JdbcClassSessionRepository implements IClassSessionRepository {
    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<ClassSession> rowMapper = (rs, rowNum) -> {
        ClassSession session = new ClassSession();
        session.setId(rs.getInt("id"));
        session.setCourseName(rs.getString("course_name"));
        session.setMeetingTitle(rs.getString("meeting_title"));
        session.setTopic(rs.getString("topic"));
        session.setSessionDate(rs.getDate("session_date").toLocalDate());
        session.setTargetAttendance(rs.getInt("target_attendance"));
        session.setOpen(rs.getBoolean("is_open"));
        session.setBannerPath(rs.getString("banner_path"));
        session.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        return session;
    };

    public JdbcClassSessionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public ClassSession save(ClassSession session) {
        String sql = "INSERT INTO class_sessions (course_name, meeting_title, topic, session_date, target_attendance, is_open, banner_path, updated_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, session.getCourseName());
            ps.setString(2, session.getMeetingTitle());
            ps.setString(3, session.getTopic());
            ps.setDate(4, Date.valueOf(session.getSessionDate()));
            ps.setInt(5, session.getTargetAttendance());
            ps.setBoolean(6, session.isOpen());
            ps.setString(7, session.getBannerPath());
            ps.setTimestamp(8, Timestamp.valueOf(session.getUpdatedAt()));
            return ps;
        }, keyHolder);
        Number key = GeneratedKeySupport.requiredId(keyHolder, "class session");
        session.setId(key.intValue());
        return session;
    }

    @Override
    public ClassSession update(ClassSession session) {
        jdbcTemplate.update(
                "UPDATE class_sessions SET course_name = ?, meeting_title = ?, topic = ?, session_date = ?, " +
                "target_attendance = ?, is_open = ?, banner_path = ?, updated_at = ? WHERE id = ?",
                session.getCourseName(),
                session.getMeetingTitle(),
                session.getTopic(),
                Date.valueOf(session.getSessionDate()),
                session.getTargetAttendance(),
                session.isOpen(),
                session.getBannerPath(),
                Timestamp.valueOf(session.getUpdatedAt()),
                session.getId()
        );
        return session;
    }

    @Override
    public Optional<ClassSession> findById(Integer id) {
        List<ClassSession> list = jdbcTemplate.query(
                "SELECT id, course_name, meeting_title, topic, session_date, target_attendance, is_open, banner_path, updated_at " +
                "FROM class_sessions WHERE id = ?",
                rowMapper, id
        );
        return list.stream().findFirst();
    }

    @Override
    public List<ClassSession> findAll() {
        return jdbcTemplate.query(
                "SELECT id, course_name, meeting_title, topic, session_date, target_attendance, is_open, banner_path, updated_at " +
                "FROM class_sessions ORDER BY updated_at DESC",
                rowMapper
        );
    }

    @Override
    public void deleteById(Integer id) {
        jdbcTemplate.update("DELETE FROM class_sessions WHERE id = ?", id);
    }
}
