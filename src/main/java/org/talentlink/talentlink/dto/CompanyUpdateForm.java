package org.talentlink.talentlink.dto;

import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
public class CompanyUpdateForm {
    private String name;
    private String industry;
    private String companySize;
    private String address;
    private String website;
    private String description;
    private MultipartFile logoFile;
    private boolean removeLogo;
}
