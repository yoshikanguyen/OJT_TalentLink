package org.talentlink.talentlink.service;

import org.junit.jupiter.api.Test;
import org.talentlink.talentlink.entity.Education;
import org.talentlink.talentlink.entity.StudentCertificate;
import org.talentlink.talentlink.entity.StudentProject;
import org.talentlink.talentlink.entity.StudentSkill;
import org.talentlink.talentlink.entity.User;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ProfileCompletionServiceTest {

    private final ProfileCompletionService service = new ProfileCompletionService();

    private User fullUser() {
        User user = new User();
        user.setFullName("Nguyen Van A");
        user.setBio("Backend developer");
        user.setDesiredPosition("Java / Spring Boot");
        user.setDesiredLocation("TP.HCM");
        return user;
    }

    @Test
    void calculate_whenAllEmpty_shouldReturnZeroAndAllMissingSections() {
        User emptyUser = new User();

        var result = service.calculate(emptyUser, List.of(), Map.of(), List.of(), List.of());

        assertEquals(0, result.percentage());
        assertEquals(5, result.missingSections().size());
    }

    @Test
    void calculate_whenAllCompleted_shouldReturnHundredAndNoMissingSections() {
        var result = service.calculate(
                fullUser(),
                List.of(new Education()),
                Map.of("Backend", List.of(new StudentSkill())),
                List.of(new StudentProject()),
                List.of(new StudentCertificate())
        );

        assertEquals(100, result.percentage());
        assertTrue(result.missingSections().isEmpty());
    }

    @Test
    void calculate_whenHalfBasicInfoAndEducationPresent_shouldSumWeightsAccurately() {
        User partialUser = new User();
        partialUser.setFullName("Nguyen Van A");
        partialUser.setBio("Bio");
        // 2/4 basic fields = 12.5% + 20% education = 32.5% -> rounds to 33%

        var result = service.calculate(
                partialUser,
                List.of(new Education()),
                Map.of(),
                List.of(),
                List.of()
        );

        assertEquals(33, result.percentage());
        assertTrue(result.missingSections().stream()
                .anyMatch(m -> "projects".equals(m.key()) && "/student/my-projects".equals(m.targetUrl())));
        assertTrue(result.missingSections().stream()
                .anyMatch(m -> "certificates".equals(m.key()) && "/student/my-certificates".equals(m.targetUrl())));
    }
}