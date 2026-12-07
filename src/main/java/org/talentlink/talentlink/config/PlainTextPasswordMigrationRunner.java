package org.talentlink.talentlink.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.talentlink.talentlink.entity.User;
import org.talentlink.talentlink.repository.UserRepository;

import java.util.List;
import java.util.regex.Pattern;

@Slf4j
@Component
@RequiredArgsConstructor
public class PlainTextPasswordMigrationRunner implements ApplicationRunner {

    private static final Pattern BCRYPT_PATTERN =
            Pattern.compile("^\\$2[aby]\\$\\d{2}\\$[./A-Za-z0-9]{53}$");

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.security.migrate-plain-passwords:false}")
    private boolean migratePlainPasswords;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!migratePlainPasswords) {
            return;
        }

        List<User> users = userRepository.findAll();
        int migratedCount = 0;

        for (User user : users) {
            String currentPassword = user.getPasswordHash();
            if (currentPassword == null || currentPassword.isBlank()) {
                continue;
            }
            if (!BCRYPT_PATTERN.matcher(currentPassword).matches()) {
                user.setPasswordHash(passwordEncoder.encode(currentPassword));
                migratedCount++;
            }
        }

        if (migratedCount > 0) {
            userRepository.saveAll(users);
            log.info("Đã tự động mã hóa BCrypt cho {} tài khoản có mật khẩu plain-text.", migratedCount);
        }
    }
}