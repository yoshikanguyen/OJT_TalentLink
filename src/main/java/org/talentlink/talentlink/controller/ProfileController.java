package org.talentlink.talentlink.controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.talentlink.talentlink.dto.ProfileUpdateForm;
import org.talentlink.talentlink.entity.User;
import org.talentlink.talentlink.service.*;

import java.security.Principal;

@Controller
@RequestMapping("/me/profile")
public class ProfileController {

    private final ProfileService profileService;
    private final EducationService educationService;
    private final StudentSkillService studentSkillService;
    private final StudentProjectService studentProjectService;
    private final StudentCertificateService studentCertificateService;
    private final ProfileCompletionService profileCompletionService;

    public ProfileController(ProfileService profileService,
                             EducationService educationService,
                             StudentSkillService studentSkillService,
                             StudentProjectService studentProjectService,
                             StudentCertificateService studentCertificateService,
                             ProfileCompletionService profileCompletionService) {
        this.profileService = profileService;
        this.educationService = educationService;
        this.studentSkillService = studentSkillService;
        this.studentProjectService = studentProjectService;
        this.studentCertificateService = studentCertificateService;
        this.profileCompletionService = profileCompletionService;
    }

    @GetMapping
    public String showProfile(Principal principal, Model model) {
        User currentUser = profileService.getCurrentUserByEmail(principal.getName());
        populateProfileViewAttributes(currentUser, model);
        if (!model.containsAttribute("profileForm")) {
            model.addAttribute("profileForm", profileService.getProfileForm(principal.getName()));
        }
        return "me/profile";
    }

    @PostMapping
    public String updateProfile(
            @Valid @ModelAttribute("profileForm") ProfileUpdateForm form,
            BindingResult bindingResult,
            Principal principal,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasFieldErrors("dateOfBirth")) {
            FieldError dobError = bindingResult.getFieldError("dateOfBirth");
            if (dobError != null && "typeMismatch".equals(dobError.getCode())) {
                bindingResult.rejectValue("dateOfBirth", "invalid.date", "Ngày sinh không đúng định dạng (yyyy-MM-dd)");
            }
        }

        User currentUser = profileService.getCurrentUserByEmail(principal.getName());

        if (bindingResult.hasErrors()) {
            populateProfileViewAttributes(currentUser, model);
            return "me/profile";
        }

        try {
            profileService.updateProfile(principal.getName(), form);
        } catch (IllegalArgumentException ex) {
            bindingResult.rejectValue("avatarFile", "invalid.avatar", ex.getMessage());
            populateProfileViewAttributes(currentUser, model);
            return "me/profile";
        }

        redirectAttributes.addFlashAttribute("successMessage", "Cập nhật hồ sơ thành công.");
        return "redirect:/me/profile";
    }

    private void populateProfileViewAttributes(User currentUser, Model model) {
        model.addAttribute("userEmail", currentUser.getEmail());
        model.addAttribute("avatarUrl", currentUser.getAvatarUrl());
        model.addAttribute("avatarInitial", resolveInitial(currentUser.getFullName(), currentUser.getEmail()));
        model.addAttribute("educations", educationService.getEducationsForUser(currentUser.getEmail()));
        populateSkillAttributes(currentUser, model);
    }

    private void populateSkillAttributes(User currentUser, Model model) {
        Long studentProfileId = profileService.resolveStudentProfileIdByEmail(currentUser.getEmail());
        var educations = educationService.getEducationsForUser(currentUser.getEmail());
        var groupedSkills = studentSkillService.findGroupedByCategory(studentProfileId);
        var projects = studentProjectService.getProjectsByStudentId(studentProfileId);
        var certificates = studentCertificateService.getCertificatesByStudentProfileId(studentProfileId);

        model.addAttribute("educations", educations);
        model.addAttribute("groupedSkills", groupedSkills);
        model.addAttribute("projects", projects);
        model.addAttribute("certificates", certificates);
        model.addAttribute("profileCompletion", profileCompletionService.calculate(
                currentUser, educations, groupedSkills, projects, certificates
        ));
    }

    private String resolveInitial(String fullName, String email) {
        String source = (fullName != null && !fullName.isBlank()) ? fullName.trim() : email;
        if (source == null || source.isBlank()) {
            return "?";
        }
        int codePoint = source.codePointAt(0);
        return new String(Character.toChars(codePoint)).toUpperCase();
    }
}
