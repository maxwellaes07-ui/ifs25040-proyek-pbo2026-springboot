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

    public ClassSession createSession(String courseName, String meetingTitle, String topic,
                                      LocalDate sessionDate, int targetAttendance, boolean open, String bannerPath) {
        validateSessionInput(courseName, meetingTitle, topic, targetAttendance);
        ClassSession session = new ClassSession(
                null,
                courseName.trim(),
                meetingTitle.trim(),
                topic.trim(),
                sessionDate != null ? sessionDate : LocalDate.now(),
                targetAttendance,
                open,
                bannerPath,
                LocalDateTime.now()
        );
        return sessionRepository.save(session);
    }

    public ClassSession updateSession(Integer id, String courseName, String meetingTitle, String topic,
                                      LocalDate sessionDate, int targetAttendance, boolean open, String bannerPath) {
        ClassSession existing = sessionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Sesi kelas tidak ditemukan."));
        validateSessionInput(courseName, meetingTitle, topic, targetAttendance);
        existing.setCourseName(courseName.trim());
        existing.setMeetingTitle(meetingTitle.trim());
        existing.setTopic(topic.trim());
        existing.setSessionDate(sessionDate != null ? sessionDate : existing.getSessionDate());
        existing.setTargetAttendance(targetAttendance);
        existing.setOpen(open);
        if (bannerPath != null && !bannerPath.isBlank()) {
            existing.setBannerPath(bannerPath);
        }
        existing.setUpdatedAt(LocalDateTime.now());
        return sessionRepository.update(existing);
    }

    private void validateSessionInput(String courseName, String meetingTitle, String topic, int targetAttendance) {
        if (courseName == null || courseName.isBlank()) {
            throw new ValidationException("Nama mata kuliah wajib diisi.");
        }
        if (meetingTitle == null || meetingTitle.isBlank()) {
            throw new ValidationException("Judul pertemuan wajib diisi.");
        }
        if (topic == null || topic.isBlank()) {
            throw new ValidationException("Topik bahasan wajib diisi.");
        }
        if (targetAttendance < 0) {
            throw new ValidationException("Target kehadiran minimal 0.");
        }
    }

    public void deleteSession(Integer id) {
        sessionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Sesi kelas tidak ditemukan."));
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
                .orElseThrow(() -> new EntityNotFoundException("Sesi kelas tidak ditemukan."));
        if (!session.isOpen() && !bypassClosed) {
            throw new ValidationException("Sesi absensi sudah ditutup (" + session.getMeetingTitle() + ").");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("Mahasiswa tidak ditemukan."));
        if (status == null) {
            throw new ValidationException("Status kehadiran wajib dipilih.");
        }

        Optional<AttendanceRecord> existing = recordRepository.findBySessionAndUser(sessionId, userId);
        AttendanceRecord record = new AttendanceRecord(
                existing.map(AttendanceRecord::getId).orElse(null),
                sessionId,
                userId,
                status,
                note != null ? note.trim() : "",
                (proofPath != null && !proofPath.isBlank()) ? proofPath : existing.map(AttendanceRecord::getProofPath).orElse(null),
                LocalDateTime.now()
        );
        record.setStudentNim(user.getNim());
        record.setStudentName(user.getFullName());
        record.setCourseName(session.getCourseName());
        record.setMeetingTitle(session.getMeetingTitle());
        return recordRepository.save(record);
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
            createSession(
                    s.courseName(),
                    s.meetingTitle(),
                    s.topic() + " — " + s.reason(),
                    base.plusDays(i * 7L),
                    Math.max(1, s.targetAttendance()),
                    true,
                    null
            );
            applied++;
        }
        return applied;
    }
}
