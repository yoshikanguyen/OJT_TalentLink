package org.talentlink.talentlink.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.talentlink.talentlink.dto.CompanyUpdateForm;
import org.talentlink.talentlink.entity.Company;
import org.talentlink.talentlink.entity.PartnerProfile;
import org.talentlink.talentlink.entity.User;
import org.talentlink.talentlink.repository.CompanyRepository;
import org.talentlink.talentlink.repository.PartnerProfileRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CompanyServiceTest {

    @Mock
    private ProfileService profileService;

    @Mock
    private PartnerProfileRepository partnerProfileRepository;

    @Mock
    private CompanyRepository companyRepository;

    @Mock
    private CompanyLogoStorageService companyLogoStorageService;

    private CompanyService companyService;
    private User partnerUser;
    private Company company;
    private PartnerProfile partnerProfile;

    @BeforeEach
    void setUp() {
        companyService = new CompanyService(
                profileService,
                partnerProfileRepository,
                companyRepository,
                companyLogoStorageService
        );

        partnerUser = new User();
        partnerUser.setId(5L);
        partnerUser.setEmail("partner@example.com");

        company = new Company();
        company.setId(100L);
        company.setName("Old Company");
        company.setLogoUrl("/uploads/company-logos/old.png");

        partnerProfile = new PartnerProfile();
        partnerProfile.setId(20L);
        partnerProfile.setUser(partnerUser);
        partnerProfile.setCompany(company);
    }

    @Test
    void updateCompany_whenValidDataAndNewLogo_shouldUpdateFieldsAndReplaceLogo() {
        when(profileService.getCurrentUserByEmail("partner@example.com")).thenReturn(partnerUser);
        when(partnerProfileRepository.findByUser_Id(5L)).thenReturn(Optional.of(partnerProfile));
        when(companyRepository.existsByNameIgnoreCaseAndIdNot("TalentLink Corp", 100L)).thenReturn(false);

        MockMultipartFile newLogo = new MockMultipartFile(
                "logoFile",
                "new.png",
                "image/png",
                new byte[]{1, 2, 3}
        );
        when(companyLogoStorageService.saveLogo(newLogo)).thenReturn("/uploads/company-logos/new.png");

        CompanyUpdateForm form = new CompanyUpdateForm();
        form.setName("  TalentLink Corp  ");
        form.setIndustry("  IT / Software ");
        form.setCompanySize(" 100-250 ");
        form.setAddress(" TP.HCM ");
        form.setWebsite(" https://talentlink.example.com ");
        form.setDescription(" Giới thiệu công ty ");
        form.setLogoFile(newLogo);

        companyService.updateCompany("partner@example.com", form);

        assertEquals("TalentLink Corp", company.getName());
        assertEquals("IT / Software", company.getIndustry());
        assertEquals("100-250", company.getCompanySize());
        assertEquals("TP.HCM", company.getAddress());
        assertEquals("https://talentlink.example.com", company.getWebsite());
        assertEquals("Giới thiệu công ty", company.getDescription());
        assertEquals("/uploads/company-logos/new.png", company.getLogoUrl());

        verify(companyRepository).save(company);
        verify(companyLogoStorageService).deleteLogoIfExists("/uploads/company-logos/old.png");
    }

    @Test
    void updateCompany_whenNameBlank_shouldThrowAndNotSave() {
        when(profileService.getCurrentUserByEmail("partner@example.com")).thenReturn(partnerUser);
        when(partnerProfileRepository.findByUser_Id(5L)).thenReturn(Optional.of(partnerProfile));

        CompanyUpdateForm form = new CompanyUpdateForm();
        form.setName("   ");

        assertThrows(IllegalArgumentException.class,
                () -> companyService.updateCompany("partner@example.com", form));

        verify(companyRepository, never()).save(any());
        verify(companyLogoStorageService, never()).saveLogo(any());
    }

    @Test
    void updateCompany_whenRemoveLogoChecked_shouldClearLogoAndDeleteOldFile() {
        when(profileService.getCurrentUserByEmail("partner@example.com")).thenReturn(partnerUser);
        when(partnerProfileRepository.findByUser_Id(5L)).thenReturn(Optional.of(partnerProfile));
        when(companyRepository.existsByNameIgnoreCaseAndIdNot("Old Company", 100L)).thenReturn(false);

        CompanyUpdateForm form = new CompanyUpdateForm();
        form.setName("Old Company");
        form.setRemoveLogo(true);

        companyService.updateCompany("partner@example.com", form);

        assertNull(company.getLogoUrl());
        verify(companyRepository).save(company);
        verify(companyLogoStorageService).deleteLogoIfExists("/uploads/company-logos/old.png");
    }
}