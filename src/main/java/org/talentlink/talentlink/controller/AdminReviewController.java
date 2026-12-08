package org.talentlink.talentlink.controller;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.talentlink.talentlink.entity.StudentProfile;
import org.talentlink.talentlink.service.AdminReviewService;

import java.security.Principal;

@Controller
@RequestMapping({"/admin/reviews", "/admin/approvals"})
public class AdminReviewController {

    private final AdminReviewService adminReviewService;

    public AdminReviewController(AdminReviewService adminReviewService) {
        this.adminReviewService = adminReviewService;
    }

    @GetMapping
    public String listPendingReviews(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            Model model
    ) {
        Page<StudentProfile> reviewPage = adminReviewService.getPendingReviews(page, size);

        model.addAttribute("reviewPage", reviewPage);
        model.addAttribute("profiles", reviewPage.getContent());
        model.addAttribute("currentPage", reviewPage.getNumber());
        model.addAttribute("totalPages", reviewPage.getTotalPages());
        model.addAttribute("pageSize", reviewPage.getSize());

        return "admin/reviews";
    }

    @GetMapping("/{id}")
    public String viewReviewDetail(
            @PathVariable("id") Long id,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        try {
            StudentProfile profile = adminReviewService.getProfileForReview(id);
            model.addAttribute("profile", profile);
            model.addAttribute("reviewLogs", adminReviewService.getReviewLogs(id));
            return "admin/review-detail";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/admin/reviews";
        }
    }

    @PostMapping("/{id}/approve")
    public String approveProfile(
            @PathVariable("id") Long id,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            Principal principal,
            RedirectAttributes redirectAttributes
    ) {
        String reviewerEmail = principal != null ? principal.getName() : null;
        try {
            adminReviewService.approveProfile(id, reviewerEmail);
            redirectAttributes.addFlashAttribute("successMessage", "Đã duyệt hồ sơ sinh viên và chuyển sang trạng thái Công khai.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }

        redirectAttributes.addAttribute("page", page);
        redirectAttributes.addAttribute("size", size);
        return "redirect:/admin/reviews";
    }

    @PostMapping("/{id}/reject")
    public String rejectProfile(
            @PathVariable("id") Long id,
            @RequestParam(name = "reason", required = false) String reason,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            Principal principal,
            RedirectAttributes redirectAttributes
    ) {
        String reviewerEmail = principal != null ? principal.getName() : null;
        try {
            adminReviewService.rejectProfile(id, reviewerEmail, reason);
            redirectAttributes.addFlashAttribute("successMessage", "Đã từ chối hồ sơ sinh viên.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }

        redirectAttributes.addAttribute("page", page);
        redirectAttributes.addAttribute("size", size);
        return "redirect:/admin/reviews";
    }
}
