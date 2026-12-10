package org.talentlink.talentlink.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app.partner-api")
public class PartnerApiProperties {
    private Map<String, String> keys = new HashMap<>();
}
