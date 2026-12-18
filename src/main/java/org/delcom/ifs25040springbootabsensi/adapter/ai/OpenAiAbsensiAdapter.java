package org.delcom.ifs25040springbootabsensi.adapter.ai;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.delcom.ifs25040springbootabsensi.domain.entity.AiSessionSuggestion;
import org.delcom.ifs25040springbootabsensi.domain.repository.IAbsensiAiService;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class OpenAiAbsensiAdapter implements IAbsensiAiService {
    private static final String CONTENT_FIELD = "content";
    private static final String DEFAULT_COURSE_NAME = "Pemrograman Berorientasi Objek";
    private static final System.Logger LOGGER = System.getLogger(OpenAiAbsensiAdapter.class.getName());

    private final String endpoint;
    private final String apiKey;
    private final String model;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public OpenAiAbsensiAdapter(String endpoint, String apiKey, String model) {
        this(endpoint, apiKey, model,
                HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build(),
                new ObjectMapper());
    }

    public OpenAiAbsensiAdapter(String endpoint, String apiKey, String model,
                                HttpClient httpClient, ObjectMapper objectMapper) {
        this.endpoint = endpoint;
        this.apiKey = apiKey;
        this.model = model;
        this.httpClient = httpClient;
        this.objectMapper = objectMapper;
    }

    @Override
    public List<AiSessionSuggestion> suggestSessions(String prompt) {
        if (apiKey == null || apiKey.isBlank()) {
            return generateOfflineSuggestions(prompt);
        }
        String systemInstruction = "Kamu adalah asisten perencana perkuliahan. Kembalikan HANYA JSON valid berbentuk array " +
                "[{\"courseName\":\"...\",\"meetingTitle\":\"...\",\"topic\":\"...\",\"targetAttendance\":50,\"reason\":\"...\"}]. " +
                "Tanpa markdown, tanpa teks tambahan.";

        Map<String, Object> payload = Map.of(
                "model", model,
                "messages", List.of(
                        Map.of("role", "system", CONTENT_FIELD, systemInstruction),
                        Map.of("role", "user", CONTENT_FIELD, prompt)
                ),
                "temperature", 0.4
        );
        String body;
        try {
            body = objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Could not serialize the AI request.", ex);
        }

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(endpoint))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .timeout(Duration.ofSeconds(20))
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpResponse<String> response;
        try {
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            LOGGER.log(System.Logger.Level.WARNING, "AI request was interrupted; using offline suggestions.", ex);
            return generateOfflineSuggestions(prompt);
        } catch (IOException ex) {
            LOGGER.log(System.Logger.Level.WARNING, "AI request failed; using offline suggestions.", ex);
            return generateOfflineSuggestions(prompt);
        }
        if (response.statusCode() != 200) {
            LOGGER.log(System.Logger.Level.WARNING,
                    "AI service returned HTTP {0}; using offline suggestions.", response.statusCode());
            return generateOfflineSuggestions(prompt);
        }
        try {
            return parseAiJsonResponse(response.body());
        } catch (JsonProcessingException | IllegalArgumentException ex) {
            LOGGER.log(System.Logger.Level.WARNING, "AI response was invalid; using offline suggestions.", ex);
            return generateOfflineSuggestions(prompt);
        }
    }

    public List<AiSessionSuggestion> parseAiJsonResponse(String rawBody) throws JsonProcessingException {
        JsonNode root = objectMapper.readTree(rawBody);
        JsonNode choices = root == null ? null : root.path("choices");
        if (choices == null || !choices.isArray() || choices.isEmpty()) {
            throw new IllegalArgumentException("AI response must contain at least one choice.");
        }
        String content = choices.get(0).path("message").path(CONTENT_FIELD).asText();
        if (content.isBlank()) {
            throw new IllegalArgumentException("AI response choice does not contain content.");
        }
        String cleaned = content.replace("```json", "").replace("```", "").trim();
        JsonNode arrayNode = objectMapper.readTree(cleaned);
        if (arrayNode == null || !arrayNode.isArray()) {
            throw new IllegalArgumentException("AI response content must be a JSON array.");
        }
        List<AiSessionSuggestion> list = new ArrayList<>();
        for (JsonNode item : arrayNode) {
            list.add(new AiSessionSuggestion(
                    item.path("courseName").asText(DEFAULT_COURSE_NAME),
                    item.path("meetingTitle").asText("Pertemuan Tambahan"),
                    item.path("topic").asText("Pendalaman Materi"),
                    item.path("targetAttendance").asInt(50),
                    item.path("reason").asText("Rekomendasi struktur AI")
            ));
        }
        return list;
    }

    private List<AiSessionSuggestion> generateOfflineSuggestions(String prompt) {
        String subject = prompt.length() > 45 ? prompt.substring(0, 45) : prompt;
        return List.of(
                new AiSessionSuggestion(
                        DEFAULT_COURSE_NAME,
                        "Pertemuan AI-1: Evaluasi Praktikum (" + subject + ")",
                        "Review studi kasus arsitektur bersih dan pengujian unit",
                        52,
                        "Meningkatkan kesiapan mahasiswa menghadapi evaluasi proyek akhir"
                ),
                new AiSessionSuggestion(
                        DEFAULT_COURSE_NAME,
                        "Pertemuan AI-2: Klinik Kode & Refactoring",
                        "Perbaikan kualitas kode, penanganan eksepsi, dan keamanan BCrypt",
                        50,
                        "Menekan tingkat ketidakhadiran pada sesi praktikum intensif"
                )
        );
    }
}
