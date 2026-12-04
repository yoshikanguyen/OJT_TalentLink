package org.talentlink.talentlink.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class CompanyLogoStorageService {

    public static final long MAX_LOGO_BYTES = 2L * 1024L * 1024L; // 2MB
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of("image/jpeg", "image/png");

    private final Path logoStoragePath;
    private final String publicPrefix;

    public CompanyLogoStorageService(
            @Value("${app.upload.company-logo-dir:uploads/company-logos}") String logoDir,
            @Value("${app.upload.company-logo-public-prefix:/uploads/company-logos}") String publicPrefix
    ) {
        this.logoStoragePath = Paths.get(logoDir).toAbsolutePath().normalize();
        this.publicPrefix = normalizePrefix(publicPrefix);
    }

    public String saveLogo(MultipartFile file) {
        validateLogo(file);

        String extension = resolveExtension(file);
        String fileName = UUID.randomUUID() + extension;

        try {
            Files.createDirectories(logoStoragePath);
            Path targetPath = logoStoragePath.resolve(fileName).normalize();
            if (!targetPath.startsWith(logoStoragePath)) {
                throw new IllegalArgumentException("Đường dẫn lưu logo không hợp lệ.");
            }
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, targetPath, StandardCopyOption.REPLACE_EXISTING);
            }
            return publicPrefix + "/" + fileName;
        } catch (IOException ex) {
            throw new IllegalStateException("Không thể lưu logo công ty. Vui lòng thử lại.", ex);
        }
    }

    public void deleteLogoIfExists(String logoUrl) {
        if (logoUrl == null || logoUrl.isBlank()) {
            return;
        }
        String prefixWithSlash = publicPrefix + "/";
        if (!logoUrl.startsWith(prefixWithSlash)) {
            return;
        }
        String fileName = logoUrl.substring(prefixWithSlash.length());
        if (fileName.isBlank() || fileName.contains("/") || fileName.contains("\\") || fileName.contains("..")) {
            return;
        }
        Path targetPath = logoStoragePath.resolve(fileName).normalize();
        if (targetPath.startsWith(logoStoragePath)) {
            try {
                Files.deleteIfExists(targetPath);
            } catch (IOException ignored) {
                // Tránh làm hỏng giao dịch khi file không còn trên đĩa
            }
        }
    }

    private void validateLogo(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng chọn file logo công ty.");
        }
        if (file.getSize() > MAX_LOGO_BYTES) {
            throw new IllegalArgumentException("Logo công ty vượt quá dung lượng tối đa 2MB.");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase(Locale.ROOT))) {
            throw new IllegalArgumentException("Chỉ hỗ trợ logo định dạng JPG hoặc PNG.");
        }
    }

    private String resolveExtension(MultipartFile file) {
        String originalFilename = file.getOriginalFilename();
        if (originalFilename != null) {
            String lower = originalFilename.toLowerCase(Locale.ROOT);
            if (lower.endsWith(".png")) {
                return ".png";
            }
            if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) {
                return ".jpg";
            }
        }
        String contentType = file.getContentType();
        if ("image/png".equalsIgnoreCase(contentType)) {
            return ".png";
        }
        return ".jpg";
    }

    private String normalizePrefix(String prefix) {
        String p = (prefix == null || prefix.isBlank()) ? "/uploads/company-logos" : prefix.trim();
        if (!p.startsWith("/")) {
            p = "/" + p;
        }
        return p.endsWith("/") ? p.substring(0, p.length() - 1) : p;
    }
}