package org.talentlink.talentlink.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.talentlink.talentlink.entity.Education;
import org.talentlink.talentlink.entity.StudentCertificate;
import org.talentlink.talentlink.entity.StudentProfile;
import org.talentlink.talentlink.entity.StudentProject;
import org.talentlink.talentlink.entity.StudentSkill;
import org.talentlink.talentlink.entity.User;
import org.talentlink.talentlink.repository.StudentProfileRepository;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PartnerStudentProfileService {

    private final StudentProfileRepository studentProfileRepository;
    private final EducationService educationService;
    private final StudentSkillService studentSkillService;
    private final StudentProjectService studentProjectService;
    private final StudentCertificateService studentCertificateService;

    public record StudentProfileDetail(
            StudentProfile profile,
            User studentUser,
            List<Education> educations,
            Map<String, List<StudentSkill>> groupedSkills,
            List<StudentProject> projects,
            List<StudentCertificate> certificates
    ) {}

    public List<StudentProfile> getPublicStudentProfiles() {
        return studentProfileRepository.findAllPublicActiveWithUser();
    }

    public StudentProfileDetail getPublicStudentProfileDetail(Long studentProfileId) {
        if (studentProfileId == null) {
            throw new IllegalArgumentException("ID hồ sơ sinh viên không hợp lệ.");
        }

        StudentProfile profile = studentProfileRepository.findByIdWithUser(studentProfileId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy hồ sơ sinh viên."));

        User studentUser = profile.getUser();
        if (studentUser == null || !Boolean.TRUE.equals(studentUser.getIsActive())) {
            throw new AccessDeniedException("Hồ sơ sinh viên hiện không khả dụng.");
        }

        if (!"PUBLIC".equalsIgnoreCase(profile.getPrivacyStatus())) {
            throw new AccessDeniedException("Hồ sơ sinh viên đang ở chế độ riêng tư (PRIVATE).");
        }

        List<Education> educations = educationService.getEducationsForUser(studentUser.getEmail());
        Map<String, List<StudentSkill>> groupedSkills = studentSkillService.findGroupedByCategory(profile.getId());
        List<StudentProject> projects = studentProjectService.getProjectsByStudentId(profile.getId());
        List<StudentCertificate> certificates = studentCertificateService.getCertificatesByStudentProfileId(profile.getId());

        return new StudentProfileDetail(
                profile,
                studentUser,
                educations,
                groupedSkills,
                projects,
                certificates
        );
    }
}