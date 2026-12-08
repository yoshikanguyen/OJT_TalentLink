package org.talentlink.talentlink.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final Path avatarDir;
    private final String avatarPublicPrefix;
    private final Path logoDir;
    private final String logoPublicPrefix;

    public WebMvcConfig(
            @Value("${app.upload.avatar-dir:uploads/avatars}") String avatarDir,
            @Value("${app.upload.avatar-public-prefix:/uploads/avatars}") String avatarPublicPrefix,
            @Value("${app.upload.company-logo-dir:uploads/company-logos}") String logoDir,
            @Value("${app.upload.company-logo-public-prefix:/uploads/company-logos}") String logoPublicPrefix
    ) {
        this.avatarDir = Paths.get(avatarDir).toAbsolutePath().normalize();
        this.avatarPublicPrefix = normalizePrefix(avatarPublicPrefix, "/uploads/avatars");
        this.logoDir = Paths.get(logoDir).toAbsolutePath().normalize();
        this.logoPublicPrefix = normalizePrefix(logoPublicPrefix, "/uploads/company-logos");
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registerDirectory(registry, avatarPublicPrefix, avatarDir);
        registerDirectory(registry, logoPublicPrefix, logoDir);
    }

    private void registerDirectory(ResourceHandlerRegistry registry, String publicPrefix, Path directory) {
        String locationUri = directory.toUri().toString();
        if (!locationUri.endsWith("/")) {
            locationUri += "/";
        }
        registry.addResourceHandler(publicPrefix + "/**")
                .addResourceLocations(locationUri);
    }

    private String normalizePrefix(String prefix, String defaultPrefix) {
        String p = (prefix == null || prefix.isBlank()) ? defaultPrefix : prefix.trim();
        if (!p.startsWith("/")) {
            p = "/" + p;
        }
        return p.endsWith("/") ? p.substring(0, p.length() - 1) : p;
    }
}