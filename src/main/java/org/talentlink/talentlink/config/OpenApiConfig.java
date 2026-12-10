package org.talentlink.talentlink.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    public static final String PARTNER_API_KEY_SCHEME = "PartnerApiKey";
    public static final String API_KEY_HEADER_NAME = "X-API-Key";

    @Bean
    public OpenAPI talentLinkOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("TalentLink Partner API")
                        .version("v1")
                        .description("Tài liệu REST API dành cho đối tác tìm kiếm ứng viên công khai trên hệ thống TalentLink."))
                .components(new Components()
                        .addSecuritySchemes(
                                PARTNER_API_KEY_SCHEME,
                                new SecurityScheme()
                                        .name(API_KEY_HEADER_NAME)
                                        .type(SecurityScheme.Type.APIKEY)
                                        .in(SecurityScheme.In.HEADER)
                                        .description("API key của đối tác (truyền qua header X-API-Key)")
                        ));
    }
}