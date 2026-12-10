package org.delcom.ifs25040springbootabsensi.domain.repository;

import org.delcom.ifs25040springbootabsensi.domain.entity.ClassSession;

public interface IClassSessionRepository extends IRepository<ClassSession, Integer> {
    ClassSession update(ClassSession session);
}
