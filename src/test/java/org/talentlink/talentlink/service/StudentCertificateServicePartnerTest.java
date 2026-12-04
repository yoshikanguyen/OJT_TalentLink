package org.talentlink.talentlink.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.talentlink.talentlink.entity.StudentCertificate;
import org.talentlink.talentlink.entity.StudentProfile;
import org.talentlink.talentlink.entity.User;
import org.talentlink.talentlink.repository.StudentCertificateRepository;
import org.talentlink.talentlink.repository.StudentProfileRepository;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentCertificateServicePartnerTest {

    @Mock
    private StudentCertificateRepository certificateRepository;

    @Mock
    private StudentProfileRepository studentProfileRepository;

    @Mock
    private CertificateStorageService storageService;

    @Mock
    private ProfileService profileService;

    @InjectMocks
    private StudentCertificateService studentCertificateService;

    private Authentication partnerAuth() {
        return new UsernamePasswordAuthenticationToken(
                "partner@company.com",
                "N/A",
                List.of(new SimpleGrantedAuthority("ROLE_PARTNER"))
        );
    }

    private StudentCertificate buildCertificate(Long certId, Long studentProfileId) {
        return StudentCertificate.builder()
                .id(certId)
                .studentProfileId(studentProfileId)
                .storedFileName("stored-cert.pdf")
                .originalFileName("certificate.pdf")
                .contentType("application/pdf")
                .fileSizeBytes(1024L)
                .build();
    }

    private StudentProfile buildProfile(Long profileId, String privacyStatus, boolean active) {
        User user = new User();
        user.setId(100L);
        user.setIsActive(active);

        StudentProfile profile = new StudentProfile();
        profile.setId(profileId);
        profile.setPrivacyStatus(privacyStatus);
        profile.setUser(user);
        return profile;
    }

    @Test
    void getCertificateFileForViewer_whenPartnerAndProfilePublicActive_shouldAllow() {
        StudentCertificate cert = buildCertificate(10L, 3L);
        StudentProfile profile = buildProfile(3L, "PUBLIC", true);
        Path expectedPath = Path.of("uploads/certificates/stored-cert.pdf");

        when(certificateRepository.findById(10L)).thenReturn(Optional.of(cert));
        when(studentProfileRepository.findByIdWithUser(3L)).thenReturn(Optional.of(profile));
        when(storageService.resolveExistingFile("stored-cert.pdf")).thenReturn(expectedPath);

        StudentCertificateService.CertificateFileDownload result =
                studentCertificateService.getCertificateFileForViewer(10L, partnerAuth());

        assertEquals(10L, result.certificate().getId());
        assertEquals(expectedPath, result.filePath());
    }

    @Test
    void getCertificateFileForViewer_whenPartnerAndProfilePrivate_shouldThrowAccessDenied() {
        StudentCertificate cert = buildCertificate(10L, 3L);
        StudentProfile profile = buildProfile(3L, "PRIVATE", true);

        when(certificateRepository.findById(10L)).thenReturn(Optional.of(cert));
        when(studentProfileRepository.findByIdWithUser(3L)).thenReturn(Optional.of(profile));

        assertThrows(AccessDeniedException.class,
                () -> studentCertificateService.getCertificateFileForViewer(10L, partnerAuth()));

        verifyNoInteractions(storageService);
    }

    @Test
    void getCertificateFileForViewer_whenPartnerAndUserInactive_shouldThrowAccessDenied() {
        StudentCertificate cert = buildCertificate(10L, 3L);
        StudentProfile profile = buildProfile(3L, "PUBLIC", false);

        when(certificateRepository.findById(10L)).thenReturn(Optional.of(cert));
        when(studentProfileRepository.findByIdWithUser(3L)).thenReturn(Optional.of(profile));

        assertThrows(AccessDeniedException.class,
                () -> studentCertificateService.getCertificateFileForViewer(10L, partnerAuth()));

        verifyNoInteractions(storageService);
    }
}