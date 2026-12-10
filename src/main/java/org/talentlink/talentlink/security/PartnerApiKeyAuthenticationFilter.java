package org.talentlink.talentlink.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.talentlink.talentlink.config.PartnerApiProperties;

import java.io.IOException;
import java.util.Collections;
import java.util.Map;

@Component
public class PartnerApiKeyAuthenticationFilter extends OncePerRequestFilter {

    public static final String HEADER_NAME = "X-API-Key";

    private final Map<String, String> apiKeyToPartnerEmail;
    private final UserDetailsService userDetailsService;

    public PartnerApiKeyAuthenticationFilter(
            PartnerApiProperties partnerApiProperties,
            UserDetailsService userDetailsService
    ) {
        this.apiKeyToPartnerEmail = partnerApiProperties.getKeys() != null
                ? partnerApiProperties.getKeys()
                : Collections.emptyMap();
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        String contextPath = request.getContextPath();
        if (contextPath != null && !contextPath.isEmpty() && path.startsWith(contextPath)) {
            path = path.substring(contextPath.length());
        }
        // Chỉ áp dụng cho endpoint REST API (/api/**)
        return !path.startsWith("/api/");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String apiKey = request.getHeader(HEADER_NAME);
        if (apiKey == null || apiKey.isBlank()) {
            writeUnauthorized(response, "Thiếu header X-API-Key.");
            return;
        }

        String partnerEmail = apiKeyToPartnerEmail.get(apiKey.trim());
        if (partnerEmail == null || partnerEmail.isBlank()) {
            writeUnauthorized(response, "API key không hợp lệ.");
            return;
        }

        UserDetails userDetails = userDetailsService.loadUserByUsername(partnerEmail.trim());
        boolean isPartner = userDetails.getAuthorities().stream()
                .anyMatch(auth -> "ROLE_PARTNER".equals(auth.getAuthority()));

        if (!isPartner || !userDetails.isEnabled()) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write("{\"error\":\"Forbidden\",\"message\":\"Tài khoản gắn với API key không có quyền PARTNER hoặc đang bị khóa.\"}");
            return;
        }

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(authentication);

        filterChain.doFilter(request, response);
    }

    private void writeUnauthorized(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"error\":\"Unauthorized\",\"message\":\"" + message + "\"}");
    }
}