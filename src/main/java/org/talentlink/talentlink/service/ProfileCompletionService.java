package org.talentlink.talentlink.service;

import org.springframework.stereotype.Service;
import org.talentlink.talentlink.entity.Education;
import org.talentlink.talentlink.entity.StudentCertificate;
import org.talentlink.talentlink.entity.StudentProject;
import org.talentlink.talentlink.entity.StudentSkill;
import org.talentlink.talentlink.entity.User;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class ProfileCompletionService {

    public static final int WEIGHT_BASIC_INFO = 25;
    public static final int WEIGHT_EDUCATION = 20;
    public static final int WEIGHT_SKILLS = 20;
    public static final int WEIGHT_PROJECTS = 20;
    public static final int WEIGHT_CERTIFICATES = 15;

    public record MissingSection(
            String key,
            String title,
            int weight,
            String targetUrl
    ) {}

    public record CompletionSummary(
            int percentage,
            List<MissingSection> missingSections
    ) {}

    public CompletionSummary calculate(
            User user,
            List<Education> educations,
            Map<String, List<StudentSkill>> groupedSkills,
            List<StudentProject> projects,
            List<StudentCertificate> certificates
    ) {
        double score = 0.0;
        List<MissingSection> missing = new ArrayList<>();

        // 1. Thông tin cơ bản (25%) — tính theo từng trường cốt lõi (4 trường x 6.25%)
        int filledBasicFields = countFilledBasicFields(user);
        double basicScore = (filledBasicFields / 4.0) * WEIGHT_BASIC_INFO;
        score += basicScore;
        if (filledBasicFields < 4) {
            int remainingBasicWeight = (int) Math.round(WEIGHT_BASIC_INFO - basicScore);
            missing.add(new MissingSection(
                    "basic-info",
                    "Thông tin giới thiệu & vị trí mong muốn (" + filledBasicFields + "/4 trường)",
                    Math.max(1, remainingBasicWeight),
                    "/me/profile#section-basic-info"
            ));
        }

        // 2. Học vấn (20%)
        if (educations != null && !educations.isEmpty()) {
            score += WEIGHT_EDUCATION;
        } else {
            missing.add(new MissingSection(
                    "educations",
                    "Học vấn",
                    WEIGHT_EDUCATION,
                    "/me/profile#educations"
            ));
        }

        // 3. Kỹ năng (20%)
        boolean hasSkills = groupedSkills != null && groupedSkills.values().stream()
                .anyMatch(list -> list != null && !list.isEmpty());
        if (hasSkills) {
            score += WEIGHT_SKILLS;
        } else {
            missing.add(new MissingSection(
                    "skills",
                    "Kỹ năng",
                    WEIGHT_SKILLS,
                    "/me/profile#skills"
            ));
        }

        // 4. Dự án cá nhân (20%)
        if (projects != null && !projects.isEmpty()) {
            score += WEIGHT_PROJECTS;
        } else {
            missing.add(new MissingSection(
                    "projects",
                    "Dự án cá nhân",
                    WEIGHT_PROJECTS,
                    "/student/my-projects"
            ));
        }

        // 5. Chứng chỉ (15%)
        if (certificates != null && !certificates.isEmpty()) {
            score += WEIGHT_CERTIFICATES;
        } else {
            missing.add(new MissingSection(
                    "certificates",
                    "Chứng chỉ",
                    WEIGHT_CERTIFICATES,
                    "/student/my-certificates"
            ));
        }

        int percentage = (int) Math.min(100, Math.max(0, Math.round(score)));
        return new CompletionSummary(percentage, missing);
    }

    private int countFilledBasicFields(User user) {
        if (user == null) {
            return 0;
        }
        int count = 0;
        if (hasText(user.getFullName())) count++;
        if (hasText(user.getBio())) count++;
        if (hasText(user.getDesiredPosition())) count++;
        if (hasText(user.getDesiredLocation())) count++;
        return count;
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}