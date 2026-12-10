package org.delcom.ifs25040springbootabsensi.adapter.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.delcom.ifs25040springbootabsensi.domain.entity.AiSessionSuggestion;
import org.delcom.ifs25040springbootabsensi.domain.repository.IAbsensiAiService;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class OpenAiAbsensiAdapter implements IAbsensiAiService {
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
        try {
            String systemInstruction = "Kamu adalah asisten perencana perkuliahan. Kembalikan HANYA JSON valid berbentuk array " +
                    "[{\"courseName\":\"...\",\"meetingTitle\":\"...\",\"topic\":\"...\",\"targetAttendance\":50,\"reason\":\"...\"}]. " +
                    "Tanpa markdown, tanpa teks tambahan.";

            Map<String, Object> payload = Map.of(
                    "model", model,
                    "messages", List.of(
                            Map.of("role", "system", "content", systemInstruction),
                            Map.of("role", "user", "content", prompt)
                    ),
                    "temperature", 0.4
            );
            String body = objectMapper.writeValueAsString(payload);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(endpoint))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey)
                    .timeout(Duration.ofSeconds(20))
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                return parseAiJsonResponse(response.body());
            }
        } catch (Exception ignored) {
            // Fallback deterministik jika endpoint AI tidak terjangkau
        }
        return generateOfflineSuggestions(prompt);
    }

    public List<AiSessionSuggestion> parseAiJsonResponse(String rawBody) throws Exception {
        JsonNode root = objectMapper.readTree(rawBody);
        String content = root.path("choices").get(0).path("message").path("content").asText();
        String cleaned = content.replace("```json", "").replace("```", "").trim();
        JsonNode arrayNode = objectMapper.readTree(cleaned);
        List<AiSessionSuggestion> list = new ArrayList<>();
        for (JsonNode item : arrayNode) {
            list.add(new AiSessionSuggestion(
                    item.path("courseName").asText("Pemrograman Berorientasi Objek"),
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
                        "Pemrograman Berorientasi Objek",
                        "Pertemuan AI-1: Evaluasi Praktikum (" + subject + ")",
                        "Review studi kasus arsitektur bersih dan pengujian unit",
                        52,
                        "Meningkatkan kesiapan mahasiswa menghadapi evaluasi proyek akhir"
                ),
                new AiSessionSuggestion(
                        "Pemrograman Berorientasi Objek",
                        "Pertemuan AI-2: Klinik Kode & Refactoring",
                        "Perbaikan kualitas kode, penanganan eksepsi, dan keamanan BCrypt",
                        50,
                        "Menekan tingkat ketidakhadiran pada sesi praktikum intensif"
                )
        );
    }
}
