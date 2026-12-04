package org.talentlink.talentlink.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.talentlink.talentlink.entity.PartnerShortlist;
import org.talentlink.talentlink.entity.StudentProfile;
import org.talentlink.talentlink.entity.User;
import org.talentlink.talentlink.repository.PartnerShortlistRepository;
import org.talentlink.talentlink.repository.StudentProfileRepository;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class PartnerShortlistService {

    private final PartnerShortlistRepository partnerShortlistRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final ProfileService profileService;

    public PartnerShortlistService(PartnerShortlistRepository partnerShortlistRepository,
                                   StudentProfileRepository studentProfileRepository,
                                   ProfileService profileService) {
        this.partnerShortlistRepository = partnerShortlistRepository;
        this.studentProfileRepository = studentProfileRepository;
        this.profileService = profileService;
    }

    public record ShortlistAddResult(
            boolean requiresConfirmation,
            Long studentProfileId,
            String existingNote,
            String incomingNote,
            PartnerShortlist shortlistItem
    ) {
        public static ShortlistAddResult saved(PartnerShortlist item) {
            return new ShortlistAddResult(
                    false,
                    item.getStudentProfile() != null ? item.getStudentProfile().getId() : null,
                    item.getNote(),
                    item.getNote(),
                    item
            );
        }

        public static ShortlistAddResult confirmationNeeded(Long studentProfileId,
                                                            String existingNote,
                                                            String incomingNote) {
            return new ShortlistAddResult(true, studentProfileId, existingNote, incomingNote, null);
        }
    }

    @Transactional
    public ShortlistAddResult addOrResolveDuplicate(Long studentProfileId,
                                                    String note,
                                                    Boolean updateExistingNote,
                                                    String partnerEmail) {
        User partnerUser = profileService.getCurrentUserByEmail(partnerEmail);

        StudentProfile profile = studentProfileRepository.findById(studentProfileId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy hồ sơ ứng viên"));

        if (profile.getPrivacyStatus() == null || !"PUBLIC".equalsIgnoreCase(profile.getPrivacyStatus().trim())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Hồ sơ không ở trạng thái công khai");
        }

        String normalizedNote = (note != null && !note.isBlank()) ? note.trim() : null;

        return partnerShortlistRepository.findByPartnerUser_IdAndStudentProfile_Id(partnerUser.getId(), profile.getId())
                .map(existing -> {
                    if (updateExistingNote == null) {
                        return ShortlistAddResult.confirmationNeeded(
                                profile.getId(),
                                existing.getNote(),
                                normalizedNote
                        );
                    }
                    if (Boolean.TRUE.equals(updateExistingNote)) {
                        existing.setNote(normalizedNote);
                        existing.setUpdatedAt(LocalDateTime.now());
                        PartnerShortlist updated = partnerShortlistRepository.save(existing);
                        return ShortlistAddResult.saved(updated);
                    }
                    return ShortlistAddResult.saved(existing);
                })
                .orElseGet(() -> {
                    PartnerShortlist item = new PartnerShortlist();
                    item.setPartnerUser(partnerUser);
                    item.setStudentProfile(profile);
                    item.setNote(normalizedNote);
                    item.setCreatedAt(LocalDateTime.now());
                    PartnerShortlist saved = partnerShortlistRepository.save(item);
                    return ShortlistAddResult.saved(saved);
                });
    }

    @Transactional
    public void updateNote(Long studentProfileId, String note, String partnerEmail) {
        User partnerUser = profileService.getCurrentUserByEmail(partnerEmail);
        PartnerShortlist existing = partnerShortlistRepository
                .findByPartnerUser_IdAndStudentProfile_Id(partnerUser.getId(), studentProfileId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ứng viên không có trong shortlist"));

        existing.setNote((note != null && !note.isBlank()) ? note.trim() : null);
        existing.setUpdatedAt(LocalDateTime.now());
        partnerShortlistRepository.save(existing);
    }

    @Transactional
    public void removeFromShortlist(Long studentProfileId, String partnerEmail) {
        User partnerUser = profileService.getCurrentUserByEmail(partnerEmail);
        partnerShortlistRepository.findByPartnerUser_IdAndStudentProfile_Id(partnerUser.getId(), studentProfileId)
                .ifPresent(partnerShortlistRepository::delete);
    }

    @Transactional(readOnly = true)
    public Page<PartnerShortlist> getMyShortlist(String partnerEmail, int page, int size) {
        int safePage = Math.max(0, page);
        int safeSize = Math.min(Math.max(1, size), 50);
        User partnerUser = profileService.getCurrentUserByEmail(partnerEmail);
        Pageable pageable = PageRequest.of(safePage, safeSize);
        return partnerShortlistRepository.findByPartnerUser_IdOrderByCreatedAtDesc(partnerUser.getId(), pageable);
    }

    @Transactional(readOnly = true)
    public Set<Long> getShortlistedProfileIds(String partnerEmail) {
        if (partnerEmail == null || partnerEmail.isBlank()) {
            return Collections.emptySet();
        }
        User partnerUser = profileService.getCurrentUserByEmail(partnerEmail);
        return partnerShortlistRepository.findByPartnerUser_Id(partnerUser.getId()).stream()
                .map(item -> item.getStudentProfile().getId())
                .collect(Collectors.toSet());
    }
}