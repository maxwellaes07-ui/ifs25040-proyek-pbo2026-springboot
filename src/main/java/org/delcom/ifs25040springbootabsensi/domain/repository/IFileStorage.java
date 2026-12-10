package org.delcom.ifs25040springbootabsensi.domain.repository;

import java.io.InputStream;

public interface IFileStorage {
    String store(InputStream inputStream, String originalFilename);
}
