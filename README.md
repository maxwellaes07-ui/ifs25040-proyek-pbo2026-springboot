# Sistem Absensi Kehadiran Mahasiswa & Rekomendasi Evaluasi Berbasis AI

Proyek Akhir Pemrograman Berorientasi Objek (PBO) 2026 — Institut Teknologi Del.

## Identitas & Konfigurasi Proyek
- **Nama Aplikasi:** `ifs25040-proyek-pbo2026-springboot-absensi`
- **Package Utama:** `org.delcom.ifs25040springbootabsensi`
- **Database PostgreSQL:** `proyek_pbo2026_absensi`
- **Tech Stack:** Java 25, Spring Boot 4.1.2, Vaadin 25.3.4, JDBC (`JdbcTemplate` tanpa ORM), BCrypt (`spring-security-crypto`), OpenAI-Compatible AI Service, JaCoCo 0.8.14 (100% Coverage Gate), Karibu Testing 2.7.3.

## Arsitektur Clean Architecture
1. `domain/` — Entitas murni (`User`, `ClassSession`, `AttendanceRecord`, `Role`, `AttendanceStatus`, `AiSessionSuggestion`, `AttendanceSummary`), exception (`DomainException`, `EntityNotFoundException`, `ValidationException`), dan kontrak repository generik `IRepository<T, ID>`.
2. `usecase/` — Logika bisnis `AuthUseCase`, `AbsensiUseCase`, dan `SeedDataUseCase` (data demo mahasiswa dan sesi absensi hanya dimuat saat konfigurasi demo diaktifkan, misalnya pada test).
3. `adapter/` — Implementasi JDBC PostgreSQL/H2 (`JdbcUserRepository`, `JdbcClassSessionRepository`, `JdbcAttendanceRecordRepository`), hashing password `BCryptPasswordHasher`, penyimpanan file `LocalFileStorage`, `AbsensiPresenter`, serta `OpenAiAbsensiAdapter` (asinkron dengan JSON-only schema & fallback deterministik).
4. `framework/` — Konfigurasi Spring (`BeanConfig`, `DotenvLoader`, `DatabaseInitializer`), manajemen sesi `SessionManager`, dan antarmuka Vaadin (`/login`, `/register`, `/`, `/user-movements`, `/users`, `/profile`).

## Akun dan Data Demo

Tidak ada kredensial bawaan yang dibagikan. Atur `ROOT_PASSWORD` dengan rahasia unik minimal 16 karakter sebelum menjalankan aplikasi. Data demo mahasiswa dan absensi nonaktif secara default; akun mahasiswa membuat kredensialnya sendiri melalui halaman pendaftaran. Pada database dari versi lama, ganti password akun seed mahasiswa yang sebelumnya memakai kredensial bersama sebelum aplikasi dibuka untuk pengguna.

## Cara Menjalankan Lokal
```bash
cp .env.example .env
./mvnw spring-boot:run
```

## Build & Deploy

Jalankan build production dengan Java 25:

```bash
./mvnw -B clean verify -Pproduction
```

JAR deploy tersedia di `target/ifs25040-proyek-pbo2026-springboot-absensi-1.0.0-SNAPSHOT.jar`.
Pipeline Jenkins memakai pola nama `*-SNAPSHOT.jar`, lalu menerbitkan artefak tersebut untuk proses deploy.

Saat menjalankan lokal, salin `.env.example` ke `.env` lalu isi `ROOT_PASSWORD` dengan nilai rahasia yang unik sebelum menjalankan aplikasi. Data mahasiswa/sesi demo hanya aktif pada profil test; jika diaktifkan secara eksplisit di lingkungan lain, atur `app.seed-demo-student-password` dengan rahasia minimal 16 karakter.

Atur environment variables berikut pada platform deploy (jangan memakai kredensial contoh untuk production):

- `APP_PORT`
- `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`
- `ROOT_USERNAME`, `ROOT_NAME`, `ROOT_PASSWORD`
- `LEGACY_ROOT_PASSWORD` (opsional; hanya untuk migrasi password admin lama, lalu hapus setelah proses migrasi)
- `UPLOAD_DIR` (gunakan penyimpanan persisten agar file unggahan tidak hilang saat restart)
- `OPENAI_ENDPOINT`, `OPENAI_KEY`, `OPENAI_MODEL` (opsional)
