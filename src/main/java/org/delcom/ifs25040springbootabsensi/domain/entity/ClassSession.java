package org.delcom.ifs25040springbootabsensi.domain.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class ClassSession {
    private Integer id;
    private String courseName;
    private String meetingTitle;
    private String topic;
    private LocalDate sessionDate;
    private int targetAttendance;
    private boolean open;
    private String bannerPath;
    private LocalDateTime updatedAt;

    public ClassSession() {
        // Required to create mutable session drafts before their fields are populated.
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }
    public String getMeetingTitle() { return meetingTitle; }
    public void setMeetingTitle(String meetingTitle) { this.meetingTitle = meetingTitle; }
    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }
    public LocalDate getSessionDate() { return sessionDate; }
    public void setSessionDate(LocalDate sessionDate) { this.sessionDate = sessionDate; }
    public int getTargetAttendance() { return targetAttendance; }
    public void setTargetAttendance(int targetAttendance) { this.targetAttendance = targetAttendance; }
    public boolean isOpen() { return open; }
    public void setOpen(boolean open) { this.open = open; }
    public String getBannerPath() { return bannerPath; }
    public void setBannerPath(String bannerPath) { this.bannerPath = bannerPath; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
