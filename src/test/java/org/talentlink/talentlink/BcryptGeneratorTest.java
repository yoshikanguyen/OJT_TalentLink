package org.talentlink.talentlink;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

class BcryptGeneratorTest {

    @Test
    void printBcryptHash() {
        String rawPassword = "123456";
        String hash = new BCryptPasswordEncoder().encode(rawPassword);
        System.out.println("BCrypt hash: " + hash);
    }
}