package org.talentlink.talentlink.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.talentlink.talentlink.entity.User;
import org.talentlink.talentlink.entity.enums.RequestStatus;
import org.talentlink.talentlink.repository.UserRepository;
import org.talentlink.talentlink.service.PartnerRequestService;

@Controller
@RequestMapping("/admin/partner-requests")
@RequiredArgsConstructor
public class AdminPartnerRequestController {

    private final PartnerRequestService partnerRequestService;
    private final UserRepository userRepository;

    @GetMapping
    public String listRequests(
            @RequestParam(required = false) RequestStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model
    ) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.max(size, 1));
        model.addAttribute("requestPage", partnerRequestService.getAdminRequests(status, pageable));
        model.addAttribute("statuses", RequestStatus.values());
        model.addAttribute("selectedStatus", status);
        return "admin/partner-requests";
    }

    @PostMapping("/{id}/forward")
    public String forwardToStudent(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes
    ) {
        Long adminUserId = resolveUserId(userDetails);
        try {
            partnerRequestService.forwardToStudent(id, adminUserId);
            redirectAttributes.addFlashAttribute("successMessage", "Đã chuyển yêu cầu cho sinh viên.");
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/partner-requests";
    }

    @PostMapping("/{id}/cancel")
    public String cancelRequest(
            @PathVariable Long id,
            @RequestParam(required = false) String reason,
            RedirectAttributes redirectAttributes
    ) {
        try {
            partnerRequestService.cancelByAdmin(id, reason);
            redirectAttributes.addFlashAttribute("successMessage", "Đã hủy yêu cầu.");
        } catch (IllegalStateException | IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/partner-requests";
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