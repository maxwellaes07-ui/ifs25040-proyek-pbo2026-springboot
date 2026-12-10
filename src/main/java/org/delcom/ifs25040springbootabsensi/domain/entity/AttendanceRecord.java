package org.delcom.ifs25040springbootabsensi.domain.entity;

import java.time.LocalDateTime;

public class AttendanceRecord {
    private Integer id;
    private Integer sessionId;
    private Integer userId;
    private AttendanceStatus status;
    private String note;
    private String proofPath;
    private LocalDateTime createdAt;

    // Joined display attributes
    private String studentNim;
    private String studentName;
    private String courseName;
    private String meetingTitle;

    public AttendanceRecord() {}

    public AttendanceRecord(Integer id, Integer sessionId, Integer userId, AttendanceStatus status,
                            String note, String proofPath, LocalDateTime createdAt) {
        this.id = id;
        this.sessionId = sessionId;
        this.userId = userId;
        this.status = status;
        this.note = note;
        this.proofPath = proofPath;
        this.createdAt = createdAt;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getSessionId() { return sessionId; }
    public void setSessionId(Integer sessionId) { this.sessionId = sessionId; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public AttendanceStatus getStatus() { return status; }
    public void setStatus(AttendanceStatus status) { this.status = status; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public String getProofPath() { return proofPath; }
    public void setProofPath(String proofPath) { this.proofPath = proofPath; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public String getStudentNim() { return studentNim; }
    public void setStudentNim(String studentNim) { this.studentNim = studentNim; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }
    public String getMeetingTitle() { return meetingTitle; }
    public void setMeetingTitle(String meetingTitle) { this.meetingTitle = meetingTitle; }
}
