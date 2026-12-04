package org.talentlink.talentlink.controller;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.talentlink.talentlink.dto.CandidateSearchCriteria;
import org.talentlink.talentlink.entity.Skill;
import org.talentlink.talentlink.entity.StudentProfile;
import org.talentlink.talentlink.repository.SkillRepository;
import org.talentlink.talentlink.service.CandidateSearchService;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/partner/candidates")
public class CandidateController {

    private final CandidateSearchService candidateSearchService;
    private final SkillRepository skillRepository;

    public CandidateController(CandidateSearchService candidateSearchService,
                               SkillRepository skillRepository) {
        this.candidateSearchService = candidateSearchService;
        this.skillRepository = skillRepository;
    }

    @GetMapping
    public String searchCandidates(
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "location", required = false) String location,
            @RequestParam(name = "skillIds", required = false) List<Long> skillIds,
            @RequestParam(name = "minLevels", required = false) List<Integer> minLevels,
            @RequestParam(name = "sort", required = false, defaultValue = "newest") String sort,
            @RequestParam(name = "page", required = false, defaultValue = "0") int page,
            @RequestParam(name = "size", required = false, defaultValue = "10") int size,
            Model model
    ) {
        CandidateSearchCriteria criteria = new CandidateSearchCriteria();
        criteria.setKeyword(keyword);
        criteria.setLocation(location);
        criteria.setSkillIds(skillIds != null ? skillIds : new ArrayList<>());
        criteria.setMinLevels(minLevels != null ? minLevels : new ArrayList<>());
        criteria.setSort(sort);
        criteria.setPage(page);
        criteria.setSize(size);

        Page<StudentProfile> candidatePage = candidateSearchService.searchPublicCandidates(criteria);
        List<Skill> availableSkills = skillRepository.findByIsActiveTrueOrderByNameAsc();

        Map<Long, Integer> completionScores = new LinkedHashMap<>();
        for (StudentProfile profile : candidatePage.getContent()) {
            completionScores.put(profile.getId(), candidateSearchService.calculateCompletionScore(profile));
        }

        model.addAttribute("candidatePage", candidatePage);
        model.addAttribute("candidates", candidatePage.getContent());
        model.addAttribute("availableSkills", availableSkills);
        model.addAttribute("criteria", criteria);
        model.addAttribute("completionScores", completionScores);
        model.addAttribute("currentPage", candidatePage.getNumber());
        model.addAttribute("totalPages", candidatePage.getTotalPages());
        model.addAttribute("pageSize", candidatePage.getSize());

        return "partner/candidates";
    }
}
