package org.delcom.ifs25040springbootabsensi.usecase;

import org.delcom.ifs25040springbootabsensi.domain.entity.*;
import org.delcom.ifs25040springbootabsensi.domain.repository.IAttendanceRecordRepository;
import org.delcom.ifs25040springbootabsensi.domain.repository.IClassSessionRepository;
import org.delcom.ifs25040springbootabsensi.domain.repository.IUserRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SeedDataUseCase {
    private static final String DEFAULT_COURSE_NAME = "Pemrograman Berorientasi Objek";

    private final AuthUseCase authUseCase;
    private final AbsensiUseCase absensiUseCase;
    private final IUserRepository userRepository;
    private final IClassSessionRepository sessionRepository;
    private final IAttendanceRecordRepository recordRepository;

    private static final String[][] IF25_STUDENTS = {
            {"11S25001", "11s25001", "Nicolas Hotpitua Ambarita"},
            {"11S25002", "11s25002", "Trifena Sidabalok"},
            {"11S25003", "11s25003", "Alvin Siagian"},
            {"11S25004", "11s25004", "Grace Suria Uliarta"},
            {"11S25005", "11s25005", "Jecson Firdaus Panjaitan"},
            {"11S25006", "11s25006", "Sefania Sigiro"},
            {"11S25007", "11s25007", "Michael Handreak Siburian"},
            {"11S25008", "11s25008", "Christina Lumbansiantar"},
            {"11S25009", "11s25009", "Wise Dwi Putra Napitupulu"},
            {"11S25010", "11s25010", "Sherina Agustina Margaretha P"},
            {"11S25011", "11s25011", "Rebekka Sirait"},
            {"11S25012", "11s25012", "Kevin Siregar"},
            {"11S25013", "11s25013", "Steven F.P. Manurung"},
            {"11S25014", "11s25014", "Gilbert Gregorius Gultom"},
            {"11S25015", "11s25015", "Audrey Tabitha Naomi Napitupulu"},
            {"11S25016", "11s25016", "Yuliana Simanjuntak"},
            {"11S25017", "11s25017", "Hermina Sari Pakpahan"},
            {"11S25018", "11s25018", "Rhey Adrian Siregar"},
            {"11S25019", "11s25019", "Gabriel Sohjekina Bancin"},
            {"11S25020", "11s25020", "Intan Rahmawati"},
            {"11S25021", "11s25021", "Regina M Lumbantoruan"},
            {"11S25022", "11s25022", "Renaldi T.J. Tambunan"},
            {"11S25023", "11s25023", "Alfredo Sianturi"},
            {"11S25024", "11s25024", "Celine Estetika Panjaitan"},
            {"11S25025", "11s25025", "Adolf Juanda Siagian"},
            {"11S25026", "11s25026", "Jose Mourinho Napitupulu"},
            {"11S25027", "11s25027", "Farel Jogi Nainggolan"},
            {"11S25028", "11s25028", "Marcellino Martumbur Hatuaon Hutasoit"},
            {"11S25029", "11s25029", "Riris Cinthya Agave Harianja"},
            {"11S25030", "11s25030", "Amazia Anggraini Romansa Parhusip"},
            {"11S25031", "11s25031", "Cindy Priscillia Abygael Marpaung"},
            {"11S25032", "11s25032", "Irma sari elyana tambun"},
            {"11S25033", "11s25033", "Zaki Irfansyahputra Silalahi"},
            {"11S25034", "11s25034", "Easter Juwita Afriyeni Tinambunan"},
            {"11S25035", "11s25035", "Nadya Okta Indrianti Banjarnahor"},
            {"11S25036", "11s25036", "Great Dillon Alberto Ariosem"},
            {"11S25037", "11s25037", "Felip Giancarlo Hutasoit"},
            {"11S25039", "11s25039", "Deon Natanael Hutagalung"},
            {"11S25040", "11s25040", "Maxwell Alexander Eleison Simbolon"},
            {"11S25041", "11s25041", "Yessa Situmeang"},
            {"11S25042", "11s25042", "Albert Damian Sitorus"},
            {"11S25043", "11s25043", "Naomi Graf Simbolon"},
            {"11S25044", "11s25044", "Judika Ompusunggu"},
            {"11S25045", "11s25045", "Tessa Maria Manurung"},
            {"11S25046", "11s25046", "Raja Kausar Pane"},
            {"11S25047", "11s25047", "Billy Jerico Sirait"},
            {"11S25048", "11s25048", "Hasra P Y Sitanggang"},
            {"11S25049", "11s25049", "Shalomytha Febrina Siregar"},
            {"11S25050", "11s25050", "Stivent Allysky Andrianto"},
            {"11S25051", "11s25051", "Jhon Febrianto Marganda Sipahutar"},
            {"11S25052", "11s25052", "Fanesha Dwi Fanny Br Silalahi"},
            {"11S25053", "11s25053", "Lasmarianta Gracia Pardosi"},
            {"11S25055", "11s25055", "Mario Laurentius Raguel Solang"},
            {"11S25056", "11s25056", "Reyhan Samuel Tindaon"},
            {"11S25058", "11s25058", "Waldo Bertrand Oliver Siahaan"},
            {"11S25059", "11s25059", "Demitrya Perangin-angin"}
    };

    public SeedDataUseCase(AuthUseCase authUseCase,
                           AbsensiUseCase absensiUseCase,
                           IUserRepository userRepository,
                           IClassSessionRepository sessionRepository,
                           IAttendanceRecordRepository recordRepository) {
        this.authUseCase = authUseCase;
        this.absensiUseCase = absensiUseCase;
        this.userRepository = userRepository;
        this.sessionRepository = sessionRepository;
        this.recordRepository = recordRepository;
    }

    public void seedIfEmpty(String rootUsername,
                            String rootName,
                            String rootPassword,
                            boolean seedDemoData,
                            String demoStudentPassword,
                            String legacyRootPassword) {
        authUseCase.seedRootAdmin(rootUsername, rootName, rootPassword, legacyRootPassword);

        if (seedDemoData) {
            seedDemoData(demoStudentPassword);
        }
    }

    private void seedDemoData(String demoStudentPassword) {
        if (demoStudentPassword == null || demoStudentPassword.length() < 16) {
            throw new IllegalArgumentException("Password akun mahasiswa demo wajib memiliki minimal 16 karakter.");
        }

        List<User> students = seedStudents(demoStudentPassword);
        if (sessionRepository.findAll().isEmpty()) {
            seedDefaultSessionsAndAttendance(students);
        }
    }

    private List<User> seedStudents(String demoStudentPassword) {
        List<User> students = new ArrayList<>(IF25_STUDENTS.length);
        for (String[] row : IF25_STUDENTS) {
            var existing = userRepository.findByUsername(row[1]);
            if (existing.isPresent()) {
                students.add(existing.get());
            } else {
                students.add(authUseCase.register(row[1], row[0], row[2], demoStudentPassword, Role.USER));
            }
        }
        return students;
    }

    private void seedDefaultSessionsAndAttendance(List<User> students) {
        List<ClassSession> sessions = List.of(
                createSeedSession(
                        "Pertemuan 1: Paradigma OOP & Class-Object",
                        "Pengenalan konsep enkapsulasi, konstruktor, dan pemodelan objek Java",
                        LocalDate.now().minusDays(21), 45, false
                ),
                createSeedSession(
                        "Pertemuan 2: Inheritance & Polymorphism",
                        "Pewarisan kelas, method overriding, abstract class, dan interface",
                        LocalDate.now().minusDays(14), 45, false
                ),
                createSeedSession(
                        "Pertemuan 3: Clean Architecture & SOLID",
                        "Pemisahan layer domain, usecase, adapter, dan framework",
                        LocalDate.now().minusDays(7), 48, true
                ),
                createSeedSession(
                        "Pertemuan 4: JDBC PostgreSQL & Vaadin UI",
                        "Koneksi database relasional tanpa ORM dan antarmuka web modern",
                        LocalDate.now(), 50, true
                )
        );
        seedAttendanceRecords(sessions, students);
    }

    private ClassSession createSeedSession(String meetingTitle, String topic, LocalDate date,
                                           int targetAttendance, boolean open) {
        ClassSession draft = new ClassSession();
        draft.setCourseName(DEFAULT_COURSE_NAME);
        draft.setMeetingTitle(meetingTitle);
        draft.setTopic(topic);
        draft.setSessionDate(date);
        draft.setTargetAttendance(targetAttendance);
        draft.setOpen(open);
        return absensiUseCase.createSession(draft);
    }

    private void seedAttendanceRecords(List<ClassSession> sessions, List<User> students) {
        Random rnd = new Random(2025L);
        AttendanceStatus[] weighted = {
                AttendanceStatus.HADIR, AttendanceStatus.HADIR, AttendanceStatus.HADIR,
                AttendanceStatus.HADIR, AttendanceStatus.HADIR, AttendanceStatus.HADIR,
                AttendanceStatus.HADIR, AttendanceStatus.IZIN, AttendanceStatus.SAKIT,
                AttendanceStatus.ALPA
        };
        for (ClassSession session : sessions) {
            for (User student : students) {
                if (recordRepository.findBySessionAndUser(session.getId(), student.getId()).isEmpty()) {
                    AttendanceStatus status = weighted[rnd.nextInt(weighted.length)];
                    absensiUseCase.submitAttendance(
                            session.getId(), student.getId(), status, attendanceNote(status), null, true
                    );
                }
            }
        }
    }

    private String attendanceNote(AttendanceStatus status) {
        return switch (status) {
            case HADIR -> "Hadir tepat waktu di kelas";
            case IZIN -> "Izin kegiatan kemahasiswaan";
            case SAKIT -> "Surat keterangan sakit klinik kampus";
            case ALPA -> "Tidak hadir tanpa keterangan";
        };
    }
}
