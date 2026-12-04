package org.talentlink.talentlink.dto;

import lombok.Builder;
import lombok.Getter;
import org.talentlink.talentlink.entity.Education;
import org.talentlink.talentlink.entity.StudentCertificate;
import org.talentlink.talentlink.entity.StudentProject;
import org.talentlink.talentlink.entity.StudentSkill;

import java.time.LocalDate;
import java.util.List;

@Getter
@Builder
public class PublicCandidateProfileDto {

    private Long profileId;
    private String fullName;
    private LocalDate dateOfBirth;
    private String avatarUrl;
    private String desiredPosition;
    private String desiredLocation;
    private String bio;

    private List<StudentSkill> skills;
    private List<Education> educations;
    private List<StudentProject> projects;
    private List<StudentCertificate> certificates;
}