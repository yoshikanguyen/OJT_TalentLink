package org.talentlink.talentlink.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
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
import org.talentlink.talentlink.entity.StudentProfile;
import org.talentlink.talentlink.entity.User;
import org.talentlink.talentlink.entity.enums.RequestStatus;
import org.talentlink.talentlink.repository.StudentProfileRepository;
import org.talentlink.talentlink.repository.UserRepository;
import org.talentlink.talentlink.service.PartnerRequestService;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/student/my-requests")
@RequiredArgsConstructor
public class StudentRequestController {

    private final PartnerRequestService partnerRequestService;
    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;

    @GetMapping
    public String listRequests(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(required = false) RequestStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model
    ) {
        Long studentProfileId = resolveStudentProfileId(userDetails);
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.max(size, 1));

        model.addAttribute("requestPage", partnerRequestService.getStudentRequests(studentProfileId, status, pageable));
        model.addAttribute("statuses", RequestStatus.values());
        model.addAttribute("selectedStatus", status);
        return "student/my-requests";
    }

    @PostMapping("/{id}/accept")
    public String acceptRequest(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime confirmedProposedAt,
            RedirectAttributes redirectAttributes
    ) {
        Long studentProfileId = resolveStudentProfileId(userDetails);
        try {
            partnerRequestService.acceptByStudent(id, studentProfileId, confirmedProposedAt);
            redirectAttributes.addFlashAttribute("successMessage", "Đã chấp nhận và chốt lịch hẹn.");
        } catch (IllegalStateException | IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/student/my-requests";
    }

    @PostMapping("/{id}/reject")
    public String rejectRequest(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam String rejectionReason,
            RedirectAttributes redirectAttributes
    ) {
        Long studentProfileId = resolveStudentProfileId(userDetails);
        try {
            partnerRequestService.rejectByStudent(id, studentProfileId, rejectionReason);
            redirectAttributes.addFlashAttribute("successMessage", "Đã từ chối yêu cầu.");
        } catch (IllegalStateException | IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/student/my-requests";
    }

    private Long resolveStudentProfileId(UserDetails userDetails) {
        if (userDetails == null) {
            throw new IllegalStateException("Chưa đăng nhập.");
        }
        User user = userRepository.findByEmailIgnoreCase(userDetails.getUsername())
                .orElseThrow(() -> new IllegalStateException("Không tìm thấy tài khoản."));
        return studentProfileRepository.findByUser_Id(user.getId())
                .map(StudentProfile::getId)
                .orElseThrow(() -> new IllegalStateException("Không tìm thấy hồ sơ sinh viên."));
    }
}