package org.delcom.ifs25040springbootabsensi.config;

import org.springframework.jdbc.core.JdbcTemplate;

public class DatabaseInitializer {
    private DatabaseInitializer() {}

    public static void initSchema(JdbcTemplate jdbcTemplate) {
        jdbcTemplate.execute("""
            CREATE TABLE IF NOT EXISTS users (
                id SERIAL PRIMARY KEY,
                username VARCHAR(50) UNIQUE NOT NULL,
                nim VARCHAR(30) NOT NULL DEFAULT '-',
                password_hash VARCHAR(255) NOT NULL,
                full_name VARCHAR(100) NOT NULL,
                role VARCHAR(20) NOT NULL DEFAULT 'USER',
                photo_path VARCHAR(255)
            )
            """);

        jdbcTemplate.execute("""
            CREATE TABLE IF NOT EXISTS class_sessions (
                id SERIAL PRIMARY KEY,
                course_name VARCHAR(150) NOT NULL,
                meeting_title VARCHAR(150) NOT NULL,
                topic TEXT NOT NULL,
                session_date DATE NOT NULL,
                target_attendance INT NOT NULL DEFAULT 50,
                is_open BOOLEAN NOT NULL DEFAULT TRUE,
                banner_path VARCHAR(255),
                updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
            )
            """);

        jdbcTemplate.execute("""
            CREATE TABLE IF NOT EXISTS attendance_records (
                id SERIAL PRIMARY KEY,
                session_id INT NOT NULL REFERENCES class_sessions(id) ON DELETE CASCADE,
                user_id INT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                status VARCHAR(20) NOT NULL,
                note TEXT,
                proof_path VARCHAR(255),
                created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                CONSTRAINT uq_session_user UNIQUE (session_id, user_id)
            )
            """);
    }
}
