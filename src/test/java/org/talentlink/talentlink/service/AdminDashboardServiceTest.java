package org.talentlink.talentlink.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.talentlink.talentlink.dto.AdminDashboardStatsDto;
import org.talentlink.talentlink.entity.enums.RequestStatus;
import org.talentlink.talentlink.repository.PartnerRequestRepository;
import org.talentlink.talentlink.repository.StudentProfileRepository;
import org.talentlink.talentlink.repository.StudentSkillRepository;
import org.talentlink.talentlink.repository.UserRepository;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminDashboardServiceTest {

    @Mock
    private StudentProfileRepository studentProfileRepository;

    @Mock
    private StudentSkillRepository studentSkillRepository;

    @Mock
    private PartnerRequestRepository partnerRequestRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AdminDashboardService adminDashboardService;

    @Test
    void getDashboardStats_shouldMapProfileStatusesTopSkillsRequestStatusesAnd30Days() {
        StudentProfileRepository.PrivacyStatusCountProjection publicProj =
                new StudentProfileRepository.PrivacyStatusCountProjection() {
                    @Override
                    public String getPrivacyStatus() {
                        return "PUBLIC";
                    }

                    @Override
                    public Long getTotal() {
                        return 12L;
                    }
                };

        StudentSkillRepository.TopSkillProjection javaSkill =
                new StudentSkillRepository.TopSkillProjection() {
                    @Override
                    public String getSkillName() {
                        return "Java";
                    }

                    @Override
                    public String getCategory() {
                        return null;
                    }

                    @Override
                    public Long getTotal() {
                        return 8L;
                    }
                };

        PartnerRequestRepository.RequestStatusCountProjection pendingProj =
                new PartnerRequestRepository.RequestStatusCountProjection() {
                    @Override
                    public RequestStatus getStatus() {
                        return RequestStatus.PENDING;
                    }

                    @Override
                    public Long getTotal() {
                        return 5L;
                    }
                };

        LocalDate today = LocalDate.now();
        UserRepository.DailyRegistrationProjection todayReg =
                new UserRepository.DailyRegistrationProjection() {
                    @Override
                    public LocalDate getRegDate() {
                        return today;
                    }

                    @Override
                    public Long getTotal() {
                        return 3L;
                    }
                };

        when(studentProfileRepository.countByPrivacyStatusGrouped()).thenReturn(List.of(publicProj));
        when(studentSkillRepository.findTopSkillsGrouped(eq(PageRequest.of(0, 10)))).thenReturn(List.of(javaSkill));
        when(partnerRequestRepository.countByStatusGrouped()).thenReturn(List.of(pendingProj));
        when(userRepository.countDailyRegistrationsSince(eq(today.minusDays(29).atStartOfDay())))
                .thenReturn(List.of(todayReg));

        AdminDashboardStatsDto stats = adminDashboardService.getDashboardStats();

        assertNotNull(stats);
        assertEquals(1, stats.profileStatusCounts().size());
        assertEquals("PUBLIC", stats.profileStatusCounts().get(0).label());
        assertEquals(12L, stats.profileStatusCounts().get(0).count());

        assertEquals(1, stats.topSkills().size());
        assertEquals("Java", stats.topSkills().get(0).skillName());
        assertEquals("Khác", stats.topSkills().get(0).category());
        assertEquals(8L, stats.topSkills().get(0).usageCount());

        assertEquals(RequestStatus.values().length, stats.requestStatusCounts().size());
        long pendingCount = stats.requestStatusCounts().stream()
                .filter(item -> RequestStatus.PENDING.name().equals(item.label()))
                .findFirst()
                .orElseThrow()
                .count();
        assertEquals(5L, pendingCount);

        assertEquals(30, stats.dailyRegistrations30Days().size());
        assertEquals(today.minusDays(29), stats.dailyRegistrations30Days().get(0).date());
        assertEquals(0L, stats.dailyRegistrations30Days().get(0).count());
        assertEquals(today, stats.dailyRegistrations30Days().get(29).date());
        assertEquals(3L, stats.dailyRegistrations30Days().get(29).count());

        verify(studentSkillRepository).findTopSkillsGrouped(PageRequest.of(0, 10));
    }
}