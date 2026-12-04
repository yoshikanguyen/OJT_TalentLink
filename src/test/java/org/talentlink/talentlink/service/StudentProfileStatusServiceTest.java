package org.talentlink.talentlink.service;

import org.junit.jupiter.api.Test;
import org.talentlink.talentlink.service.StudentProfileStatusService.ProfileStatus;

import static org.junit.jupiter.api.Assertions.*;

class StudentProfileStatusServiceTest {

    private final StudentProfileStatusService service = new StudentProfileStatusService();

    @Test
    void submitForReview_whenPrivateAndEligible_shouldMoveToPendingReview() {
        assertEquals(ProfileStatus.PENDING_REVIEW, service.submitForReview(ProfileStatus.PRIVATE, 60, 3));
    }

    @Test
    void submitForReview_whenRejectedAndEligible_shouldMoveToPendingReview() {
        assertEquals(ProfileStatus.PENDING_REVIEW, service.submitForReview(ProfileStatus.REJECTED, 80, 4));
    }

    @Test
    void submitForReview_whenCompletionBelow60_shouldThrow() {
        assertThrows(IllegalStateException.class,
                () -> service.submitForReview(ProfileStatus.PRIVATE, 59, 3));
    }

    @Test
    void submitForReview_whenSkillsLessThan3_shouldThrow() {
        assertThrows(IllegalStateException.class,
                () -> service.submitForReview(ProfileStatus.PRIVATE, 70, 2));
    }

    @Test
    void submitForReview_whenAlreadyPublic_shouldThrow() {
        assertThrows(IllegalStateException.class,
                () -> service.submitForReview(ProfileStatus.PUBLIC, 100, 5));
    }

    @Test
    void withdrawToPrivate_fromAnyStatus_shouldReturnPrivate() {
        assertEquals(ProfileStatus.PRIVATE, service.withdrawToPrivate(ProfileStatus.PENDING_REVIEW));
        assertEquals(ProfileStatus.PRIVATE, service.withdrawToPrivate(ProfileStatus.PUBLIC));
        assertEquals(ProfileStatus.PRIVATE, service.withdrawToPrivate(ProfileStatus.REJECTED));
    }

    @Test
    void approveAndReject_onlyFromPendingReview_shouldSucceedOrThrow() {
        assertEquals(ProfileStatus.PUBLIC, service.approveToPublic(ProfileStatus.PENDING_REVIEW));
        assertEquals(ProfileStatus.REJECTED, service.rejectFromReview(ProfileStatus.PENDING_REVIEW));

        assertThrows(IllegalStateException.class, () -> service.approveToPublic(ProfileStatus.PRIVATE));
        assertThrows(IllegalStateException.class, () -> service.rejectFromReview(ProfileStatus.PUBLIC));
    }
}