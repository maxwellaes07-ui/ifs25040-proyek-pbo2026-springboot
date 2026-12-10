package org.delcom.ifs25040springbootabsensi.adapter.storage;

import org.delcom.ifs25040springbootabsensi.domain.exception.DomainException;
import org.delcom.ifs25040springbootabsensi.domain.repository.IFileStorage;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

public class LocalFileStorage implements IFileStorage {
    private final Path uploadRoot;

    public LocalFileStorage(String uploadDir) {
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.uploadRoot);
        } catch (IOException e) {
            throw new DomainException("Gagal membuat direktori upload: " + uploadDir, e);
        }
    }

    @Override
    public String store(InputStream inputStream, String originalFilename) {
        try {
            String ext = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                ext = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String storedName = UUID.randomUUID() + ext;
            Path target = uploadRoot.resolve(storedName);
            Files.copy(inputStream, target, StandardCopyOption.REPLACE_EXISTING);
            return "/uploads/" + storedName;
        } catch (IOException e) {
            throw new DomainException("Gagal menyimpan file unggahan.", e);
        }
    }
}
