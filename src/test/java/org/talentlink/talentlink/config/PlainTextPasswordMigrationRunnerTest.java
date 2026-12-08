package org.talentlink.talentlink.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import org.talentlink.talentlink.entity.User;
import org.talentlink.talentlink.repository.UserRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PlainTextPasswordMigrationRunnerTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private PlainTextPasswordMigrationRunner runner;

    @Test
    void run_whenFlagEnabled_shouldHashOnlyPlainTextAndKeepExistingBcrypt() {
        ReflectionTestUtils.setField(runner, "migratePlainPasswords", true);

        String existingBcrypt = new BCryptPasswordEncoder().encode("alreadyHashed123");
        String plainPassword = "plainPassword123";
        String expectedEncodedPlain = "$2a$10$encodedPlainPasswordHashValueForTestingOnly1234567890";

        User bcryptUser = new User();
        bcryptUser.setId(1L);
        bcryptUser.setEmail("bcrypt@example.com");
        bcryptUser.setPasswordHash(existingBcrypt);

        User plainUser = new User();
        plainUser.setId(2L);
        plainUser.setEmail("plain@example.com");
        plainUser.setPasswordHash(plainPassword);

        User blankUser = new User();
        blankUser.setId(3L);
        blankUser.setEmail("blank@example.com");
        blankUser.setPasswordHash("   ");

        when(userRepository.findAll()).thenReturn(List.of(bcryptUser, plainUser, blankUser));
        when(passwordEncoder.encode(plainPassword)).thenReturn(expectedEncodedPlain);

        runner.run(null);

        assertEquals(existingBcrypt, bcryptUser.getPasswordHash());
        assertEquals(expectedEncodedPlain, plainUser.getPasswordHash());
        assertNotEquals(plainPassword, plainUser.getPasswordHash());
        assertTrue(plainUser.getPasswordHash().startsWith("$2a$"));
        assertEquals("   ", blankUser.getPasswordHash());

        verify(passwordEncoder).encode(plainPassword);
        verify(passwordEncoder, never()).encode(existingBcrypt);
        verify(userRepository).saveAll(anyList());
    }

    @Test
    void run_whenAllPasswordsAlreadyBcrypt_shouldNotEncodeOrSave() {
        ReflectionTestUtils.setField(runner, "migratePlainPasswords", true);

        String existingBcrypt = new BCryptPasswordEncoder().encode("secret123");
        User user = new User();
        user.setId(1L);
        user.setEmail("user@example.com");
        user.setPasswordHash(existingBcrypt);

        when(userRepository.findAll()).thenReturn(List.of(user));

        runner.run(null);

        assertEquals(existingBcrypt, user.getPasswordHash());
        verify(passwordEncoder, never()).encode(org.mockito.ArgumentMatchers.anyString());
        verify(userRepository, never()).saveAll(anyList());
    }

    @Test
    void run_whenFlagDisabled_shouldDoNothing() {
        ReflectionTestUtils.setField(runner, "migratePlainPasswords", false);

        runner.run(null);

        verify(userRepository, never()).findAll();
        verify(userRepository, never()).saveAll(anyList());
    }
}