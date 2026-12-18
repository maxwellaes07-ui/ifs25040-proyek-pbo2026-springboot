package org.delcom.ifs25040springbootabsensi.usecase;

import org.delcom.ifs25040springbootabsensi.domain.entity.Role;
import org.delcom.ifs25040springbootabsensi.domain.entity.User;
import org.delcom.ifs25040springbootabsensi.domain.exception.EntityNotFoundException;
import org.delcom.ifs25040springbootabsensi.domain.exception.ValidationException;
import org.delcom.ifs25040springbootabsensi.domain.repository.IPasswordHasher;
import org.delcom.ifs25040springbootabsensi.domain.repository.IUserRepository;

import java.util.List;
import java.util.Optional;

public class AuthUseCase {
    private final IUserRepository userRepository;
    private final IPasswordHasher passwordHasher;

    public AuthUseCase(IUserRepository userRepository, IPasswordHasher passwordHasher) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
    }

    public User register(String username, String nim, String fullName, String rawPassword, Role role) {
        if (username == null || username.isBlank()) {
            throw new ValidationException("Username wajib diisi.");
        }
        if (fullName == null || fullName.isBlank()) {
            throw new ValidationException("Nama lengkap wajib diisi.");
        }
        if (rawPassword == null || rawPassword.length() < 8) {
            throw new ValidationException("Password minimal 8 karakter.");
        }
        String normalized = username.trim().toLowerCase();
        if (userRepository.findByUsername(normalized).isPresent()) {
            throw new ValidationException("Username sudah digunakan: " + normalized);
        }
        String cleanNim = (nim == null || nim.isBlank()) ? "-" : nim.trim();
        User user = new User(
                null,
                normalized,
                cleanNim,
                passwordHasher.hash(rawPassword),
                fullName.trim(),
                role != null ? role : Role.USER,
                null
        );
        return userRepository.save(user);
    }

    public User login(String username, String rawPassword) {
        if (username == null || username.isBlank() || rawPassword == null || rawPassword.isBlank()) {
            throw new ValidationException("Username dan password wajib diisi.");
        }
        Optional<User> opt = userRepository.findByUsername(username.trim().toLowerCase());
        if (opt.isEmpty() || !passwordHasher.matches(rawPassword, opt.get().getPasswordHash())) {
            throw new ValidationException("Username atau password salah.");
        }
        return opt.get();
    }

    public void seedRootAdmin(String username, String fullName, String rawPassword, String legacyPassword) {
        if (username == null || username.isBlank()) {
            throw new ValidationException("Username admin wajib diisi.");
        }
        if (rawPassword == null || rawPassword.length() < 16) {
            throw new ValidationException("Password admin wajib memiliki minimal 16 karakter.");
        }
        String norm = username.trim().toLowerCase();
        Optional<User> existing = userRepository.findByUsername(norm);
        if (existing.isEmpty()) {
            register(norm, "DOSEN-PBO", fullName, rawPassword, Role.ADMIN);
        } else {
            User root = existing.get();
            if (root.getRole() != Role.ADMIN) {
                throw new ValidationException("Username admin seed sudah digunakan oleh akun non-admin.");
            }
            if (legacyPassword != null && !legacyPassword.isBlank()
                    && passwordHasher.matches(legacyPassword, root.getPasswordHash())) {
                String passwordHash = passwordHasher.hash(rawPassword);
                userRepository.updateProfile(
                        root.getId(), root.getFullName(), root.getNim(), passwordHash, root.getPhotoPath()
                );
                root.setPasswordHash(passwordHash);
            }
        }
    }

    public User updateProfile(Integer userId, String fullName, String nim, String newPassword, String photoPath) {
        User existing = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User tidak ditemukan."));
        if (fullName == null || fullName.isBlank()) {
            throw new ValidationException("Nama lengkap tidak boleh kosong.");
        }
        String finalHash = existing.getPasswordHash();
        if (newPassword != null && !newPassword.isBlank()) {
            if (newPassword.length() < 8) {
                throw new ValidationException("Password baru minimal 8 karakter.");
            }
            finalHash = passwordHasher.hash(newPassword);
        }
        String finalNim = (nim == null || nim.isBlank()) ? existing.getNim() : nim.trim();
        String finalPhoto = (photoPath != null && !photoPath.isBlank()) ? photoPath : existing.getPhotoPath();

        userRepository.updateProfile(userId, fullName.trim(), finalNim, finalHash, finalPhoto);
        existing.setFullName(fullName.trim());
        existing.setNim(finalNim);
        existing.setPasswordHash(finalHash);
        existing.setPhotoPath(finalPhoto);
        return existing;
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
}
