package org.talentlink.talentlink.dto;

import java.time.LocalDate;
import java.util.List;

public record AdminDashboardStatsDto(
        List<StatusCountItem> profileStatusCounts,
        List<SkillCountItem> topSkills,
        List<StatusCountItem> requestStatusCounts,
        List<DailyRegistrationItem> dailyRegistrations30Days
) {
    public record StatusCountItem(String label, long count) {}
    public record SkillCountItem(String skillName, String category, long usageCount) {}
    public record DailyRegistrationItem(LocalDate date, long count) {}
}
