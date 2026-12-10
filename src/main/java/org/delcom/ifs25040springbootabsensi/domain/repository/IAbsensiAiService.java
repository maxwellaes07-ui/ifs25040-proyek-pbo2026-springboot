package org.delcom.ifs25040springbootabsensi.domain.repository;

import org.delcom.ifs25040springbootabsensi.domain.entity.AiSessionSuggestion;
import java.util.List;

public interface IAbsensiAiService {
    List<AiSessionSuggestion> suggestSessions(String prompt);
}
