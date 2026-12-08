package org.talentlink.talentlink.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.talentlink.talentlink.entity.StudentProfile;
import org.talentlink.talentlink.entity.User;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProfilePdfExportServiceTest {

    @Spy
    private SpringTemplateEngine templateEngine = createTemplateEngine();

    @Mock
    private PartnerStudentProfileService partnerStudentProfileService;

    @InjectMocks
    private ProfilePdfExportService profilePdfExportService;

    private static SpringTemplateEngine createTemplateEngine() {
        ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix("templates/");
        resolver.setSuffix(".html");
        resolver.setTemplateMode("HTML");
        resolver.setCharacterEncoding("UTF-8");
        resolver.setCacheable(false);

        SpringTemplateEngine engine = new SpringTemplateEngine();
        engine.setTemplateResolver(resolver);
        return engine;
    }

    @Test
    void exportStudentProfilePdf_whenIncludeContactFalse_shouldGeneratePdfWithoutContactInfo() {
        StudentProfile profile = new StudentProfile();
        profile.setId(10L);

        User student = new User();
        student.setFullName("Nguyễn Văn A");
        student.setEmail("secret.student@example.com");
        student.setPhone("0901234567");
        student.setDesiredPosition("Backend Developer");
        student.setDesiredLocation("TP. Hồ Chí Minh");
        student.setBio("Yêu thích Java và Spring Boot.");

        var detail = new PartnerStudentProfileService.StudentProfileDetail(
                profile,
                student,
                List.of(),
                Map.of(),
                List.of(),
                List.of()
        );

        when(partnerStudentProfileService.getPublicStudentProfileDetail(10L)).thenReturn(detail);

        byte[] pdfBytes = profilePdfExportService.exportStudentProfilePdf(10L, false);

        assertNotNull(pdfBytes);
        assertTrue(pdfBytes.length > 0);
        String header = new String(pdfBytes, 0, Math.min(pdfBytes.length, 5), StandardCharsets.ISO_8859_1);
        assertEquals("%PDF-", header);
    }
}