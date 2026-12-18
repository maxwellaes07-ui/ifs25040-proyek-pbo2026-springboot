package org.delcom.ifs25040springbootabsensi.usecase;

import org.delcom.ifs25040springbootabsensi.domain.entity.*;
import org.delcom.ifs25040springbootabsensi.domain.exception.EntityNotFoundException;
import org.delcom.ifs25040springbootabsensi.domain.exception.ValidationException;
import org.delcom.ifs25040springbootabsensi.domain.repository.IAbsensiAiService;
import org.delcom.ifs25040springbootabsensi.domain.repository.IAttendanceRecordRepository;
import org.delcom.ifs25040springbootabsensi.domain.repository.IClassSessionRepository;
import org.delcom.ifs25040springbootabsensi.domain.repository.IUserRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class AbsensiUseCase {
    private static final String SESSION_NOT_FOUND = "Sesi kelas tidak ditemukan.";

    private final IClassSessionRepository sessionRepository;
    private final IAttendanceRecordRepository recordRepository;
    private final IUserRepository userRepository;
    private final IAbsensiAiService aiService;

    public AbsensiUseCase(IClassSessionRepository sessionRepository,
                          IAttendanceRecordRepository recordRepository,
                          IUserRepository userRepository,
                          IAbsensiAiService aiService) {
        this.sessionRepository = sessionRepository;
        this.recordRepository = recordRepository;
        this.userRepository = userRepository;
        this.aiService = aiService;
    }

    public ClassSession createSession(ClassSession sessionDraft) {
        validateSessionInput(sessionDraft);
        ClassSession session = new ClassSession();
        session.setCourseName(sessionDraft.getCourseName().trim());
        session.setMeetingTitle(sessionDraft.getMeetingTitle().trim());
        session.setTopic(sessionDraft.getTopic().trim());
        session.setSessionDate(sessionDraft.getSessionDate() != null ? sessionDraft.getSessionDate() : LocalDate.now());
        session.setTargetAttendance(sessionDraft.getTargetAttendance());
        session.setOpen(sessionDraft.isOpen());
        session.setBannerPath(sessionDraft.getBannerPath());
        session.setUpdatedAt(LocalDateTime.now());
        return sessionRepository.save(session);
    }

    public ClassSession updateSession(Integer id, ClassSession changes) {
        ClassSession existing = sessionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(SESSION_NOT_FOUND));
        validateSessionInput(changes);
        existing.setCourseName(changes.getCourseName().trim());
        existing.setMeetingTitle(changes.getMeetingTitle().trim());
        existing.setTopic(changes.getTopic().trim());
        existing.setSessionDate(changes.getSessionDate() != null ? changes.getSessionDate() : existing.getSessionDate());
        existing.setTargetAttendance(changes.getTargetAttendance());
        existing.setOpen(changes.isOpen());
        if (changes.getBannerPath() != null && !changes.getBannerPath().isBlank()) {
            existing.setBannerPath(changes.getBannerPath());
        }
        existing.setUpdatedAt(LocalDateTime.now());
        return sessionRepository.update(existing);
    }

    private void validateSessionInput(ClassSession session) {
        if (session == null) {
            throw new ValidationException("Data sesi kelas wajib diisi.");
        }
        if (session.getCourseName() == null || session.getCourseName().isBlank()) {
            throw new ValidationException("Nama mata kuliah wajib diisi.");
        }
        if (session.getMeetingTitle() == null || session.getMeetingTitle().isBlank()) {
            throw new ValidationException("Judul pertemuan wajib diisi.");
        }
        if (session.getTopic() == null || session.getTopic().isBlank()) {
            throw new ValidationException("Topik bahasan wajib diisi.");
        }
        if (session.getTargetAttendance() < 0) {
            throw new ValidationException("Target kehadiran minimal 0.");
        }
    }

    public void deleteSession(Integer id) {
        sessionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(SESSION_NOT_FOUND));
        sessionRepository.deleteById(id);
    }

    public List<ClassSession> listSessions(String keyword, Boolean openFilter, boolean newestFirst) {
        Comparator<ClassSession> comparator = Comparator.comparing(
                ClassSession::getUpdatedAt,
                Comparator.nullsLast(Comparator.naturalOrder())
        );
        if (newestFirst) {
            comparator = comparator.reversed();
        }
        String kw = keyword == null ? "" : keyword.trim().toLowerCase();
        return sessionRepository.findAll().stream()
                .filter(s -> kw.isEmpty()
                        || s.getCourseName().toLowerCase().contains(kw)
                        || s.getMeetingTitle().toLowerCase().contains(kw)
                        || s.getTopic().toLowerCase().contains(kw))
                .filter(s -> openFilter == null || s.isOpen() == openFilter)
                .sorted(comparator)
                .toList();
    }

    public AttendanceRecord submitAttendance(Integer sessionId, Integer userId, AttendanceStatus status,
                                             String note, String proofPath, boolean bypassClosed) {
        ClassSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new EntityNotFoundException(SESSION_NOT_FOUND));
        if (!session.isOpen() && !bypassClosed) {
            throw new ValidationException("Sesi absensi sudah ditutup (" + session.getMeetingTitle() + ").");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("Mahasiswa tidak ditemukan."));
        if (status == null) {
            throw new ValidationException("Status kehadiran wajib dipilih.");
        }

        Optional<AttendanceRecord> existing = recordRepository.findBySessionAndUser(sessionId, userId);
        AttendanceRecord attendanceRecord = new AttendanceRecord(
                existing.map(AttendanceRecord::getId).orElse(null),
                sessionId,
                userId,
                status,
                note != null ? note.trim() : "",
                (proofPath != null && !proofPath.isBlank()) ? proofPath : existing.map(AttendanceRecord::getProofPath).orElse(null),
                LocalDateTime.now()
        );
        attendanceRecord.setStudentNim(user.getNim());
        attendanceRecord.setStudentName(user.getFullName());
        attendanceRecord.setCourseName(session.getCourseName());
        attendanceRecord.setMeetingTitle(session.getMeetingTitle());
        return recordRepository.save(attendanceRecord);
    }

    public void deleteRecord(Integer recordId) {
        recordRepository.findById(recordId)
                .orElseThrow(() -> new EntityNotFoundException("Data absensi tidak ditemukan."));
        recordRepository.deleteById(recordId);
    }

    public List<AttendanceRecord> getAllRecords() {
        return recordRepository.findAll();
    }

    public List<AttendanceRecord> getRecordsByUser(Integer userId) {
        return recordRepository.findByUserId(userId);
    }

    public List<AttendanceRecord> getRecordsBySession(Integer sessionId) {
        return recordRepository.findBySessionId(sessionId);
    }

    public AttendanceSummary getSummary() {
        List<ClassSession> sessions = sessionRepository.findAll();
        List<AttendanceRecord> records = recordRepository.findAll();
        long openCount = sessions.stream().filter(ClassSession::isOpen).count();
        long lowCount = sessions.stream().filter(s -> {
            long hadir = records.stream()
                    .filter(r -> r.getSessionId().equals(s.getId()) && r.getStatus() == AttendanceStatus.HADIR)
                    .count();
            return hadir < s.getTargetAttendance();
        }).count();
        return new AttendanceSummary(sessions.size(), openCount, records.size(), lowCount);
    }

    public List<AiSessionSuggestion> generateAiSuggestions(String prompt) {
        if (prompt == null || prompt.isBlank()) {
            throw new ValidationException("Prompt AI wajib diisi.");
        }
        return aiService.suggestSessions(prompt.trim());
    }

    public int applyAiSuggestions(List<AiSessionSuggestion> suggestions) {
        if (suggestions == null || suggestions.isEmpty()) {
            return 0;
        }
        int applied = 0;
        LocalDate base = LocalDate.now();
        for (int i = 0; i < suggestions.size(); i++) {
            AiSessionSuggestion s = suggestions.get(i);
            ClassSession session = new ClassSession();
            session.setCourseName(s.courseName());
            session.setMeetingTitle(s.meetingTitle());
            session.setTopic(s.topic() + " — " + s.reason());
            session.setSessionDate(base.plusDays(i * 7L));
            session.setTargetAttendance(Math.max(1, s.targetAttendance()));
            session.setOpen(true);
            createSession(session);
            applied++;
        }
        return applied;
    }
}
