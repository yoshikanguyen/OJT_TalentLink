package org.talentlink.talentlink.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.talentlink.talentlink.entity.PartnerShortlist;
import org.talentlink.talentlink.entity.StudentProfile;
import org.talentlink.talentlink.entity.User;
import org.talentlink.talentlink.repository.PartnerShortlistRepository;
import org.talentlink.talentlink.repository.StudentProfileRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PartnerShortlistServiceTest {

    @Mock
    private PartnerShortlistRepository partnerShortlistRepository;

    @Mock
    private StudentProfileRepository studentProfileRepository;

    @Mock
    private ProfileService profileService;

    private PartnerShortlistService partnerShortlistService;

    private User partnerUser;
    private StudentProfile publicProfile;

    @BeforeEach
    void setUp() {
        partnerShortlistService = new PartnerShortlistService(
                partnerShortlistRepository,
                studentProfileRepository,
                profileService
        );

        partnerUser = new User();
        partnerUser.setId(200L);
        partnerUser.setEmail("partner@company.vn");

        User studentUser = new User();
        studentUser.setId(100L);
        studentUser.setFullName("Nguyễn Văn A");

        publicProfile = new StudentProfile();
        publicProfile.setId(10L);
        publicProfile.setUser(studentUser);
        publicProfile.setPrivacyStatus("PUBLIC");
    }

    @Test
    void addToShortlist_whenNotExists_shouldSaveNewItemWithoutConfirmation() {
        when(profileService.getCurrentUserByEmail("partner@company.vn")).thenReturn(partnerUser);
        when(studentProfileRepository.findById(10L)).thenReturn(Optional.of(publicProfile));
        when(partnerShortlistRepository.findByPartnerUser_IdAndStudentProfile_Id(200L, 10L))
                .thenReturn(Optional.empty());
        when(partnerShortlistRepository.save(any(PartnerShortlist.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var result = partnerShortlistService.addOrResolveDuplicate(
                10L, "Phù hợp vị trí Java Backend", null, "partner@company.vn"
        );

        assertFalse(result.requiresConfirmation());
        assertEquals("Phù hợp vị trí Java Backend", result.shortlistItem().getNote());

        ArgumentCaptor<PartnerShortlist> captor = ArgumentCaptor.forClass(PartnerShortlist.class);
        verify(partnerShortlistRepository).save(captor.capture());
        assertEquals(200L, captor.getValue().getPartnerUser().getId());
        assertEquals(10L, captor.getValue().getStudentProfile().getId());
        assertNotNull(captor.getValue().getCreatedAt());
    }

    @Test
    void addToShortlist_whenDuplicateWithoutChoice_shouldRequireConfirmationAndNotOverwriteNote() {
        PartnerShortlist existing = new PartnerShortlist();
        existing.setId(1L);
        existing.setPartnerUser(partnerUser);
        existing.setStudentProfile(publicProfile);
        existing.setNote("Ghi chú cũ");

        when(profileService.getCurrentUserByEmail("partner@company.vn")).thenReturn(partnerUser);
        when(studentProfileRepository.findById(10L)).thenReturn(Optional.of(publicProfile));
        when(partnerShortlistRepository.findByPartnerUser_IdAndStudentProfile_Id(200L, 10L))
                .thenReturn(Optional.of(existing));

        var result = partnerShortlistService.addOrResolveDuplicate(
                10L, "Ghi chú mới", null, "partner@company.vn"
        );

        assertTrue(result.requiresConfirmation());
        assertEquals("Ghi chú cũ", result.existingNote());
        assertEquals("Ghi chú mới", result.incomingNote());
        assertEquals("Ghi chú cũ", existing.getNote());
        verify(partnerShortlistRepository, never()).save(any());
    }

    @Test
    void addToShortlist_whenDuplicateAndUserChoosesKeepExisting_shouldKeepOldNoteAndNotCreateDuplicate() {
        PartnerShortlist existing = new PartnerShortlist();
        existing.setId(1L);
        existing.setPartnerUser(partnerUser);
        existing.setStudentProfile(publicProfile);
        existing.setNote("Ghi chú cũ");

        when(profileService.getCurrentUserByEmail("partner@company.vn")).thenReturn(partnerUser);
        when(studentProfileRepository.findById(10L)).thenReturn(Optional.of(publicProfile));
        when(partnerShortlistRepository.findByPartnerUser_IdAndStudentProfile_Id(200L, 10L))
                .thenReturn(Optional.of(existing));

        var result = partnerShortlistService.addOrResolveDuplicate(
                10L, "Ghi chú mới", false, "partner@company.vn"
        );

        assertFalse(result.requiresConfirmation());
        assertEquals("Ghi chú cũ", existing.getNote());
        verify(partnerShortlistRepository, never()).save(any());
    }

    @Test
    void addToShortlist_whenDuplicateAndUserChoosesUpdate_shouldUpdateNoteWithoutCreatingDuplicate() {
        PartnerShortlist existing = new PartnerShortlist();
        existing.setId(1L);
        existing.setPartnerUser(partnerUser);
        existing.setStudentProfile(publicProfile);
        existing.setNote("Ghi chú cũ");

        when(profileService.getCurrentUserByEmail("partner@company.vn")).thenReturn(partnerUser);
        when(studentProfileRepository.findById(10L)).thenReturn(Optional.of(publicProfile));
        when(partnerShortlistRepository.findByPartnerUser_IdAndStudentProfile_Id(200L, 10L))
                .thenReturn(Optional.of(existing));
        when(partnerShortlistRepository.save(existing)).thenReturn(existing);

        var result = partnerShortlistService.addOrResolveDuplicate(
                10L, "Ghi chú mới cập nhật", true, "partner@company.vn"
        );

        assertFalse(result.requiresConfirmation());
        assertEquals("Ghi chú mới cập nhật", existing.getNote());
        assertNotNull(existing.getUpdatedAt());
        verify(partnerShortlistRepository, times(1)).save(existing);
    }

    @Test
    void addToShortlist_whenProfileNotPublic_shouldThrow404() {
        publicProfile.setPrivacyStatus("PRIVATE");
        when(profileService.getCurrentUserByEmail("partner@company.vn")).thenReturn(partnerUser);
        when(studentProfileRepository.findById(10L)).thenReturn(Optional.of(publicProfile));

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> partnerShortlistService.addOrResolveDuplicate(10L, "Note", null, "partner@company.vn")
        );

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(partnerShortlistRepository, never()).save(any());
    }

    @Test
    void getMyShortlist_shouldReturnPagedResultForCurrentPartner() {
        PartnerShortlist item = new PartnerShortlist();
        item.setId(1L);
        item.setPartnerUser(partnerUser);
        item.setStudentProfile(publicProfile);
        item.setNote("Ứng viên tiềm năng");

        Pageable pageable = PageRequest.of(0, 10);
        Page<PartnerShortlist> expectedPage = new PageImpl<>(List.of(item), pageable, 1);

        when(profileService.getCurrentUserByEmail("partner@company.vn")).thenReturn(partnerUser);
        when(partnerShortlistRepository.findByPartnerUser_IdOrderByCreatedAtDesc(200L, pageable))
                .thenReturn(expectedPage);

        Page<PartnerShortlist> page = partnerShortlistService.getMyShortlist("partner@company.vn", 0, 10);

        assertEquals(1, page.getTotalElements());
        assertEquals("Ứng viên tiềm năng", page.getContent().get(0).getNote());
    }

    @Test
    void removeFromShortlist_shouldDeleteExistingItem() {
        PartnerShortlist existing = new PartnerShortlist();
        existing.setId(1L);
        existing.setPartnerUser(partnerUser);
        existing.setStudentProfile(publicProfile);

        when(profileService.getCurrentUserByEmail("partner@company.vn")).thenReturn(partnerUser);
        when(partnerShortlistRepository.findByPartnerUser_IdAndStudentProfile_Id(200L, 10L))
                .thenReturn(Optional.of(existing));

        partnerShortlistService.removeFromShortlist(10L, "partner@company.vn");

        verify(partnerShortlistRepository).delete(existing);
    }

    @Test
    void updateNote_whenNotInShortlist_shouldThrow404() {
        when(profileService.getCurrentUserByEmail("partner@company.vn")).thenReturn(partnerUser);
        when(partnerShortlistRepository.findByPartnerUser_IdAndStudentProfile_Id(200L, 10L))
                .thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> partnerShortlistService.updateNote(10L, "Ghi chú mới", "partner@company.vn")
        );

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(partnerShortlistRepository, never()).save(any());
    }

    @Test
    void getShortlistedProfileIds_whenEmailBlank_shouldReturnEmptySet() {
        assertTrue(partnerShortlistService.getShortlistedProfileIds("  ").isEmpty());
        verifyNoInteractions(partnerShortlistRepository);
    }
}