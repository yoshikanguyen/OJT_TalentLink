package org.talentlink.talentlink.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.talentlink.talentlink.dto.CompanyUpdateForm;
import org.talentlink.talentlink.entity.Company;
import org.talentlink.talentlink.entity.PartnerProfile;
import org.talentlink.talentlink.entity.User;
import org.talentlink.talentlink.repository.CompanyRepository;
import org.talentlink.talentlink.repository.PartnerProfileRepository;

@Service
public class CompanyService {

    private final ProfileService profileService;
    private final PartnerProfileRepository partnerProfileRepository;
    private final CompanyRepository companyRepository;
    private final CompanyLogoStorageService companyLogoStorageService;

    public CompanyService(ProfileService profileService,
                          PartnerProfileRepository partnerProfileRepository,
                          CompanyRepository companyRepository,
                          CompanyLogoStorageService companyLogoStorageService) {
        this.profileService = profileService;
        this.partnerProfileRepository = partnerProfileRepository;
        this.companyRepository = companyRepository;
        this.companyLogoStorageService = companyLogoStorageService;
    }

    @Transactional(readOnly = true)
    public Company getCompanyByPartnerEmail(String email) {
        PartnerProfile partnerProfile = getPartnerProfileByEmail(email);
        return partnerProfile.getCompany();
    }

    @Transactional(readOnly = true)
    public CompanyUpdateForm getCompanyForm(String email) {
        Company company = getCompanyByPartnerEmail(email);
        CompanyUpdateForm form = new CompanyUpdateForm();
        form.setName(company.getName());
        form.setIndustry(company.getIndustry());
        form.setCompanySize(company.getCompanySize());
        form.setAddress(company.getAddress());
        form.setWebsite(company.getWebsite());
        form.setDescription(company.getDescription());
        return form;
    }

    @Transactional
    public void updateCompany(String email, CompanyUpdateForm form) {
        PartnerProfile partnerProfile = getPartnerProfileByEmail(email);
        Company company = partnerProfile.getCompany();

        String normalizedName = (form.getName() == null) ? "" : form.getName().trim();
        if (normalizedName.isEmpty()) {
            throw new IllegalArgumentException("Tên công ty không được để trống.");
        }
        if (companyRepository.existsByNameIgnoreCaseAndIdNot(normalizedName, company.getId())) {
            throw new IllegalArgumentException("Tên công ty đã tồn tại.");
        }

        String oldLogoUrl = company.getLogoUrl();

        company.setName(normalizedName);
        company.setIndustry(normalizeNullable(form.getIndustry()));
        company.setCompanySize(normalizeNullable(form.getCompanySize()));
        company.setAddress(normalizeNullable(form.getAddress()));
        company.setWebsite(normalizeNullable(form.getWebsite()));
        company.setDescription(normalizeNullable(form.getDescription()));

        MultipartFile logoFile = form.getLogoFile();
        boolean hasNewLogo = logoFile != null && !logoFile.isEmpty();

        if (hasNewLogo) {
            String newLogoUrl = companyLogoStorageService.saveLogo(logoFile);
            company.setLogoUrl(newLogoUrl);
            companyRepository.save(company);
            companyLogoStorageService.deleteLogoIfExists(oldLogoUrl);
        } else if (form.isRemoveLogo()) {
            company.setLogoUrl(null);
            companyRepository.save(company);
            companyLogoStorageService.deleteLogoIfExists(oldLogoUrl);
        } else {
            companyRepository.save(company);
        }
    }

    private PartnerProfile getPartnerProfileByEmail(String email) {
        User user = profileService.getCurrentUserByEmail(email);
        return partnerProfileRepository.findByUser_Id(user.getId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Tài khoản chưa liên kết hồ sơ đối tác (partner_profiles)."
                ));
    }

    private String normalizeNullable(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}