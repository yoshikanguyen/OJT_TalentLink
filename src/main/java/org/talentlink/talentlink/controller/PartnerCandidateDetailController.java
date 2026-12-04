package org.talentlink.talentlink.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.talentlink.talentlink.dto.PublicCandidateProfileDto;
import org.talentlink.talentlink.service.ProfileViewService;

import java.security.Principal;

@Controller
@RequestMapping("/partner/candidates")
public class PartnerCandidateDetailController {

    private final ProfileViewService profileViewService;

    public PartnerCandidateDetailController(ProfileViewService profileViewService) {
        this.profileViewService = profileViewService;
    }

    @GetMapping("/{id}")
    public String viewCandidateDetail(
            @PathVariable("id") Long id,
            @RequestParam(name = "returnUrl", required = false) String returnUrl,
            Principal principal,
            Model model
    ) {
        String partnerEmail = (principal != null) ? principal.getName() : null;
        PublicCandidateProfileDto candidate = profileViewService.viewPublicCandidateProfile(id, partnerEmail);

        String safeBackUrl = (returnUrl != null && returnUrl.startsWith("/partner/candidates"))
                ? returnUrl
                : "/partner/candidates";

        model.addAttribute("candidate", candidate);
        model.addAttribute("backUrl", safeBackUrl);
        return "partner/candidate-detail";
    }
}
