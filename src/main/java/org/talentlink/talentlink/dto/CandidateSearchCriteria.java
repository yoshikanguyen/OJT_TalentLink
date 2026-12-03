package org.talentlink.talentlink.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class CandidateSearchCriteria {

    private String keyword;
    private String location;
    private List<Long> skillIds = new ArrayList<>();
    private List<Integer> minLevels = new ArrayList<>();
    private String sort = "newest";
    private int page = 0;
    private int size = 10;

    public record SkillRequirement(Long skillId, Integer minLevel) {
    }

    public List<SkillRequirement> getNormalizedSkillRequirements() {
        List<SkillRequirement> result = new ArrayList<>();
        if (skillIds == null || skillIds.isEmpty()) {
            return result;
        }
        for (int i = 0; i < skillIds.size(); i++) {
            Long skillId = skillIds.get(i);
            if (skillId == null) {
                continue;
            }
            Integer minLevel = (minLevels != null && i < minLevels.size()) ? minLevels.get(i) : null;
            if (minLevel != null && minLevel < 0) {
                minLevel = null;
            }
            result.add(new SkillRequirement(skillId, minLevel));
        }
        return result;
    }
}
