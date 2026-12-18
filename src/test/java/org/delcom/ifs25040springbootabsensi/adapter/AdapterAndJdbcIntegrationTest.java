package org.delcom.ifs25040springbootabsensi.adapter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.delcom.ifs25040springbootabsensi.adapter.ai.OpenAiAbsensiAdapter;
import org.delcom.ifs25040springbootabsensi.adapter.repository.JdbcAttendanceRecordRepository;
import org.delcom.ifs25040springbootabsensi.adapter.repository.JdbcClassSessionRepository;
import org.delcom.ifs25040springbootabsensi.adapter.repository.JdbcUserRepository;
import org.delcom.ifs25040springbootabsensi.adapter.storage.BCryptPasswordHasher;
import org.delcom.ifs25040springbootabsensi.adapter.storage.LocalFileStorage;
import org.delcom.ifs25040springbootabsensi.config.DatabaseInitializer;
import org.delcom.ifs25040springbootabsensi.config.DotenvLoader;
import org.delcom.ifs25040springbootabsensi.domain.entity.*;
import org.delcom.ifs25040springbootabsensi.domain.exception.DomainException;
import org.delcom.ifs25040springbootabsensi.domain.repository.IAttendanceRecordRepository;
import org.delcom.ifs25040springbootabsensi.domain.repository.IClassSessionRepository;
import org.delcom.ifs25040springbootabsensi.domain.repository.IUserRepository;
import org.delcom.ifs25040springbootabsensi.usecase.AbsensiUseCase;
import org.delcom.ifs25040springbootabsensi.usecase.AuthUseCase;
import org.delcom.ifs25040springbootabsensi.usecase.SeedDataUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AdapterAndJdbcIntegrationTest {

    private JdbcTemplate jdbcTemplate;
    private JdbcUserRepository userRepo;
    private JdbcClassSessionRepository sessionRepo;
    private JdbcAttendanceRecordRepository recordRepo;

    @BeforeEach
    void setUp() {
        DriverManagerDataSource ds = new DriverManagerDataSource();
        ds.setDriverClassName("org.h2.Driver");
        ds.setUrl("jdbc:h2:mem:db_" + System.nanoTime() + ";MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1");
        ds.setUsername("sa");
        ds.setPassword("");

        jdbcTemplate = new JdbcTemplate(ds);
        DatabaseInitializer.initSchema(jdbcTemplate);
        userRepo = new JdbcUserRepository(jdbcTemplate);
        sessionRepo = new JdbcClassSessionRepository(jdbcTemplate);
        recordRepo = new JdbcAttendanceRecordRepository(jdbcTemplate);
    }

    @Test
    void testJdbcRepositoriesAndSeedData() {
        AuthUseCase auth = new AuthUseCase(userRepo, new BCryptPasswordHasher());
        OpenAiAbsensiAdapter ai = new OpenAiAbsensiAdapter("http://localhost", "", "gpt-4o-mini");
        AbsensiUseCase absensi = new AbsensiUseCase(sessionRepo, recordRepo, userRepo, ai);
        SeedDataUseCase seeder = new SeedDataUseCase(auth, absensi, userRepo, sessionRepo, recordRepo);

        seeder.seedIfEmpty(
                "admin", "Dosen PBO", "integration-root-secret-2026", true, "integration-student-test-pass", ""
        );
        // Idempotent second call
        seeder.seedIfEmpty(
                "admin", "Dosen PBO", "integration-root-secret-2026", true, "integration-student-test-pass", ""
        );

        assertEquals(57, userRepo.findAll().size());
        assertEquals(4, sessionRepo.findAll().size());
        assertEquals(224, recordRepo.findAll().size());

        User u = userRepo.findByUsername("11s25040").orElseThrow();
        assertTrue(userRepo.findById(u.getId()).isPresent());
        userRepo.updateProfile(u.getId(), "Maxwell A. E. Simbolon", "11S25040", u.getPasswordHash(), "/uploads/u.png");
        assertEquals("Maxwell A. E. Simbolon", userRepo.findById(u.getId()).orElseThrow().getFullName());

        ClassSession s = sessionRepo.findAll().get(0);
        s.setMeetingTitle("Updated Title");
        sessionRepo.update(s);
        assertEquals("Updated Title", sessionRepo.findById(s.getId()).orElseThrow().getMeetingTitle());

        List<AttendanceRecord> userRecs = recordRepo.findByUserId(u.getId());
        assertEquals(4, userRecs.size());
        AttendanceRecord firstRec = userRecs.get(0);
        assertTrue(recordRepo.findById(firstRec.getId()).isPresent());
        firstRec.setStatus(AttendanceStatus.HADIR);
        firstRec.setNote("Verified");
        recordRepo.save(firstRec);
        assertEquals("Verified", recordRepo.findById(firstRec.getId()).orElseThrow().getNote());

        recordRepo.deleteById(firstRec.getId());
        assertTrue(recordRepo.findById(firstRec.getId()).isEmpty());

        sessionRepo.deleteById(s.getId());
        assertTrue(sessionRepo.findById(s.getId()).isEmpty());

        userRepo.deleteById(u.getId());
        assertTrue(userRepo.findById(u.getId()).isEmpty());
    }

    @Test
    void testSeederSkipsDemoAccountsOutsideDemoMode() {
        AuthUseCase auth = new AuthUseCase(userRepo, new BCryptPasswordHasher());
        OpenAiAbsensiAdapter ai = new OpenAiAbsensiAdapter("http://localhost", "", "gpt-4o-mini");
        AbsensiUseCase absensi = new AbsensiUseCase(sessionRepo, recordRepo, userRepo, ai);
        SeedDataUseCase seeder = new SeedDataUseCase(auth, absensi, userRepo, sessionRepo, recordRepo);

        seeder.seedIfEmpty("admin", "Dosen PBO", "production-root-secret-2026", false, "", "");

        assertEquals(1, userRepo.findAll().size());
        assertEquals("admin", userRepo.findAll().get(0).getUsername());
        assertTrue(sessionRepo.findAll().isEmpty());
        assertTrue(recordRepo.findAll().isEmpty());
        assertThrows(
                IllegalArgumentException.class,
                () -> seeder.seedIfEmpty("admin", "Dosen PBO", "production-root-secret-2026", true, "short", "")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> seeder.seedIfEmpty("admin", "Dosen PBO", "production-root-secret-2026", true, null, "")
        );
    }

    @Test
    void testLocalFileStorageAndDotenv(@TempDir Path tempDir) throws Exception {
        LocalFileStorage storage = new LocalFileStorage(tempDir.resolve("uploads").toString());
        String stored1 = storage.store(new ByteArrayInputStream("abc".getBytes(StandardCharsets.UTF_8)), "bukti.png");
        String stored2 = storage.store(new ByteArrayInputStream("abc".getBytes(StandardCharsets.UTF_8)), "noext");
        String stored3 = storage.store(new ByteArrayInputStream("abc".getBytes(StandardCharsets.UTF_8)), null);
        assertTrue(stored1.endsWith(".png"));
        assertTrue(stored2.startsWith("/uploads/"));
        assertTrue(stored3.startsWith("/uploads/"));

        InputStream brokenStream = new InputStream() {
            @Override
            public int read() throws IOException {
                throw new IOException("disk full");
            }
        };
        assertThrows(DomainException.class, () -> storage.store(brokenStream, "fail.png"));

        Path blockingFile = tempDir.resolve("not_a_dir");
        Files.writeString(blockingFile, "x");
        assertThrows(DomainException.class, () -> new LocalFileStorage(blockingFile.toString()));

        // DotenvLoader coverage
        DotenvLoader.loadIfPresent(null);
        DotenvLoader.loadIfPresent(tempDir.resolve("missing.env"));
        Path envFile = tempDir.resolve(".env");
        System.setProperty("TEST_PRESET", "keep");
        Files.writeString(envFile, """

                # comment
                INVALID_LINE
                TEST_CUSTOM_KEY="hello_world"
                TEST_SINGLE='single'
                TEST_UNQUOTED=plain
                TEST_UNCLOSED="leading
                TEST_ENDING=trailing"
                TEST_SINGLE_UNCLOSED='leading
                TEST_EMPTY=
                TEST_PRESET=replace
                """);
        DotenvLoader.loadIfPresent(envFile);
        assertEquals("hello_world", System.getProperty("TEST_CUSTOM_KEY"));
        assertEquals("single", System.getProperty("TEST_SINGLE"));
        assertEquals("plain", System.getProperty("TEST_UNQUOTED"));
        assertEquals("\"leading", System.getProperty("TEST_UNCLOSED"));
        assertEquals("trailing\"", System.getProperty("TEST_ENDING"));
        assertEquals("'leading", System.getProperty("TEST_SINGLE_UNCLOSED"));
        assertNull(System.getProperty("TEST_EMPTY"));
        assertEquals("keep", System.getProperty("TEST_PRESET"));
        String environmentKey = System.getenv().keySet().stream()
                .filter(key -> System.getProperty(key) == null)
                .findFirst()
                .orElseThrow();
        Files.writeString(envFile, environmentKey + "=should-not-override");
        DotenvLoader.loadIfPresent(envFile);
        assertNull(System.getProperty(environmentKey));
        assertThrows(UncheckedIOException.class, () -> DotenvLoader.loadIfPresent(tempDir));
        System.clearProperty("TEST_CUSTOM_KEY");
        System.clearProperty("TEST_SINGLE");
        System.clearProperty("TEST_UNQUOTED");
        System.clearProperty("TEST_UNCLOSED");
        System.clearProperty("TEST_ENDING");
        System.clearProperty("TEST_SINGLE_UNCLOSED");
        System.clearProperty("TEST_EMPTY");
        System.clearProperty("TEST_PRESET");
    }

    @Test
    @SuppressWarnings("unchecked")
    void testOpenAiAdapterSuccessErrorAndFallback() throws Exception {
        HttpClient mockClient = mock(HttpClient.class);
        HttpResponse<String> okResponse = mock(HttpResponse.class);
        when(okResponse.statusCode()).thenReturn(200);
        String aiContent = """
                [{"courseName":"PBO","meetingTitle":"M9","topic":"Testing","targetAttendance":55,"reason":"AI"}]
                """.trim();
        String formattedContent = """
                ```json
                %s
                ```
                """.formatted(aiContent).trim();
        String responseBody = new ObjectMapper().writeValueAsString(Map.of(
                "choices", List.of(Map.of(
                        "message", Map.of("content", formattedContent)
                ))
        ));
        when(okResponse.body()).thenReturn(responseBody);
        when(mockClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(okResponse);

        OpenAiAbsensiAdapter adapter = new OpenAiAbsensiAdapter("https://api.openai.com/v1/chat/completions", "sk-test", "gpt-4o-mini", mockClient, new ObjectMapper());
        List<AiSessionSuggestion> res = adapter.suggestSessions("Buatkan sesi testing");
        assertEquals(1, res.size());
        assertEquals("M9", res.get(0).meetingTitle());

        // Non-200 fallback
        when(okResponse.statusCode()).thenReturn(500);
        List<AiSessionSuggestion> fallback500 = adapter.suggestSessions("Prompt panjang lebih dari empat puluh lima karakter untuk uji potong string");
        assertEquals(2, fallback500.size());

        // Exception fallback
        when(mockClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenThrow(new IOException("timeout"));
        List<AiSessionSuggestion> fallbackErr = adapter.suggestSessions("Short");
        assertEquals(2, fallbackErr.size());

        // Null apiKey fallback
        OpenAiAbsensiAdapter noKeyAdapter = new OpenAiAbsensiAdapter("https://api.openai.com/v1/chat/completions", null, "gpt-4o-mini");
        assertEquals(2, noKeyAdapter.suggestSessions("Test").size());
        OpenAiAbsensiAdapter blankKeyAdapter = new OpenAiAbsensiAdapter("https://api.openai.com/v1/chat/completions", "", "gpt-4o-mini");
        assertEquals(2, blankKeyAdapter.suggestSessions("Test").size());
    }

    @Test
    void testOpenAiAdapterRestoresInterruptStatus() throws Exception {
        HttpClient mockClient = mock(HttpClient.class);
        when(mockClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenThrow(new InterruptedException("request cancelled"));
        OpenAiAbsensiAdapter adapter = new OpenAiAbsensiAdapter(
                "https://api.openai.com/v1/chat/completions", "sk-test", "gpt-4o-mini", mockClient, new ObjectMapper()
        );

        try {
            assertEquals(2, adapter.suggestSessions("Testing interruption").size());
            assertTrue(Thread.currentThread().isInterrupted());
        } finally {
            Thread.interrupted();
        }
    }

    @Test
    void testOpenAiAdapterHandlesSerializationAndInvalidResponses() throws Exception {
        ObjectMapper brokenMapper = mock(ObjectMapper.class);
        when(brokenMapper.writeValueAsString(any()))
                .thenThrow(new JsonProcessingException("serialization failed") {});
        OpenAiAbsensiAdapter serializationFailure = new OpenAiAbsensiAdapter(
                "https://api.openai.com/v1/chat/completions", "sk-test", "gpt-4o-mini", mock(HttpClient.class), brokenMapper
        );
        assertThrows(IllegalStateException.class, () -> serializationFailure.suggestSessions("Testing serialization"));

        HttpClient mockClient = mock(HttpClient.class);
        HttpResponse<String> response = mock(HttpResponse.class);
        when(response.statusCode()).thenReturn(200);
        when(mockClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(response);
        OpenAiAbsensiAdapter adapter = new OpenAiAbsensiAdapter(
                "https://api.openai.com/v1/chat/completions", "sk-test", "gpt-4o-mini", mockClient, new ObjectMapper()
        );
        when(response.body()).thenReturn("not JSON");
        assertEquals(2, adapter.suggestSessions("Testing malformed JSON").size());
        when(response.body()).thenReturn("""
                {"choices":[{"message":{"content":"{}"}}]}
                """);
        assertEquals(2, adapter.suggestSessions("Testing malformed response shape").size());
        assertThrows(IllegalArgumentException.class, () -> adapter.parseAiJsonResponse(""));
        assertThrows(IllegalArgumentException.class, () -> adapter.parseAiJsonResponse("{\"choices\":[]}"));
        assertThrows(IllegalArgumentException.class, () -> adapter.parseAiJsonResponse("{\"choices\":\"invalid\"}"));
        assertThrows(
                IllegalArgumentException.class,
                () -> adapter.parseAiJsonResponse("{\"choices\":[{\"message\":{\"content\":\" \"}}]}")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> adapter.parseAiJsonResponse("{\"choices\":[{\"message\":{\"content\":\"```json\\n```\"}}]}")
        );
    }

    @Test
    void testSeedSkipsExistingAttendanceRecords() {
        IUserRepository users = mock(IUserRepository.class);
        IClassSessionRepository sessions = mock(IClassSessionRepository.class);
        IAttendanceRecordRepository records = mock(IAttendanceRecordRepository.class);
        User admin = new User(1, "admin", "-", "hash", "Admin", Role.ADMIN, null);
        when(users.findByUsername(any(String.class))).thenReturn(Optional.of(admin));
        when(users.findById(any(Integer.class))).thenReturn(Optional.of(admin));
        when(sessions.findAll()).thenReturn(List.of());

        Map<Integer, ClassSession> sessionStore = new HashMap<>();
        AtomicInteger sessionId = new AtomicInteger(1);
        when(sessions.save(any(ClassSession.class))).thenAnswer(invocation -> {
            ClassSession session = invocation.getArgument(0);
            session.setId(sessionId.getAndIncrement());
            sessionStore.put(session.getId(), session);
            return session;
        });
        when(sessions.findById(any(Integer.class))).thenAnswer(invocation ->
                Optional.ofNullable(sessionStore.get(invocation.getArgument(0))));
        when(records.findBySessionAndUser(any(Integer.class), any(Integer.class)))
                .thenReturn(Optional.of(new AttendanceRecord(1, 1, 1, AttendanceStatus.HADIR, "", null, LocalDateTime.now())));

        AuthUseCase auth = new AuthUseCase(users, new BCryptPasswordHasher());
        AbsensiUseCase absensi = new AbsensiUseCase(sessions, records, users, prompt -> List.of());
        SeedDataUseCase seedData = new SeedDataUseCase(auth, absensi, users, sessions, records);
        seedData.seedIfEmpty(
                "admin", "Admin", "integration-root-secret-2026", true, "integration-student-test-pass", ""
        );

        verify(records, times(56 * 4))
                .findBySessionAndUser(any(Integer.class), any(Integer.class));
        verify(records, never()).save(any(AttendanceRecord.class));
    }
}
