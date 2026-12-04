package org.talentlink.talentlink.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.talentlink.talentlink.dto.CreatePartnerRequestForm;
import org.talentlink.talentlink.entity.PartnerRequest;
import org.talentlink.talentlink.entity.StudentProfile;
import org.talentlink.talentlink.entity.User;
import org.talentlink.talentlink.entity.enums.RequestStatus;
import org.talentlink.talentlink.exception.DuplicateActiveRequestException;
import org.talentlink.talentlink.repository.PartnerRequestRepository;
import org.talentlink.talentlink.repository.StudentProfileRepository;
import org.talentlink.talentlink.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PartnerRequestService {

    private static final List<RequestStatus> IN_PROGRESS_STATUSES = List.of(RequestStatus.PENDING);

    private final PartnerRequestRepository partnerRequestRepository;
    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;

    @Transactional
    public PartnerRequest createRequest(Long partnerUserId, Long studentProfileId, CreatePartnerRequestForm form) {
        if (form.getProposedAt() == null || !form.getProposedAt().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Thời gian đề xuất phải sau thời điểm hiện tại.");
        }

        boolean hasActiveRequest = partnerRequestRepository
                .existsByPartnerUser_IdAndStudentProfile_IdAndStatusIn(
                        partnerUserId,
                        studentProfileId,
                        IN_PROGRESS_STATUSES
                );

        if (hasActiveRequest) {
            throw new DuplicateActiveRequestException("Bạn đã có yêu cầu đang xử lý cho ứng viên này.");
        }

        User partnerUser = userRepository.findById(partnerUserId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản đối tác."));

        StudentProfile studentProfile = studentProfileRepository.findById(studentProfileId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy hồ sơ ứng viên."));

        PartnerRequest request = PartnerRequest.builder()
                .partnerUser(partnerUser)
                .studentProfile(studentProfile)
                .position(form.getPosition().trim())
                .mode(form.getMode())
                .proposedAt(form.getProposedAt())
                .note(form.getNote() != null && !form.getNote().isBlank() ? form.getNote().trim() : null)
                .status(RequestStatus.PENDING)
                .build();

        return partnerRequestRepository.save(request);
    }

    @Transactional(readOnly = true)
    public boolean hasActiveRequest(Long partnerUserId, Long studentProfileId) {
        return partnerRequestRepository.existsByPartnerUser_IdAndStudentProfile_IdAndStatusIn(
                partnerUserId,
                studentProfileId,
                IN_PROGRESS_STATUSES
        );
    }

    @Transactional(readOnly = true)
    public Page<PartnerRequest> getPartnerRequests(Long partnerUserId, RequestStatus status, Pageable pageable) {
        if (status != null) {
            return partnerRequestRepository.findByPartnerUser_IdAndStatusOrderByCreatedAtDesc(
                    partnerUserId, status, pageable
            );
        }
        return partnerRequestRepository.findByPartnerUser_IdOrderByCreatedAtDesc(partnerUserId, pageable);
    }
}
