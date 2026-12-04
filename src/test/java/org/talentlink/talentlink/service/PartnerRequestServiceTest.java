package org.talentlink.talentlink.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.talentlink.talentlink.dto.CreatePartnerRequestForm;
import org.talentlink.talentlink.entity.PartnerRequest;
import org.talentlink.talentlink.entity.StudentProfile;
import org.talentlink.talentlink.entity.User;
import org.talentlink.talentlink.entity.enums.RequestMode;
import org.talentlink.talentlink.entity.enums.RequestStatus;
import org.talentlink.talentlink.exception.DuplicateActiveRequestException;
import org.talentlink.talentlink.repository.PartnerRequestRepository;
import org.talentlink.talentlink.repository.StudentProfileRepository;
import org.talentlink.talentlink.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PartnerRequestServiceTest {

    @Mock
    private PartnerRequestRepository partnerRequestRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private StudentProfileRepository studentProfileRepository;

    @InjectMocks
    private PartnerRequestService partnerRequestService;

    private User partnerUser;
    private StudentProfile studentProfile;

    @BeforeEach
    void setUp() {
        partnerUser = new User();
        partnerUser.setId(10L);

        studentProfile = new StudentProfile();
        studentProfile.setId(25L);
    }

    @Test
    @DisplayName("Tạo yêu cầu thành công khi dữ liệu hợp lệ và chưa có yêu cầu đang xử lý")
    void createRequest_Success() {
        LocalDateTime futureTime = LocalDateTime.now().plusDays(2);
        CreatePartnerRequestForm form = CreatePartnerRequestForm.builder()
                .position("  Backend Java Intern  ")
                .mode(RequestMode.ONLINE)
                .proposedAt(futureTime)
                .note("  Phỏng vấn vòng kỹ thuật  ")
                .build();

        when(partnerRequestRepository.existsByPartnerUser_IdAndStudentProfile_IdAndStatusIn(
                eq(10L), eq(25L), anyList()
        )).thenReturn(false);
        when(userRepository.findById(10L)).thenReturn(Optional.of(partnerUser));
        when(studentProfileRepository.findById(25L)).thenReturn(Optional.of(studentProfile));
        when(partnerRequestRepository.save(any(PartnerRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PartnerRequest result = partnerRequestService.createRequest(10L, 25L, form);

        assertNotNull(result);
        assertEquals("Backend Java Intern", result.getPosition());
        assertEquals(RequestMode.ONLINE, result.getMode());
        assertEquals(futureTime, result.getProposedAt());
        assertEquals("Phỏng vấn vòng kỹ thuật", result.getNote());
        assertEquals(RequestStatus.PENDING, result.getStatus());

        ArgumentCaptor<PartnerRequest> captor = ArgumentCaptor.forClass(PartnerRequest.class);
        verify(partnerRequestRepository).save(captor.capture());
        assertEquals(10L, captor.getValue().getPartnerUser().getId());
        assertEquals(25L, captor.getValue().getStudentProfile().getId());
    }

    @Test
    @DisplayName("Từ chối tạo yêu cầu khi thời gian đề xuất không sau hiện tại")
    void createRequest_ThrowsWhenProposedAtIsNotInFuture() {
        CreatePartnerRequestForm form = CreatePartnerRequestForm.builder()
                .position("Java Intern")
                .mode(RequestMode.OFFLINE)
                .proposedAt(LocalDateTime.now().minusMinutes(5))
                .build();

        assertThrows(IllegalArgumentException.class,
                () -> partnerRequestService.createRequest(10L, 25L, form));

        verifyNoInteractions(partnerRequestRepository, userRepository, studentProfileRepository);
    }

    @Test
    @DisplayName("Từ chối tạo mới khi đã có yêu cầu đang xử lý cho cùng ứng viên")
    void createRequest_ThrowsWhenActiveRequestAlreadyExists() {
        CreatePartnerRequestForm form = CreatePartnerRequestForm.builder()
                .position("Java Intern")
                .mode(RequestMode.ONLINE)
                .proposedAt(LocalDateTime.now().plusDays(1))
                .build();

        when(partnerRequestRepository.existsByPartnerUser_IdAndStudentProfile_IdAndStatusIn(
                eq(10L), eq(25L), anyList()
        )).thenReturn(true);

        assertThrows(DuplicateActiveRequestException.class,
                () -> partnerRequestService.createRequest(10L, 25L, form));

        verify(partnerRequestRepository, never()).save(any());
    }

    @Test
    @DisplayName("Lấy danh sách yêu cầu theo partnerUserId khi không lọc trạng thái")
    void getPartnerRequests_WithoutStatusFilter() {
        Pageable pageable = PageRequest.of(0, 10);
        PartnerRequest req = PartnerRequest.builder()
                .id(1L)
                .partnerUser(partnerUser)
                .studentProfile(studentProfile)
                .position("Java Developer")
                .mode(RequestMode.OFFLINE)
                .proposedAt(LocalDateTime.now().plusDays(3))
                .status(RequestStatus.PENDING)
                .build();

        Page<PartnerRequest> expectedPage = new PageImpl<>(List.of(req), pageable, 1);
        when(partnerRequestRepository.findByPartnerUser_IdOrderByCreatedAtDesc(10L, pageable))
                .thenReturn(expectedPage);

        Page<PartnerRequest> result = partnerRequestService.getPartnerRequests(10L, null, pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals("Java Developer", result.getContent().get(0).getPosition());
        verify(partnerRequestRepository).findByPartnerUser_IdOrderByCreatedAtDesc(10L, pageable);
    }

    @Test
    @DisplayName("Lấy danh sách yêu cầu theo partnerUserId có lọc theo trạng thái")
    void getPartnerRequests_WithStatusFilter() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<PartnerRequest> expectedPage = Page.empty(pageable);

        when(partnerRequestRepository.findByPartnerUser_IdAndStatusOrderByCreatedAtDesc(
                10L, RequestStatus.ACCEPTED, pageable
        )).thenReturn(expectedPage);

        Page<PartnerRequest> result = partnerRequestService.getPartnerRequests(10L, RequestStatus.ACCEPTED, pageable);

        assertTrue(result.isEmpty());
        verify(partnerRequestRepository).findByPartnerUser_IdAndStatusOrderByCreatedAtDesc(
                10L, RequestStatus.ACCEPTED, pageable
        );
    }

    @Test
    @DisplayName("Admin chuyển yêu cầu PENDING cho sinh viên thành công")
    void forwardToStudent_whenPending_shouldUpdateToForwarded() {
        User adminUser = new User();
        adminUser.setId(1L);

        PartnerRequest request = PartnerRequest.builder()
                .id(500L)
                .partnerUser(partnerUser)
                .studentProfile(studentProfile)
                .position("Backend Java")
                .mode(RequestMode.ONLINE)
                .proposedAt(LocalDateTime.now().plusDays(2))
                .status(RequestStatus.PENDING)
                .build();

        when(partnerRequestRepository.findById(500L)).thenReturn(Optional.of(request));
        when(userRepository.findById(1L)).thenReturn(Optional.of(adminUser));
        when(partnerRequestRepository.save(any(PartnerRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PartnerRequest result = partnerRequestService.forwardToStudent(500L, 1L);

        assertEquals(RequestStatus.FORWARDED, result.getStatus());
        assertEquals(adminUser, result.getForwardedByUser());
        assertNotNull(result.getForwardedAt());
        verify(partnerRequestRepository).save(request);
    }

    @Test
    @DisplayName("Từ chối chuyển tiếp khi yêu cầu không ở trạng thái PENDING")
    void forwardToStudent_whenNotPending_shouldThrowIllegalStateException() {
        PartnerRequest request = PartnerRequest.builder()
                .id(500L)
                .status(RequestStatus.FORWARDED)
                .build();

        when(partnerRequestRepository.findById(500L)).thenReturn(Optional.of(request));

        assertThrows(IllegalStateException.class,
                () -> partnerRequestService.forwardToStudent(500L, 1L));
        verify(partnerRequestRepository, never()).save(any());
    }

    @Test
    @DisplayName("Admin hủy yêu cầu khi đang ở trạng thái PENDING hoặc FORWARDED")
    void cancelByAdmin_whenPendingOrForwarded_shouldUpdateToCancelled() {
        PartnerRequest request = PartnerRequest.builder()
                .id(500L)
                .status(RequestStatus.FORWARDED)
                .build();

        when(partnerRequestRepository.findById(500L)).thenReturn(Optional.of(request));
        when(partnerRequestRepository.save(any(PartnerRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PartnerRequest result = partnerRequestService.cancelByAdmin(500L, "  Hủy theo yêu cầu  ");

        assertEquals(RequestStatus.CANCELLED, result.getStatus());
        assertEquals("Hủy theo yêu cầu", result.getCancellationReason());
        assertNotNull(result.getCancelledAt());
    }

    @Test
    @DisplayName("Không cho admin hủy yêu cầu đã ACCEPTED")
    void cancelByAdmin_whenAccepted_shouldThrowIllegalStateException() {
        PartnerRequest request = PartnerRequest.builder()
                .id(500L)
                .status(RequestStatus.ACCEPTED)
                .build();

        when(partnerRequestRepository.findById(500L)).thenReturn(Optional.of(request));

        assertThrows(IllegalStateException.class,
                () -> partnerRequestService.cancelByAdmin(500L, "Hủy"));
        verify(partnerRequestRepository, never()).save(any());
    }

    @Test
    @DisplayName("Sinh viên chấp nhận yêu cầu FORWARDED và cập nhật lịch hẹn mới")
    void acceptByStudent_whenForwardedAndConfirmedTimeInFuture_shouldAcceptAndUpdateProposedAt() {
        LocalDateTime confirmedAt = LocalDateTime.now().plusDays(4);
        PartnerRequest request = PartnerRequest.builder()
                .id(500L)
                .studentProfile(studentProfile)
                .proposedAt(LocalDateTime.now().plusDays(2))
                .status(RequestStatus.FORWARDED)
                .build();

        when(partnerRequestRepository.findById(500L)).thenReturn(Optional.of(request));
        when(partnerRequestRepository.save(any(PartnerRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PartnerRequest result = partnerRequestService.acceptByStudent(500L, 25L, confirmedAt);

        assertEquals(RequestStatus.ACCEPTED, result.getStatus());
        assertEquals(confirmedAt, result.getProposedAt());
        assertNull(result.getRejectionReason());
        assertNotNull(result.getRespondedAt());
    }

    @Test
    @DisplayName("Từ chối cho sinh viên thao tác yêu cầu không thuộc hồ sơ của mình")
    void acceptByStudent_whenWrongStudentProfile_shouldThrowAccessDeniedException() {
        PartnerRequest request = PartnerRequest.builder()
                .id(500L)
                .studentProfile(studentProfile)
                .status(RequestStatus.FORWARDED)
                .build();

        when(partnerRequestRepository.findById(500L)).thenReturn(Optional.of(request));

        assertThrows(org.springframework.security.access.AccessDeniedException.class,
                () -> partnerRequestService.acceptByStudent(500L, 999L, null));
        verify(partnerRequestRepository, never()).save(any());
    }

    @Test
    @DisplayName("Sinh viên từ chối yêu cầu FORWARDED khi có lý do hợp lệ")
    void rejectByStudent_whenForwardedAndValidReason_shouldReject() {
        PartnerRequest request = PartnerRequest.builder()
                .id(500L)
                .studentProfile(studentProfile)
                .status(RequestStatus.FORWARDED)
                .build();

        when(partnerRequestRepository.findById(500L)).thenReturn(Optional.of(request));
        when(partnerRequestRepository.save(any(PartnerRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PartnerRequest result = partnerRequestService.rejectByStudent(500L, 25L, "  Bận lịch học  ");

        assertEquals(RequestStatus.REJECTED, result.getStatus());
        assertEquals("Bận lịch học", result.getRejectionReason());
        assertNotNull(result.getRespondedAt());
    }

    @Test
    @DisplayName("Từ chối khi sinh viên không nhập lý do từ chối")
    void rejectByStudent_whenBlankReason_shouldThrowIllegalArgumentException() {
        PartnerRequest request = PartnerRequest.builder()
                .id(500L)
                .studentProfile(studentProfile)
                .status(RequestStatus.FORWARDED)
                .build();

        when(partnerRequestRepository.findById(500L)).thenReturn(Optional.of(request));

        assertThrows(IllegalArgumentException.class,
                () -> partnerRequestService.rejectByStudent(500L, 25L, "   "));
        verify(partnerRequestRepository, never()).save(any());
    }

    @Test
    @DisplayName("Sinh viên lọc trạng thái PENDING sẽ trả về trang rỗng vì chưa được chuyển")
    void getStudentRequests_whenPendingFilter_shouldReturnEmptyPage() {
        Pageable pageable = PageRequest.of(0, 10);

        Page<PartnerRequest> result = partnerRequestService.getStudentRequests(25L, RequestStatus.PENDING, pageable);

        assertTrue(result.isEmpty());
        verify(partnerRequestRepository, never())
                .findByStudentProfile_IdAndStatusOrderByCreatedAtDesc(any(), any(), any());
    }

    @Test
    @DisplayName("Admin lấy toàn bộ danh sách yêu cầu khi không truyền bộ lọc trạng thái")
    void getAdminRequests_withoutStatusFilter_shouldReturnAll() {
        Pageable pageable = PageRequest.of(0, 10);
        PartnerRequest request = PartnerRequest.builder().id(500L).status(RequestStatus.PENDING).build();
        when(partnerRequestRepository.findAllByOrderByCreatedAtDesc(pageable))
                .thenReturn(new PageImpl<>(List.of(request), pageable, 1));

        Page<PartnerRequest> result = partnerRequestService.getAdminRequests(null, pageable);

        assertEquals(1, result.getTotalElements());
        verify(partnerRequestRepository).findAllByOrderByCreatedAtDesc(pageable);
    }
}