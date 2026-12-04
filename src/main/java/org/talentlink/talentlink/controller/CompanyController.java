package org.talentlink.talentlink.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.talentlink.talentlink.dto.CompanyUpdateForm;
import org.talentlink.talentlink.entity.Company;
import org.talentlink.talentlink.service.CompanyService;

@Controller
@RequestMapping("/partner/company")
public class CompanyController {

    private final CompanyService companyService;

    public CompanyController(CompanyService companyService) {
        this.companyService = companyService;
    }

    @GetMapping
    public String viewAndEditCompany(Authentication authentication, Model model) {
        String email = authentication.getName();
        Company company = companyService.getCompanyByPartnerEmail(email);
        CompanyUpdateForm form = model.containsAttribute("companyForm")
                ? (CompanyUpdateForm) model.getAttribute("companyForm")
                : companyService.getCompanyForm(email);

        model.addAttribute("company", company);
        model.addAttribute("companyForm", form);
        return "partner/company";
    }

    @PostMapping
    public String updateCompany(@ModelAttribute("companyForm") CompanyUpdateForm form,
                                Authentication authentication,
                                RedirectAttributes redirectAttributes) {
        try {
            companyService.updateCompany(authentication.getName(), form);
            redirectAttributes.addFlashAttribute("successMessage", "Cập nhật thông tin công ty thành công.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            redirectAttributes.addFlashAttribute("companyForm", form);
        }
        return "redirect:/partner/company";
    }
}