package org.delcom.ifs25040springbootabsensi.adapter.repository;

import org.junit.jupiter.api.Test;
import org.springframework.jdbc.support.KeyHolder;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GeneratedKeySupportTest {
    @Test
    void extractsNumericId() {
        KeyHolder keyHolder = mock(KeyHolder.class);
        when(keyHolder.getKeys()).thenReturn(Map.of("id", 42));

        assertEquals(42, GeneratedKeySupport.requiredId(keyHolder, "user").intValue());
    }

    @Test
    void rejectsNullKeyMap() {
        KeyHolder keyHolder = mock(KeyHolder.class);
        when(keyHolder.getKeys()).thenReturn(null);

        assertThrows(IllegalStateException.class, () -> GeneratedKeySupport.requiredId(keyHolder, "user"));
    }

    @Test
    void rejectsMissingOrNonNumericId() {
        KeyHolder keyHolder = mock(KeyHolder.class);
        when(keyHolder.getKeys()).thenReturn(Map.of("generated", 42));
        assertThrows(IllegalStateException.class, () -> GeneratedKeySupport.requiredId(keyHolder, "user"));

        when(keyHolder.getKeys()).thenReturn(Map.of("id", "invalid"));
        assertThrows(IllegalStateException.class, () -> GeneratedKeySupport.requiredId(keyHolder, "user"));
    }
}
