package org.talentlink.talentlink.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.talentlink.talentlink.dto.AdminDashboardStatsDto;
import org.talentlink.talentlink.dto.AdminDashboardStatsDto.DailyRegistrationItem;
import org.talentlink.talentlink.dto.AdminDashboardStatsDto.SkillCountItem;
import org.talentlink.talentlink.dto.AdminDashboardStatsDto.StatusCountItem;
import org.talentlink.talentlink.entity.enums.RequestStatus;
import org.talentlink.talentlink.repository.PartnerRequestRepository;
import org.talentlink.talentlink.repository.StudentProfileRepository;
import org.talentlink.talentlink.repository.StudentSkillRepository;
import org.talentlink.talentlink.repository.UserRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminDashboardService {

    private final StudentProfileRepository studentProfileRepository;
    private final StudentSkillRepository studentSkillRepository;
    private final PartnerRequestRepository partnerRequestRepository;
    private final UserRepository userRepository;

    public AdminDashboardStatsDto getDashboardStats() {
        List<StatusCountItem> profileStats = studentProfileRepository.countByPrivacyStatusGrouped()
                .stream()
                .map(row -> new StatusCountItem(
                        row.getPrivacyStatus(),
                        row.getTotal() != null ? row.getTotal() : 0L
                ))
                .toList();

        Map<String, Long> rawRequestMap = partnerRequestRepository.countByStatusGrouped()
                .stream()
                .collect(Collectors.toMap(
                        row -> row.getStatus() != null ? row.getStatus().name() : "",
                        row -> row.getTotal() != null ? row.getTotal() : 0L,
                        Long::sum
                ));

        List<StatusCountItem> requestStats = new ArrayList<>();
        for (RequestStatus st : RequestStatus.values()) {
            requestStats.add(new StatusCountItem(st.name(), rawRequestMap.getOrDefault(st.name(), 0L)));
        }

        List<SkillCountItem> topSkills = studentSkillRepository.findTopSkillsGrouped(PageRequest.of(0, 10))
                .stream()
                .map(row -> new SkillCountItem(
                        row.getSkillName(),
                        row.getCategory() != null ? row.getCategory() : "Khác",
                        row.getTotal() != null ? row.getTotal() : 0L
                ))
                .toList();

        LocalDate today = LocalDate.now();
        LocalDate startDate = today.minusDays(29);
        Map<LocalDate, Long> regByDay = userRepository.countDailyRegistrationsSince(startDate.atStartOfDay())
                .stream()
                .collect(Collectors.toMap(
                        UserRepository.DailyRegistrationProjection::getRegDate,
                        row -> row.getTotal() != null ? row.getTotal() : 0L,
                        Long::sum
                ));

        List<DailyRegistrationItem> daily30Days = new ArrayList<>(30);
        for (int i = 0; i < 30; i++) {
            LocalDate d = startDate.plusDays(i);
            daily30Days.add(new DailyRegistrationItem(d, regByDay.getOrDefault(d, 0L)));
        }

        return new AdminDashboardStatsDto(profileStats, topSkills, requestStats, daily30Days);
    }
}