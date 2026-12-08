package org.talentlink.talentlink.service;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.talentlink.talentlink.entity.User;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class ProfilePdfExportService {

    private static final int MAX_ITEMS_PER_SECTION = 4;
    private static final int MAX_DESCRIPTION_CHARS = 240;

    private final TemplateEngine templateEngine;
    private final PartnerStudentProfileService partnerStudentProfileService;

    public byte[] exportStudentProfilePdf(Long profileId, boolean includeContact) {
        PartnerStudentProfileService.StudentProfileDetail detail =
                partnerStudentProfileService.getPublicStudentProfileDetail(profileId);

        User studentUser = detail.studentUser();
        String fullName = studentUser != null ? studentUser.getFullName() : "";
        String desiredPosition = studentUser != null ? studentUser.getDesiredPosition() : null;
        String desiredLocation = studentUser != null ? studentUser.getDesiredLocation() : null;
        String bio = studentUser != null ? truncate(studentUser.getBio(), MAX_DESCRIPTION_CHARS) : null;

        String safeEmail = includeContact && studentUser != null ? studentUser.getEmail() : null;
        String safePhone = includeContact && studentUser != null ? studentUser.getPhone() : null;

        List<?> educations = limitList(detail.educations(), MAX_ITEMS_PER_SECTION);
        List<?> projects = limitList(detail.projects(), MAX_ITEMS_PER_SECTION);
        List<?> certificates = limitList(detail.certificates(), MAX_ITEMS_PER_SECTION);

        String fontUri = resolveFontFileUri("fonts/NotoSans-Regular.ttf");
        String fontBoldUri = resolveFontFileUri("fonts/NotoSans-Bold.ttf");

        Context context = new Context(Locale.forLanguageTag("vi"));
        context.setVariable("profile", detail.profile());
        context.setVariable("fullName", fullName);
        context.setVariable("desiredPosition", desiredPosition);
        context.setVariable("desiredLocation", desiredLocation);
        context.setVariable("bio", bio);
        context.setVariable("includeContact", includeContact);
        context.setVariable("email", safeEmail);
        context.setVariable("phone", safePhone);
        context.setVariable("educations", educations);
        context.setVariable("groupedSkills", detail.groupedSkills());
        context.setVariable("projects", projects);
        context.setVariable("certificates", certificates);
        context.setVariable("fontUri", fontUri);
        context.setVariable("fontBoldUri", fontBoldUri);

        String html = templateEngine.process("pdf/student-profile-pdf", context);

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.withHtmlContent(html, null);
            builder.toStream(out);
            builder.run();
            return out.toByteArray();
        } catch (Exception ex) {
            throw new IllegalStateException("Không thể xuất hồ sơ PDF.", ex);
        }
    }

    private <T> List<T> limitList(List<T> items, int maxSize) {
        if (items == null || items.isEmpty()) {
            return List.of();
        }
        return items.size() <= maxSize ? items : items.subList(0, maxSize);
    }

    private String truncate(String text, int maxChars) {
        if (text == null || text.length() <= maxChars) {
            return text;
        }
        return text.substring(0, maxChars).trim() + "...";
    }

    private String resolveFontFileUri(String classpathLocation) {
        try {
            ClassPathResource resource = new ClassPathResource(classpathLocation);
            if (!resource.exists()) {
                throw new IOException("Font resource does not exist: " + classpathLocation);
            }
            Path tempFile = Files.createTempFile("talentlink-font-", ".ttf");
            tempFile.toFile().deleteOnExit();
            try (InputStream in = resource.getInputStream()) {
                Files.copy(in, tempFile, StandardCopyOption.REPLACE_EXISTING);
            }
            return tempFile.toUri().toString();
        } catch (IOException ex) {
            throw new IllegalStateException("Không tải được font tiếng Việt: " + classpathLocation, ex);
        }
    }
}