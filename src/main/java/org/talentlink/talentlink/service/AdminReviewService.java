package org.talentlink.talentlink.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.talentlink.talentlink.entity.ProfileReviewLog;
import org.talentlink.talentlink.entity.ProfileReviewLog.ReviewDecision;
import org.talentlink.talentlink.entity.StudentProfile;
import org.talentlink.talentlink.entity.User;
import org.talentlink.talentlink.repository.ProfileReviewLogRepository;
import org.talentlink.talentlink.repository.StudentProfileRepository;
import org.talentlink.talentlink.service.StudentProfileStatusService.ProfileStatus;

import java.util.List;

@Service
public class AdminReviewService {

    private final StudentProfileRepository studentProfileRepository;
    private final ProfileReviewLogRepository profileReviewLogRepository;
    private final StudentProfileStatusService studentProfileStatusService;
    private final ProfileService profileService;

    public AdminReviewService(StudentProfileRepository studentProfileRepository,
                              ProfileReviewLogRepository profileReviewLogRepository,
                              StudentProfileStatusService studentProfileStatusService,
                              ProfileService profileService) {
        this.studentProfileRepository = studentProfileRepository;
        this.profileReviewLogRepository = profileReviewLogRepository;
        this.studentProfileStatusService = studentProfileStatusService;
        this.profileService = profileService;
    }

    @Transactional(readOnly = true)
    public Page<StudentProfile> getPendingReviews(int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 50);
        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.ASC, "id"));
        return studentProfileRepository.findByPrivacyStatusIgnoreCase(ProfileStatus.PENDING_REVIEW.name(), pageable);
    }

    @Transactional(readOnly = true)
    public StudentProfile getProfileForReview(Long studentProfileId) {
        return studentProfileRepository.findById(studentProfileId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Không tìm thấy hồ sơ sinh viên với ID: " + studentProfileId
                ));
    }

    @Transactional(readOnly = true)
    public List<ProfileReviewLog> getReviewLogs(Long studentProfileId) {
        return profileReviewLogRepository.findByStudentProfile_IdOrderByCreatedAtDesc(studentProfileId);
    }

    @Transactional
    public void approveProfile(Long studentProfileId, String reviewerEmail) {
        User reviewer = profileService.getCurrentUserByEmail(reviewerEmail);
        StudentProfile profile = getProfileForReview(studentProfileId);

        ProfileStatus currentStatus = parseStatus(profile.getPrivacyStatus());
        ProfileStatus nextStatus = studentProfileStatusService.approveToPublic(currentStatus);

        profile.setPrivacyStatus(nextStatus.name());
        studentProfileRepository.save(profile);

        ProfileReviewLog log = new ProfileReviewLog();
        log.setStudentProfile(profile);
        log.setReviewer(reviewer);
        log.setDecision(ReviewDecision.APPROVED);
        log.setReason(null);
        profileReviewLogRepository.save(log);
    }

    @Transactional
    public void rejectProfile(Long studentProfileId, String reviewerEmail, String reason) {
        String normalizedReason = (reason == null) ? "" : reason.trim();
        if (normalizedReason.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập lý do từ chối hồ sơ.");
        }

        User reviewer = profileService.getCurrentUserByEmail(reviewerEmail);
        StudentProfile profile = getProfileForReview(studentProfileId);

        ProfileStatus currentStatus = parseStatus(profile.getPrivacyStatus());
        ProfileStatus nextStatus = studentProfileStatusService.rejectFromReview(currentStatus);

        profile.setPrivacyStatus(nextStatus.name());
        studentProfileRepository.save(profile);

        ProfileReviewLog log = new ProfileReviewLog();
        log.setStudentProfile(profile);
        log.setReviewer(reviewer);
        log.setDecision(ReviewDecision.REJECTED);
        log.setReason(normalizedReason);
        profileReviewLogRepository.save(log);
    }

    private ProfileStatus parseStatus(String rawStatus) {
        if (rawStatus == null || rawStatus.isBlank()) {
            return ProfileStatus.PRIVATE;
        }
        return ProfileStatus.valueOf(rawStatus.trim().toUpperCase());
    }
}