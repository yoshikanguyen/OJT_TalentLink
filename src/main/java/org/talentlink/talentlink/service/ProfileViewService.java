package org.talentlink.talentlink.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.talentlink.talentlink.dto.PublicCandidateProfileDto;
import org.talentlink.talentlink.entity.ProfileView;
import org.talentlink.talentlink.entity.StudentProfile;
import org.talentlink.talentlink.entity.User;
import org.talentlink.talentlink.repository.*;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@Service

public class ProfileViewService {

    private final StudentProfileRepository studentProfileRepository;
    private final ProfileViewRepository profileViewRepository;
    private final ProfileService profileService;
    private final StudentSkillRepository studentSkillRepository;
    private final EducationRepository educationRepository;
    private final StudentProjectRepository studentProjectRepository;
    private final StudentCertificateRepository studentCertificateRepository;

    public ProfileViewService(StudentProfileRepository studentProfileRepository,
                              ProfileViewRepository profileViewRepository,
                              ProfileService profileService,
                              StudentSkillRepository studentSkillRepository,
                              EducationRepository educationRepository,
                              StudentProjectRepository studentProjectRepository,
                              StudentCertificateRepository studentCertificateRepository) {
        this.studentProfileRepository = studentProfileRepository;
        this.profileViewRepository = profileViewRepository;
        this.profileService = profileService;
        this.studentSkillRepository = studentSkillRepository;
        this.educationRepository = educationRepository;
        this.studentProjectRepository = studentProjectRepository;
        this.studentCertificateRepository = studentCertificateRepository;
    }

    @Transactional
    public PublicCandidateProfileDto viewPublicCandidateProfile(Long studentProfileId, String partnerEmail) {
        StudentProfile profile = studentProfileRepository.findById(studentProfileId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy hồ sơ ứng viên"));

        if (profile.getPrivacyStatus() == null || !"PUBLIC".equalsIgnoreCase(profile.getPrivacyStatus().trim())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Hồ sơ không ở trạng thái công khai");
        }

        User partnerUser = profileService.getCurrentUserByEmail(partnerEmail);

        ProfileView view = new ProfileView();
        view.setStudentProfile(profile);
        view.setPartnerUser(partnerUser);
        view.setViewedAt(LocalDateTime.now());
        profileViewRepository.save(view);

        User studentUser = profile.getUser();
        Long userId = (studentUser != null) ? studentUser.getId() : null;

        return PublicCandidateProfileDto.builder()
                .profileId(profile.getId())
                .fullName(studentUser != null ? studentUser.getFullName() : null)
                .dateOfBirth(studentUser != null ? studentUser.getDateOfBirth() : null)
                .avatarUrl(studentUser != null ? studentUser.getAvatarUrl() : null)
                .desiredPosition(studentUser != null ? studentUser.getDesiredPosition() : null)
                .desiredLocation(studentUser != null ? studentUser.getDesiredLocation() : null)
                .bio(studentUser != null ? studentUser.getBio() : null)
                .skills(studentSkillRepository.findAllById_StudentIdOrderBySkill_NameAsc(profile.getId()))
                .educations(userId != null ? educationRepository.findByUserIdOrderByStartDateDescIdDesc(userId) : Collections.emptyList())
                .projects(studentProjectRepository.findAllByStudentIdOrderByIdDesc(profile.getId()))
                .certificates(studentCertificateRepository.findAllByStudentProfileIdOrderByIssueDateDescIdDesc(profile.getId()))
                .build();
    }

    @Transactional(readOnly = true)
    public long getProfileViewCountForStudent(String studentEmail) {
        User studentUser = profileService.getCurrentUserByEmail(studentEmail);
        return studentProfileRepository.findByUser_Id(studentUser.getId())
                .map(profile -> profileViewRepository.countByStudentProfile_Id(profile.getId()))
                .orElse(0L);
    }

    @Transactional(readOnly = true)
    public List<ProfileView> getRecentProfileViewsForStudent(String studentEmail) {
        User studentUser = profileService.getCurrentUserByEmail(studentEmail);
        return studentProfileRepository.findByUser_Id(studentUser.getId())
                .map(profile -> profileViewRepository.findTop20ByStudentProfile_IdOrderByViewedAtDesc(profile.getId()))
                .orElse(Collections.emptyList());
    }
}