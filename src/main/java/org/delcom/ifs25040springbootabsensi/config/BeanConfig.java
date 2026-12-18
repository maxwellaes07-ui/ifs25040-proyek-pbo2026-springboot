package org.delcom.ifs25040springbootabsensi.config;

import org.delcom.ifs25040springbootabsensi.adapter.ai.OpenAiAbsensiAdapter;
import org.delcom.ifs25040springbootabsensi.adapter.presenter.AbsensiPresenter;
import org.delcom.ifs25040springbootabsensi.adapter.repository.JdbcAttendanceRecordRepository;
import org.delcom.ifs25040springbootabsensi.adapter.repository.JdbcClassSessionRepository;
import org.delcom.ifs25040springbootabsensi.adapter.repository.JdbcUserRepository;
import org.delcom.ifs25040springbootabsensi.adapter.storage.BCryptPasswordHasher;
import org.delcom.ifs25040springbootabsensi.adapter.storage.LocalFileStorage;
import org.delcom.ifs25040springbootabsensi.domain.repository.*;
import org.delcom.ifs25040springbootabsensi.usecase.AbsensiUseCase;
import org.delcom.ifs25040springbootabsensi.usecase.AuthUseCase;
import org.delcom.ifs25040springbootabsensi.usecase.SeedDataUseCase;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import java.nio.file.Paths;

@Configuration
public class BeanConfig {

    static {
        DotenvLoader.loadIfPresent(Paths.get(".env"));
    }

    @Bean
    public IPasswordHasher passwordHasher() {
        return new BCryptPasswordHasher();
    }

    @Bean
    public IFileStorage fileStorage(@Value("${UPLOAD_DIR:uploads}") String uploadDir) {
        return new LocalFileStorage(uploadDir);
    }

    @Bean
    public IUserRepository userRepository(JdbcTemplate jdbcTemplate) {
        return new JdbcUserRepository(jdbcTemplate);
    }

    @Bean
    public IClassSessionRepository classSessionRepository(JdbcTemplate jdbcTemplate) {
        return new JdbcClassSessionRepository(jdbcTemplate);
    }

    @Bean
    public IAttendanceRecordRepository attendanceRecordRepository(JdbcTemplate jdbcTemplate) {
        return new JdbcAttendanceRecordRepository(jdbcTemplate);
    }

    @Bean
    public IAbsensiAiService absensiAiService(
            @Value("${OPENAI_ENDPOINT:https://api.openai.com/v1/chat/completions}") String endpoint,
            @Value("${OPENAI_KEY:}") String apiKey,
            @Value("${OPENAI_MODEL:gpt-4o-mini}") String model) {
        return new OpenAiAbsensiAdapter(endpoint, apiKey, model);
    }

    @Bean
    public AbsensiPresenter absensiPresenter() {
        return new AbsensiPresenter();
    }

    @Bean
    public AuthUseCase authUseCase(IUserRepository userRepository, IPasswordHasher passwordHasher) {
        return new AuthUseCase(userRepository, passwordHasher);
    }

    @Bean
    public AbsensiUseCase absensiUseCase(IClassSessionRepository sessionRepository,
                                         IAttendanceRecordRepository recordRepository,
                                         IUserRepository userRepository,
                                         IAbsensiAiService aiService) {
        return new AbsensiUseCase(sessionRepository, recordRepository, userRepository, aiService);
    }

    @Bean
    public SeedDataUseCase seedDataUseCase(AuthUseCase authUseCase,
                                           AbsensiUseCase absensiUseCase,
                                           IUserRepository userRepository,
                                           IClassSessionRepository sessionRepository,
                                           IAttendanceRecordRepository recordRepository) {
        return new SeedDataUseCase(authUseCase, absensiUseCase, userRepository, sessionRepository, recordRepository);
    }

    @Bean
    public CommandLineRunner startupRunner(JdbcTemplate jdbcTemplate,
                                           SeedDataUseCase seedDataUseCase,
                                           @Value("${ROOT_USERNAME:admin}") String rootUser,
                                           @Value("${ROOT_NAME:Dosen Pengampu PBO}") String rootName,
                                           @Value("${app.root-password:}") String rootPass,
                                           @Value("${app.seed-demo-data:false}") boolean seedDemoData,
                                           @Value("${app.seed-demo-student-password:}") String demoStudentPassword,
                                           @Value("${app.legacy-root-password:}") String legacyRootPassword) {
        return args -> {
            DatabaseInitializer.initSchema(jdbcTemplate);
            seedDataUseCase.seedIfEmpty(
                    rootUser, rootName, rootPass, seedDemoData, demoStudentPassword, legacyRootPassword
            );
        };
    }
}
