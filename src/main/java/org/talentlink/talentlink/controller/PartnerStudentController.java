package org.talentlink.talentlink.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.UriUtils;
import org.talentlink.talentlink.service.PartnerStudentProfileService;
import org.talentlink.talentlink.service.ProfilePdfExportService;
import org.talentlink.talentlink.service.StudentCertificateService;
import org.talentlink.talentlink.service.StudentSkillService;

import java.net.MalformedURLException;
import java.nio.charset.StandardCharsets;

@Controller
@RequestMapping("/partner")
@RequiredArgsConstructor
public class PartnerStudentController {

    private final PartnerStudentProfileService partnerStudentProfileService;
    private final StudentCertificateService studentCertificateService;
    private final ProfilePdfExportService profilePdfExportService;

    @GetMapping("/students")
    public String listPublicStudents(Model model) {
        model.addAttribute("students", partnerStudentProfileService.getPublicStudentProfiles());
        return "partner/students";
    }

    @GetMapping("/students/{id}")
    public String viewStudentProfile(@PathVariable("id") Long id,
                                     Model model,
                                     RedirectAttributes redirectAttributes) {
        try {
            PartnerStudentProfileService.StudentProfileDetail detail =
                    partnerStudentProfileService.getPublicStudentProfileDetail(id);

            model.addAttribute("profile", detail.profile());
            model.addAttribute("studentUser", detail.studentUser());
            model.addAttribute("educations", detail.educations());
            model.addAttribute("groupedSkills", detail.groupedSkills());
            model.addAttribute("projects", detail.projects());
            model.addAttribute("certificates", detail.certificates());
            model.addAttribute("levelDescriptions", StudentSkillService.LEVEL_DESCRIPTIONS);
            return "partner/student-detail";
        } catch (AccessDeniedException | IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/partner/students";
        }
    }

    @GetMapping("/certificates/{id}/file")
    public ResponseEntity<Resource> viewOrDownloadCertificateFile(
            @PathVariable("id") Long id,
            @RequestParam(name = "download", defaultValue = "false") boolean download,
            Authentication authentication
    ) throws MalformedURLException {
        StudentCertificateService.CertificateFileDownload item =
                studentCertificateService.getCertificateFileForViewer(id, authentication);

        Resource resource = new UrlResource(item.filePath().toUri());
        MediaType mediaType = MediaType.parseMediaType(item.certificate().getContentType());
        String dispositionType = download ? "attachment" : "inline";
        String encodedName = UriUtils.encode(item.certificate().getOriginalFileName(), StandardCharsets.UTF_8);

        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION, dispositionType + "; filename*=UTF-8''" + encodedName)
                .body(resource);
    }

    @GetMapping("/students/{id}/pdf")
    public ResponseEntity<byte[]> downloadStudentProfilePdf(@PathVariable("id") Long id) {
        byte[] pdfBytes = profilePdfExportService.exportStudentProfilePdf(id, false);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"student-profile-" + id + ".pdf\"")
                .body(pdfBytes);
    }
}