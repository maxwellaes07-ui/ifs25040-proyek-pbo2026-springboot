package org.delcom.ifs25040springbootabsensi.adapter.repository;

import org.delcom.ifs25040springbootabsensi.domain.entity.Role;
import org.delcom.ifs25040springbootabsensi.domain.entity.User;
import org.delcom.ifs25040springbootabsensi.domain.repository.IUserRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

public class JdbcUserRepository implements IUserRepository {
    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<User> rowMapper = (rs, rowNum) -> new User(
            rs.getInt("id"),
            rs.getString("username"),
            rs.getString("nim"),
            rs.getString("password_hash"),
            rs.getString("full_name"),
            Role.valueOf(rs.getString("role")),
            rs.getString("photo_path")
    );

    public JdbcUserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public User save(User user) {
        String sql = "INSERT INTO users (username, nim, password_hash, full_name, role, photo_path) VALUES (?, ?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getNim());
            ps.setString(3, user.getPasswordHash());
            ps.setString(4, user.getFullName());
            ps.setString(5, user.getRole().name());
            ps.setString(6, user.getPhotoPath());
            return ps;
        }, keyHolder);
        Number key = GeneratedKeySupport.requiredId(keyHolder, "user");
        user.setId(key.intValue());
        return user;
    }

    @Override
    public Optional<User> findById(Integer id) {
        List<User> list = jdbcTemplate.query(
                "SELECT id, username, nim, password_hash, full_name, role, photo_path FROM users WHERE id = ?",
                rowMapper, id
        );
        return list.stream().findFirst();
    }

    @Override
    public Optional<User> findByUsername(String username) {
        List<User> list = jdbcTemplate.query(
                "SELECT id, username, nim, password_hash, full_name, role, photo_path FROM users WHERE username = ?",
                rowMapper, username
        );
        return list.stream().findFirst();
    }

    @Override
    public List<User> findAll() {
        return jdbcTemplate.query(
                "SELECT id, username, nim, password_hash, full_name, role, photo_path FROM users ORDER BY id ASC",
                rowMapper
        );
    }

    @Override
    public void updateProfile(Integer id, String fullName, String nim, String passwordHash, String photoPath) {
        jdbcTemplate.update(
                "UPDATE users SET full_name = ?, nim = ?, password_hash = ?, photo_path = ? WHERE id = ?",
                fullName, nim, passwordHash, photoPath, id
        );
    }

    @Override
    public void deleteById(Integer id) {
        jdbcTemplate.update("DELETE FROM users WHERE id = ?", id);
    }
}
