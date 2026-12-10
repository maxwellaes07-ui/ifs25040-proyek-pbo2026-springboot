package org.delcom.ifs25040springbootabsensi.domain.entity;

public class User {
    private Integer id;
    private String username;
    private String nim;
    private String passwordHash;
    private String fullName;
    private Role role;
    private String photoPath;

    public User() {}

    public User(Integer id, String username, String nim, String passwordHash, String fullName, Role role, String photoPath) {
        this.id = id;
        this.username = username;
        this.nim = nim;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.role = role;
        this.photoPath = photoPath;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getNim() { return nim; }
    public void setNim(String nim) { this.nim = nim; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public String getPhotoPath() { return photoPath; }
    public void setPhotoPath(String photoPath) { this.photoPath = photoPath; }
}
