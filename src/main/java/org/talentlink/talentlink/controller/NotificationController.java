package org.talentlink.talentlink.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.talentlink.talentlink.entity.Notification;
import org.talentlink.talentlink.entity.User;
import org.talentlink.talentlink.repository.UserRepository;
import org.talentlink.talentlink.service.NotificationService;

@Controller
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;
    private final UserRepository userRepository;

    @GetMapping
    public String listNotifications(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "false") boolean unreadOnly,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model
    ) {
        Long userId = resolveUserId(userDetails);
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50));

        model.addAttribute("notificationPage", notificationService.getUserNotifications(userId, unreadOnly, pageable));
        model.addAttribute("unreadOnly", unreadOnly);
        return "notifications/list";
    }

    @PostMapping("/{id}/open")
    public String openNotification(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes
    ) {
        Long userId = resolveUserId(userDetails);
        try {
            Notification notification = notificationService.markAsReadAndGetTarget(id, userId);
            String target = notification.getTargetUrl();
            if (target == null || !target.startsWith("/")) {
                target = "/notifications";
            }
            return "redirect:" + target;
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/notifications";
        }
    }

    @PostMapping("/read-all")
    public String markAllAsRead(
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes
    ) {
        Long userId = resolveUserId(userDetails);
        notificationService.markAllAsRead(userId);
        redirectAttributes.addFlashAttribute("successMessage", "Đã đánh dấu tất cả thông báo là đã đọc.");
        return "redirect:/notifications";
    }

    private Long resolveUserId(UserDetails userDetails) {
        if (userDetails == null) {
            throw new IllegalStateException("Chưa đăng nhập.");
        }
        return userRepository.findByEmailIgnoreCase(userDetails.getUsername())
                .map(User::getId)
                .orElseThrow(() -> new IllegalStateException("Không tìm thấy tài khoản."));
    }
}