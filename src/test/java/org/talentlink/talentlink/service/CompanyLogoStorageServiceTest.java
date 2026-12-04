package org.talentlink.talentlink.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class CompanyLogoStorageServiceTest {

    @TempDir
    Path tempDir;

    private CompanyLogoStorageService storageService;

    @BeforeEach
    void setUp() {
        storageService = new CompanyLogoStorageService(
                tempDir.toString(),
                "/uploads/company-logos"
        );
    }

    @Test
    void saveLogo_whenValidPngUnder2Mb_shouldSaveFileAndReturnUrl() throws Exception {
        byte[] content = new byte[1024]; // 1KB
        MockMultipartFile file = new MockMultipartFile(
                "logoFile",
                "logo.png",
                "image/png",
                content
        );

        String url = storageService.saveLogo(file);

        assertNotNull(url);
        assertTrue(url.startsWith("/uploads/company-logos/"));
        assertTrue(url.endsWith(".png"));

        String fileName = url.substring("/uploads/company-logos/".length());
        assertTrue(Files.exists(tempDir.resolve(fileName)));
    }

    @Test
    void saveLogo_whenExceeds2Mb_shouldThrowIllegalArgumentException() {
        byte[] tooLarge = new byte[(int) CompanyLogoStorageService.MAX_LOGO_BYTES + 1];
        MockMultipartFile file = new MockMultipartFile(
                "logoFile",
                "big-logo.png",
                "image/png",
                tooLarge
        );

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> storageService.saveLogo(file)
        );
        assertTrue(ex.getMessage().contains("2MB"));
    }

    @Test
    void saveLogo_whenUnsupportedContentType_shouldThrowIllegalArgumentException() {
        MockMultipartFile file = new MockMultipartFile(
                "logoFile",
                "logo.gif",
                "image/gif",
                new byte[]{1, 2, 3}
        );

        assertThrows(IllegalArgumentException.class, () -> storageService.saveLogo(file));
    }

    @Test
    void deleteLogoIfExists_shouldDeleteExistingFile() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "logoFile",
                "logo.jpg",
                "image/jpeg",
                new byte[]{10, 20, 30}
        );
        String url = storageService.saveLogo(file);
        String fileName = url.substring("/uploads/company-logos/".length());
        Path savedPath = tempDir.resolve(fileName);
        assertTrue(Files.exists(savedPath));

        storageService.deleteLogoIfExists(url);

        assertFalse(Files.exists(savedPath));
    }
}