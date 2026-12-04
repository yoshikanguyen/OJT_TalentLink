package org.talentlink.talentlink.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.talentlink.talentlink.dto.CreatePartnerRequestForm;
import org.talentlink.talentlink.entity.PartnerRequest;
import org.talentlink.talentlink.entity.User;
import org.talentlink.talentlink.entity.enums.RequestMode;
import org.talentlink.talentlink.entity.enums.RequestStatus;
import org.talentlink.talentlink.exception.DuplicateActiveRequestException;
import org.talentlink.talentlink.repository.UserRepository;
import org.talentlink.talentlink.service.PartnerRequestService;

@Controller
@RequestMapping("/partner")
@RequiredArgsConstructor
public class PartnerRequestController {

    private final PartnerRequestService partnerRequestService;
    private final UserRepository userRepository;

    @PostMapping("/candidates/{studentProfileId}/requests")
    public String createRequest(
            @PathVariable Long studentProfileId,
            @Valid @ModelAttribute("requestForm") CreatePartnerRequestForm requestForm,
            BindingResult bindingResult,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute(
                    "org.springframework.validation.BindingResult.requestForm",
                    bindingResult
            );
            redirectAttributes.addFlashAttribute("requestForm", requestForm);
            redirectAttributes.addFlashAttribute("openRequestModal", true);
            return "redirect:/partner/candidates/" + studentProfileId;
        }

        Long partnerUserId = resolveCurrentUserId(userDetails);

        try {
            partnerRequestService.createRequest(partnerUserId, studentProfileId, requestForm);
            redirectAttributes.addFlashAttribute("successMessage", "Đã gửi yêu cầu phỏng vấn thành công.");
            return "redirect:/partner/requests";
        } catch (DuplicateActiveRequestException | IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("requestForm", requestForm);
            redirectAttributes.addFlashAttribute("requestErrorMessage", ex.getMessage());
            redirectAttributes.addFlashAttribute("openRequestModal", true);
            return "redirect:/partner/candidates/" + studentProfileId;
        }
    }

    @GetMapping("/requests")
    public String listRequests(
            @RequestParam(required = false) RequestStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal UserDetails userDetails,
            Model model
    ) {
        Long partnerUserId = resolveCurrentUserId(userDetails);
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50));
        Page<PartnerRequest> requestPage = partnerRequestService.getPartnerRequests(partnerUserId, status, pageable);

        model.addAttribute("requestPage", requestPage);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("statuses", RequestStatus.values());
        return "partner/requests";
    }

    private Long resolveCurrentUserId(UserDetails userDetails) {
        if (userDetails == null) {
            throw new IllegalStateException("Chưa đăng nhập.");
        }
        return userRepository.findByEmailIgnoreCase(userDetails.getUsername())
                .map(User::getId)
                .orElseThrow(() -> new IllegalStateException("Không tìm thấy tài khoản đối tác."));
    }
}
