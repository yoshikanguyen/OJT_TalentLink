package org.talentlink.talentlink.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.talentlink.talentlink.entity.User;
import org.talentlink.talentlink.repository.UserRepository;
import org.talentlink.talentlink.service.NotificationService;

@ControllerAdvice
@RequiredArgsConstructor
public class NotificationHeaderAdvice {

    private final NotificationService notificationService;
    private final UserRepository userRepository;

    @ModelAttribute("unreadNotificationCount")
    public long unreadNotificationCount(@AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            return 0L;
        }
        return userRepository.findByEmailIgnoreCase(userDetails.getUsername())
                .map(User::getId)
                .map(notificationService::countUnread)
                .orElse(0L);
    }
}