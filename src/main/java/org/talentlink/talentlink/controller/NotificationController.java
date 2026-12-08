package org.talentlink.talentlink.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.talentlink.talentlink.entity.Notification;
import org.talentlink.talentlink.entity.User;
import org.talentlink.talentlink.repository.UserRepository;
import org.talentlink.talentlink.service.NotificationService;

import java.security.Principal;

@Controller
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;
    private final UserRepository userRepository;

    @GetMapping
    public String listNotifications(
            Principal principal,
            @RequestParam(defaultValue = "false") boolean unreadOnly,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model
    ) {
        if (principal == null || principal.getName() == null) {
            return "redirect:/login";
        }
        Long userId = resolveUserId(principal);
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50));

        model.addAttribute("notificationPage", notificationService.getUserNotifications(userId, unreadOnly, pageable));
        model.addAttribute("unreadOnly", unreadOnly);
        return "notifications/list";
    }

    @PostMapping("/{id}/open")
    public String openNotification(
            @PathVariable Long id,
            Principal principal,
            RedirectAttributes redirectAttributes
    ) {
        if (principal == null || principal.getName() == null) {
            return "redirect:/login";
        }
        Long userId = resolveUserId(principal);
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
            Principal principal,
            RedirectAttributes redirectAttributes
    ) {
        if (principal == null || principal.getName() == null) {
            return "redirect:/login";
        }
        Long userId = resolveUserId(principal);
        notificationService.markAllAsRead(userId);
        redirectAttributes.addFlashAttribute("successMessage", "Đã đánh dấu tất cả thông báo là đã đọc.");
        return "redirect:/notifications";
    }

    private Long resolveUserId(Principal principal) {
        return userRepository.findByEmailIgnoreCase(principal.getName())
                .map(User::getId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản."));
    }
}