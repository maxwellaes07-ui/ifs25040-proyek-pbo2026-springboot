package org.delcom.ifs25040springbootabsensi.usecase;

import org.delcom.ifs25040springbootabsensi.adapter.presenter.AbsensiPresenter;
import org.delcom.ifs25040springbootabsensi.adapter.storage.BCryptPasswordHasher;
import org.delcom.ifs25040springbootabsensi.domain.entity.*;
import org.delcom.ifs25040springbootabsensi.domain.exception.EntityNotFoundException;
import org.delcom.ifs25040springbootabsensi.domain.exception.ValidationException;
import org.delcom.ifs25040springbootabsensi.domain.repository.IAbsensiAiService;
import org.delcom.ifs25040springbootabsensi.domain.repository.IAttendanceRecordRepository;
import org.delcom.ifs25040springbootabsensi.domain.repository.IClassSessionRepository;
import org.delcom.ifs25040springbootabsensi.domain.repository.IUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class AuthAndAbsensiUseCaseTest {

    private Map<Integer, User> userStore;
    private Map<Integer, ClassSession> sessionStore;
    private Map<Integer, AttendanceRecord> recordStore;
    private int seq;

    private AuthUseCase authUseCase;
    private AbsensiUseCase absensiUseCase;
    private AbsensiPresenter presenter;

    @BeforeEach
    void setUp() {
        userStore = new LinkedHashMap<>();
        sessionStore = new LinkedHashMap<>();
        recordStore = new LinkedHashMap<>();
        seq = 1;

        IUserRepository userRepo = new IUserRepository() {
            @Override
            public User save(User entity) {
                if (entity.getId() == null) entity.setId(seq++);
                userStore.put(entity.getId(), entity);
                return entity;
            }
            @Override
            public Optional<User> findById(Integer id) {
                return Optional.ofNullable(userStore.get(id));
            }
            @Override
            public Optional<User> findByUsername(String username) {
                return userStore.values().stream().filter(u -> u.getUsername().equals(username)).findFirst();
            }
            @Override
            public List<User> findAll() {
                return new ArrayList<>(userStore.values());
            }
            @Override
            public void updateProfile(Integer id, String fullName, String nim, String passwordHash, String photoPath) {
                User u = userStore.get(id);
                u.setFullName(fullName);
                u.setNim(nim);
                u.setPasswordHash(passwordHash);
                u.setPhotoPath(photoPath);
            }
            @Override
            public void deleteById(Integer id) {
                userStore.remove(id);
            }
        };

        IClassSessionRepository sessionRepo = new IClassSessionRepository() {
            @Override
            public ClassSession save(ClassSession entity) {
                if (entity.getId() == null) entity.setId(seq++);
                sessionStore.put(entity.getId(), entity);
                return entity;
            }
            @Override
            public ClassSession update(ClassSession session) {
                sessionStore.put(session.getId(), session);
                return session;
            }
            @Override
            public Optional<ClassSession> findById(Integer id) {
                return Optional.ofNullable(sessionStore.get(id));
            }
            @Override
            public List<ClassSession> findAll() {
                return new ArrayList<>(sessionStore.values());
            }
            @Override
            public void deleteById(Integer id) {
                sessionStore.remove(id);
            }
        };

        IAttendanceRecordRepository recordRepo = new IAttendanceRecordRepository() {
            @Override
            public AttendanceRecord save(AttendanceRecord entity) {
                if (entity.getId() == null) entity.setId(seq++);
                recordStore.put(entity.getId(), entity);
                return entity;
            }
            @Override
            public Optional<AttendanceRecord> findById(Integer id) {
                return Optional.ofNullable(recordStore.get(id));
            }
            @Override
            public Optional<AttendanceRecord> findBySessionAndUser(Integer sessionId, Integer userId) {
                return recordStore.values().stream()
                        .filter(r -> r.getSessionId().equals(sessionId) && r.getUserId().equals(userId))
                        .findFirst();
            }
            @Override
            public List<AttendanceRecord> findBySessionId(Integer sessionId) {
                return recordStore.values().stream().filter(r -> r.getSessionId().equals(sessionId)).toList();
            }
            @Override
            public List<AttendanceRecord> findByUserId(Integer userId) {
                return recordStore.values().stream().filter(r -> r.getUserId().equals(userId)).toList();
            }
            @Override
            public List<AttendanceRecord> findAll() {
                return new ArrayList<>(recordStore.values());
            }
            @Override
            public void deleteById(Integer id) {
                recordStore.remove(id);
            }
        };

        IAbsensiAiService aiService = prompt -> List.of(
                new AiSessionSuggestion("PBO", "Sesi AI", "Topik AI", 40, "Alasan AI")
        );

        authUseCase = new AuthUseCase(userRepo, new BCryptPasswordHasher());
        absensiUseCase = new AbsensiUseCase(sessionRepo, recordRepo, userRepo, aiService);
        presenter = new AbsensiPresenter();
    }

    @Test
    void testRegisterValidatesAndStoresNormalizedCredentials() {
        assertThrows(ValidationException.class, () -> authUseCase.register("", "11S25040", "Max", "12345678", Role.USER));
        assertThrows(ValidationException.class, () -> authUseCase.register(null, "11S25040", "Max", "12345678", Role.USER));
        assertThrows(ValidationException.class, () -> authUseCase.register("max", "11S25040", "", "12345678", Role.USER));
        assertThrows(ValidationException.class, () -> authUseCase.register("max", "11S25040", null, "12345678", Role.USER));
        assertThrows(ValidationException.class, () -> authUseCase.register("max", "11S25040", "Max", "short", Role.USER));
        assertThrows(ValidationException.class, () -> authUseCase.register("max", "11S25040", "Max", null, Role.USER));

        User registered = authUseCase.register("11s25040", null, "Maxwell Simbolon", "password123", null);
        assertEquals(Role.USER, registered.getRole());
        assertEquals("-", registered.getNim());
        assertTrue(registered.getPasswordHash().startsWith("$2"));
        User blankNim = authUseCase.register("blank-nim", "   ", "Blank NIM", "password123", Role.USER);
        assertEquals("-", blankNim.getNim());
        assertThrows(ValidationException.class, () -> authUseCase.register("11s25040", "11S25040", "Dup", "password123", Role.USER));
    }

    @Test
    void testLoginValidatesCredentials() {
        authUseCase.register("11s25040", null, "Maxwell Simbolon", "password123", Role.USER);
        assertThrows(ValidationException.class, () -> authUseCase.login(null, "password123"));
        assertThrows(ValidationException.class, () -> authUseCase.login("", "password123"));
        assertThrows(ValidationException.class, () -> authUseCase.login("11s25040", null));
        assertThrows(ValidationException.class, () -> authUseCase.login("11s25040", ""));
        assertThrows(ValidationException.class, () -> authUseCase.login("unknown", "password123"));
        assertThrows(ValidationException.class, () -> authUseCase.login("11s25040", "wrongpass1"));

        User loggedIn = authUseCase.login("11S25040", "password123");
        assertEquals("Maxwell Simbolon", loggedIn.getFullName());
    }

    @Test
    void testProfileUpdateValidationAndOptionalFields() {
        User registered = authUseCase.register("11s25040", null, "Maxwell Simbolon", "password123", null);
        assertThrows(EntityNotFoundException.class, () -> authUseCase.updateProfile(999, "A", "1", null, null));
        assertThrows(ValidationException.class, () -> authUseCase.updateProfile(registered.getId(), "", "1", null, null));
        assertThrows(ValidationException.class, () -> authUseCase.updateProfile(registered.getId(), null, "1", null, null));
        assertThrows(ValidationException.class, () -> authUseCase.updateProfile(registered.getId(), "Max", "1", "123", null));

        User updated = authUseCase.updateProfile(
                registered.getId(), "Maxwell Updated", "11S25040", "newpass1234", "/uploads/pic.png"
        );
        assertEquals("11S25040", updated.getNim());
        assertEquals("/uploads/pic.png", updated.getPhotoPath());

        User updatedNoPass = authUseCase.updateProfile(registered.getId(), "Maxwell Keep", "", "", "");
        assertEquals("11S25040", updatedNoPass.getNim());
        User updatedWithNulls = authUseCase.updateProfile(registered.getId(), "Maxwell Nulls", null, null, null);
        assertEquals("11S25040", updatedWithNulls.getNim());
        assertEquals("/uploads/pic.png", updatedWithNulls.getPhotoPath());
    }

    @Test
    void testSeedRootAdminIsIdempotent() {
        authUseCase.seedRootAdmin("admin", "Dosen", "test-root-password-25", "");
        authUseCase.seedRootAdmin("admin", "Dosen", "test-root-password-25", "");
        assertEquals(1, authUseCase.getAllUsers().size());
    }

    @Test
    void testSeedRootAdminReplacesConfiguredLegacyPassword() {
        String legacyPassword = "legacy-root-password-2026";
        authUseCase.register("admin", "DOSEN-PBO", "Dosen", legacyPassword, Role.ADMIN);

        authUseCase.seedRootAdmin("admin", "Dosen", "new-root-password-25", legacyPassword);

        assertEquals(Role.ADMIN, authUseCase.login("admin", "new-root-password-25").getRole());
        assertThrows(ValidationException.class, () -> authUseCase.login("admin", legacyPassword));
        assertThrows(
                ValidationException.class,
                () -> authUseCase.seedRootAdmin("unused", "Dosen", "short-pass", "")
        );
        assertThrows(
                ValidationException.class,
                () -> authUseCase.seedRootAdmin(" ", "Dosen", "new-root-password-25", "")
        );
        assertThrows(
                ValidationException.class,
                () -> authUseCase.seedRootAdmin(null, "Dosen", "new-root-password-25", "")
        );
        assertThrows(
                ValidationException.class,
                () -> authUseCase.seedRootAdmin("unused", "Dosen", null, "")
        );
    }

    @Test
    void testSeedRootAdminDoesNotChangeExistingPasswordWithoutLegacyPassword() {
        String existingPassword = "existing-root-password-25";
        authUseCase.register("admin", "DOSEN-PBO", "Dosen", existingPassword, Role.ADMIN);

        authUseCase.seedRootAdmin("admin", "Dosen", "new-root-password-25", "different-legacy-password");
        authUseCase.seedRootAdmin("admin", "Dosen", "new-root-password-25", null);
        authUseCase.seedRootAdmin("admin", "Dosen", "new-root-password-25", "");

        assertEquals(Role.ADMIN, authUseCase.login("admin", existingPassword).getRole());
        assertThrows(ValidationException.class, () -> authUseCase.login("admin", "new-root-password-25"));
    }

    @Test
    void testSeedRootAdminRejectsUsernameOwnedByRegularUser() {
        authUseCase.register("admin", "11S25040", "Student", "student-password-25", Role.USER);

        assertThrows(
                ValidationException.class,
                () -> authUseCase.seedRootAdmin("admin", "Dosen", "new-root-password-25", "")
        );
    }

    @Test
    void testSessionValidationListingAndUpdates() {
        assertThrows(ValidationException.class, () -> absensiUseCase.createSession(null));
        assertThrows(ValidationException.class, () -> absensiUseCase.createSession(sessionDraft("", "M1", "T", LocalDate.now(), 10, true, null)));
        assertThrows(ValidationException.class, () -> absensiUseCase.createSession(sessionDraft(null, "M1", "T", LocalDate.now(), 10, true, null)));
        assertThrows(ValidationException.class, () -> absensiUseCase.createSession(sessionDraft("PBO", "", "T", LocalDate.now(), 10, true, null)));
        assertThrows(ValidationException.class, () -> absensiUseCase.createSession(sessionDraft("PBO", null, "T", LocalDate.now(), 10, true, null)));
        assertThrows(ValidationException.class, () -> absensiUseCase.createSession(sessionDraft("PBO", "M1", "", LocalDate.now(), 10, true, null)));
        assertThrows(ValidationException.class, () -> absensiUseCase.createSession(sessionDraft("PBO", "M1", null, LocalDate.now(), 10, true, null)));
        assertThrows(ValidationException.class, () -> absensiUseCase.createSession(sessionDraft("PBO", "M1", "T", LocalDate.now(), -1, true, null)));

        ClassSession s1 = absensiUseCase.createSession(
                sessionDraft("PBO", "Pertemuan 1", "Clean Architecture", null, 1, true, null));
        ClassSession s2 = absensiUseCase.createSession(
                sessionDraft("Basis Data", "Pertemuan 2", "SQL Server", LocalDate.now(), 2, false, "/uploads/b.png"));

        assertEquals(2, absensiUseCase.listSessions(null, null, true).size());
        assertEquals(1, absensiUseCase.listSessions("clean", Boolean.TRUE, false).size());
        assertEquals(1, absensiUseCase.listSessions("pertemuan 2", Boolean.FALSE, true).size());
        assertEquals(1, absensiUseCase.listSessions("basis", null, true).size());
        assertTrue(absensiUseCase.listSessions("not-found", null, true).isEmpty());
        assertTrue(absensiUseCase.listSessions("clean", Boolean.FALSE, false).isEmpty());

        ClassSession changes = sessionDraft(
                "Basis Data", "Pertemuan 2 Rev", "T-SQL", null, 1, false, "/uploads/new.png"
        );
        assertThrows(EntityNotFoundException.class, () -> absensiUseCase.updateSession(999, changes));
        assertThrows(ValidationException.class, () -> absensiUseCase.updateSession(s2.getId(), null));
        ClassSession updatedS2 = absensiUseCase.updateSession(s2.getId(), changes);
        assertEquals("Pertemuan 2 Rev", updatedS2.getMeetingTitle());
        absensiUseCase.updateSession(s2.getId(), sessionDraft(
                "Basis Data", "Pertemuan 2 Rev", "T-SQL", LocalDate.now(), 1, false, ""
        ));
        absensiUseCase.updateSession(s2.getId(), sessionDraft(
                "Basis Data", "Pertemuan 2 Rev", "T-SQL", null, 1, false, null
        ));
        assertEquals(LocalDate.now(), s1.getSessionDate());
    }

    @Test
    void testAttendanceSubmissionAndSummary() {
        User student = authUseCase.register("11s25040", "11S25040", "Maxwell", "password123", Role.USER);
        ClassSession openSession = absensiUseCase.createSession(
                sessionDraft("PBO", "Pertemuan 1", "Clean Architecture", null, 1, true, null));
        ClassSession closedSession = absensiUseCase.createSession(
                sessionDraft("Basis Data", "Pertemuan 2", "SQL Server", LocalDate.now(), 2, false, "/uploads/b.png"));

        assertThrows(EntityNotFoundException.class, () -> absensiUseCase.submitAttendance(999, student.getId(), AttendanceStatus.HADIR, "", null, false));
        assertThrows(ValidationException.class, () -> absensiUseCase.submitAttendance(closedSession.getId(), student.getId(), AttendanceStatus.HADIR, "", null, false));
        assertThrows(EntityNotFoundException.class, () -> absensiUseCase.submitAttendance(openSession.getId(), 999, AttendanceStatus.HADIR, "", null, false));
        assertThrows(ValidationException.class, () -> absensiUseCase.submitAttendance(openSession.getId(), student.getId(), null, "", null, false));

        AttendanceRecord submittedRecord = absensiUseCase.submitAttendance(
                openSession.getId(), student.getId(), AttendanceStatus.HADIR, "Hadir", "/uploads/proof.png", false
        );
        assertNotNull(submittedRecord.getId());
        AttendanceRecord updated = absensiUseCase.submitAttendance(
                openSession.getId(), student.getId(), AttendanceStatus.IZIN, null, "", false
        );
        assertEquals(submittedRecord.getId(), updated.getId());
        assertEquals("/uploads/proof.png", updated.getProofPath());

        absensiUseCase.submitAttendance(
                openSession.getId(), student.getId(), AttendanceStatus.HADIR, "Hadir", null, false
        );
        absensiUseCase.submitAttendance(
                closedSession.getId(), student.getId(), AttendanceStatus.HADIR, "Hadir", null, true
        );
        AttendanceSummary summary = absensiUseCase.getSummary();
        assertEquals(2, summary.totalSessions());
        assertEquals(1, summary.openSessions());
        assertEquals(2, summary.totalRecords());
        assertEquals(1, summary.lowAttendanceSessions());
        assertEquals(2, absensiUseCase.getAllRecords().size());
        assertEquals(2, absensiUseCase.getRecordsByUser(student.getId()).size());
        assertEquals(1, absensiUseCase.getRecordsBySession(openSession.getId()).size());
    }

    @Test
    void testPresenterStatusAndAttendanceProgress() {
        User student = authUseCase.register("11s25040", "11S25040", "Maxwell", "password123", Role.USER);
        ClassSession session = absensiUseCase.createSession(
                sessionDraft("PBO", "Pertemuan 1", "Clean Architecture", null, 1, true, null));
        ClassSession closedSession = absensiUseCase.createSession(
                sessionDraft("Basis Data", "Pertemuan 2", "SQL Server", LocalDate.now(), 2, false, null));

        assertEquals("DIBUKA", presenter.formatSessionStatus(session));
        assertEquals("DITUTUP", presenter.formatSessionStatus(closedSession));
        assertTrue(presenter.formatSessionAttendanceProgress(session, absensiUseCase.getAllRecords())
                .contains("Di bawah target"));
        assertEquals("HADIR", presenter.formatStatusBadge(AttendanceStatus.HADIR));
        assertEquals("IZIN", presenter.formatStatusBadge(AttendanceStatus.IZIN));
        assertEquals("SAKIT", presenter.formatStatusBadge(AttendanceStatus.SAKIT));
        assertEquals("ALPA", presenter.formatStatusBadge(AttendanceStatus.ALPA));

        List<AttendanceRecord> mixedRecords = List.of(
                new AttendanceRecord(100, closedSession.getId(), student.getId(), AttendanceStatus.HADIR, "", null, null),
                new AttendanceRecord(101, session.getId(), student.getId(), AttendanceStatus.IZIN, "", null, null),
                new AttendanceRecord(102, session.getId(), student.getId(), AttendanceStatus.HADIR, "", null, null)
        );
        assertEquals("1 / 1 Hadir (Tercapai)", presenter.formatSessionAttendanceProgress(session, mixedRecords));

        absensiUseCase.submitAttendance(session.getId(), student.getId(), AttendanceStatus.HADIR, "OK", null, false);
        assertTrue(presenter.formatSessionAttendanceProgress(session, absensiUseCase.getAllRecords())
                .contains("Tercapai"));
    }

    @Test
    void testAiSuggestionValidationAndApplication() {
        assertThrows(ValidationException.class, () -> absensiUseCase.generateAiSuggestions(""));
        assertThrows(ValidationException.class, () -> absensiUseCase.generateAiSuggestions(null));
        List<AiSessionSuggestion> suggestions = absensiUseCase.generateAiSuggestions("Buatkan sesi evaluasi");
        assertEquals(1, suggestions.size());
        assertEquals(0, absensiUseCase.applyAiSuggestions(null));
        assertEquals(0, absensiUseCase.applyAiSuggestions(List.of()));
        assertEquals(1, absensiUseCase.applyAiSuggestions(suggestions));
        assertEquals(1, absensiUseCase.listSessions(null, null, true).size());
    }

    @Test
    void testDeleteRecordsAndSessions() {
        User student = authUseCase.register("11s25040", "11S25040", "Maxwell", "password123", Role.USER);
        ClassSession session = absensiUseCase.createSession(
                sessionDraft("PBO", "Pertemuan 1", "Clean Architecture", null, 1, true, null));
        AttendanceRecord submittedRecord = absensiUseCase.submitAttendance(
                session.getId(), student.getId(), AttendanceStatus.HADIR, "Hadir", null, false
        );

        assertThrows(EntityNotFoundException.class, () -> absensiUseCase.deleteRecord(999));
        assertThrows(EntityNotFoundException.class, () -> absensiUseCase.deleteSession(999));
        absensiUseCase.deleteRecord(submittedRecord.getId());
        assertEquals(0, absensiUseCase.getAllRecords().size());
        absensiUseCase.deleteSession(session.getId());
        assertTrue(absensiUseCase.listSessions(null, null, true).isEmpty());
    }

    private static ClassSession sessionDraft(String courseName, String meetingTitle, String topic,
                                            LocalDate sessionDate, int targetAttendance, boolean open,
                                            String bannerPath) {
        ClassSession draft = new ClassSession();
        draft.setCourseName(courseName);
        draft.setMeetingTitle(meetingTitle);
        draft.setTopic(topic);
        draft.setSessionDate(sessionDate);
        draft.setTargetAttendance(targetAttendance);
        draft.setOpen(open);
        draft.setBannerPath(bannerPath);
        return draft;
    }
}
