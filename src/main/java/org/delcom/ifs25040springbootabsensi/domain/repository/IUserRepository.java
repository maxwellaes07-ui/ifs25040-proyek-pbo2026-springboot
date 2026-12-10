package org.delcom.ifs25040springbootabsensi.domain.repository;

import org.delcom.ifs25040springbootabsensi.domain.entity.User;
import java.util.Optional;

public interface IUserRepository extends IRepository<User, Integer> {
    Optional<User> findByUsername(String username);
    void updateProfile(Integer id, String fullName, String nim, String passwordHash, String photoPath);
}
