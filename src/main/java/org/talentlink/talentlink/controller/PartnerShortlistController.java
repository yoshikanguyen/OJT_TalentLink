package org.talentlink.talentlink.controller;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.talentlink.talentlink.entity.PartnerShortlist;
import org.talentlink.talentlink.service.PartnerShortlistService;

import java.security.Principal;

@Controller
@RequestMapping("/partner/shortlist")
public class PartnerShortlistController {

    private final PartnerShortlistService partnerShortlistService;

    public PartnerShortlistController(PartnerShortlistService partnerShortlistService) {
        this.partnerShortlistService = partnerShortlistService;
    }

    @GetMapping
    public String viewShortlist(
            @RequestParam(name = "page", required = false, defaultValue = "0") int page,
            @RequestParam(name = "size", required = false, defaultValue = "10") int size,
            Principal principal,
            Model model
    ) {
        String email = principal != null ? principal.getName() : null;
        Page<PartnerShortlist> shortlistPage = partnerShortlistService.getMyShortlist(email, page, size);

        model.addAttribute("shortlistPage", shortlistPage);
        model.addAttribute("items", shortlistPage.getContent());
        model.addAttribute("currentPage", shortlistPage.getNumber());
        model.addAttribute("totalPages", shortlistPage.getTotalPages());
        model.addAttribute("pageSize", shortlistPage.getSize());
        return "partner/shortlist";
    }

    @PostMapping("/add")
    public String addShortlist(
            @RequestParam("studentProfileId") Long studentProfileId,
            @RequestParam(name = "note", required = false) String note,
            @RequestParam(name = "updateExistingNote", required = false) Boolean updateExistingNote,
            @RequestParam(name = "redirectUrl", required = false) String redirectUrl,
            Principal principal,
            RedirectAttributes redirectAttributes
    ) {
        String email = principal != null ? principal.getName() : null;
        PartnerShortlistService.ShortlistAddResult result =
                partnerShortlistService.addOrResolveDuplicate(studentProfileId, note, updateExistingNote, email);

        String targetUrl = sanitizeRedirectUrl(redirectUrl);

        if (result.requiresConfirmation()) {
            redirectAttributes.addFlashAttribute("shortlistConfirmRequired", true);
            redirectAttributes.addFlashAttribute("confirmStudentProfileId", result.studentProfileId());
            redirectAttributes.addFlashAttribute("existingNote", result.existingNote());
            redirectAttributes.addFlashAttribute("incomingNote", result.incomingNote());
            redirectAttributes.addFlashAttribute("confirmRedirectUrl", targetUrl);
            return "redirect:" + targetUrl;
        }

        if (Boolean.TRUE.equals(updateExistingNote)) {
            redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật ghi chú trong shortlist.");
        } else if (Boolean.FALSE.equals(updateExistingNote)) {
            redirectAttributes.addFlashAttribute("successMessage", "Đã giữ nguyên ghi chú cũ trong shortlist.");
        } else {
            redirectAttributes.addFlashAttribute("successMessage", "Đã thêm ứng viên vào shortlist.");
        }
        return "redirect:" + targetUrl;
    }

    @PostMapping("/note")
    public String updateNote(
            @RequestParam("studentProfileId") Long studentProfileId,
            @RequestParam(name = "note", required = false) String note,
            @RequestParam(name = "redirectUrl", required = false) String redirectUrl,
            Principal principal,
            RedirectAttributes redirectAttributes
    ) {
        String email = principal != null ? principal.getName() : null;
        partnerShortlistService.updateNote(studentProfileId, note, email);
        redirectAttributes.addFlashAttribute("successMessage", "Đã lưu ghi chú.");
        return "redirect:" + sanitizeRedirectUrl(redirectUrl);
    }

    @PostMapping("/remove")
    public String removeShortlist(
            @RequestParam("studentProfileId") Long studentProfileId,
            @RequestParam(name = "redirectUrl", required = false) String redirectUrl,
            Principal principal,
            RedirectAttributes redirectAttributes
    ) {
        String email = principal != null ? principal.getName() : null;
        partnerShortlistService.removeFromShortlist(studentProfileId, email);
        redirectAttributes.addFlashAttribute("successMessage", "Đã bỏ ứng viên khỏi shortlist.");
        return "redirect:" + sanitizeRedirectUrl(redirectUrl);
    }

    private String sanitizeRedirectUrl(String url) {
        if (url != null && url.startsWith("/partner/")) {
            return url;
        }
        return "/partner/shortlist";
    }
}