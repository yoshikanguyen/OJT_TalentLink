package org.talentlink.talentlink.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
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
import java.util.EnumSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class PartnerRequestService {

    private static final List<RequestStatus> IN_PROGRESS_STATUSES = List.of(
            RequestStatus.PENDING,
            RequestStatus.FORWARDED
    );

    private static final Set<RequestStatus> STUDENT_VISIBLE_STATUSES = EnumSet.of(
            RequestStatus.FORWARDED,
            RequestStatus.ACCEPTED,
            RequestStatus.REJECTED,
            RequestStatus.COMPLETED
    );

    private final PartnerRequestRepository partnerRequestRepository;
    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;

    // --- PARTNER ---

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

    // --- ADMIN ---

    @Transactional(readOnly = true)
    public Page<PartnerRequest> getAdminRequests(RequestStatus status, Pageable pageable) {
        if (status != null) {
            return partnerRequestRepository.findByStatusOrderByCreatedAtDesc(status, pageable);
        }
        return partnerRequestRepository.findAllByOrderByCreatedAtDesc(pageable);
    }

    @Transactional
    public PartnerRequest forwardToStudent(Long requestId, Long adminUserId) {
        PartnerRequest request = getRequestOrThrow(requestId);
        if (request.getStatus() != RequestStatus.PENDING) {
            throw new IllegalStateException("Chỉ có thể chuyển yêu cầu đang ở trạng thái Đã gửi.");
        }

        User admin = userRepository.findById(adminUserId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản quản trị."));

        request.setStatus(RequestStatus.FORWARDED);
        request.setForwardedByUser(admin);
        request.setForwardedAt(LocalDateTime.now());
        return partnerRequestRepository.save(request);
    }

    @Transactional
    public PartnerRequest cancelByAdmin(Long requestId, String reason) {
        PartnerRequest request = getRequestOrThrow(requestId);
        if (request.getStatus() != RequestStatus.PENDING && request.getStatus() != RequestStatus.FORWARDED) {
            throw new IllegalStateException("Không thể hủy yêu cầu ở trạng thái hiện tại.");
        }

        request.setStatus(RequestStatus.CANCELLED);
        request.setCancellationReason(reason != null && !reason.isBlank() ? reason.trim() : null);
        request.setCancelledAt(LocalDateTime.now());
        return partnerRequestRepository.save(request);
    }

    // --- STUDENT ---

    @Transactional(readOnly = true)
    public Page<PartnerRequest> getStudentRequests(Long studentProfileId, RequestStatus status, Pageable pageable) {
        if (status != null) {
            if (!STUDENT_VISIBLE_STATUSES.contains(status)) {
                return Page.empty(pageable);
            }
            return partnerRequestRepository.findByStudentProfile_IdAndStatusOrderByCreatedAtDesc(
                    studentProfileId, status, pageable
            );
        }
        return partnerRequestRepository.findByStudentProfile_IdAndStatusInOrderByCreatedAtDesc(
                studentProfileId, STUDENT_VISIBLE_STATUSES, pageable
        );
    }

    @Transactional
    public PartnerRequest acceptByStudent(Long requestId, Long studentProfileId, LocalDateTime confirmedProposedAt) {
        PartnerRequest request = getRequestOrThrow(requestId);
        verifyStudentOwnership(request, studentProfileId);

        if (request.getStatus() != RequestStatus.FORWARDED) {
            throw new IllegalStateException("Chỉ có thể chấp nhận yêu cầu đang ở trạng thái Đã chuyển.");
        }

        if (confirmedProposedAt != null) {
            if (!confirmedProposedAt.isAfter(LocalDateTime.now())) {
                throw new IllegalArgumentException("Thời gian chốt lịch phải sau thời điểm hiện tại.");
            }
            request.setProposedAt(confirmedProposedAt);
        }
        request.setStatus(RequestStatus.ACCEPTED);
        request.setRejectionReason(null);
        request.setRespondedAt(LocalDateTime.now());
        return partnerRequestRepository.save(request);
    }

    @Transactional
    public PartnerRequest rejectByStudent(Long requestId, Long studentProfileId, String rejectionReason) {
        PartnerRequest request = getRequestOrThrow(requestId);
        verifyStudentOwnership(request, studentProfileId);

        if (request.getStatus() != RequestStatus.FORWARDED) {
            throw new IllegalStateException("Chỉ có thể từ chối yêu cầu đang ở trạng thái Đã chuyển.");
        }
        if (rejectionReason == null || rejectionReason.isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập lý do từ chối.");
        }

        request.setStatus(RequestStatus.REJECTED);
        request.setRejectionReason(rejectionReason.trim());
        request.setRespondedAt(LocalDateTime.now());
        return partnerRequestRepository.save(request);
    }

    private void verifyStudentOwnership(PartnerRequest request, Long studentProfileId) {
        if (request.getStudentProfile() == null || !studentProfileId.equals(request.getStudentProfile().getId())) {
            throw new AccessDeniedException("Bạn không có quyền thao tác trên yêu cầu này.");
        }
    }

    private PartnerRequest getRequestOrThrow(Long requestId) {
        return partnerRequestRepository.findById(requestId)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy yêu cầu #" + requestId));
    }
}