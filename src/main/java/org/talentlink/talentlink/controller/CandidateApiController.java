package org.talentlink.talentlink.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.talentlink.talentlink.dto.CandidatePageResponse;
import org.talentlink.talentlink.dto.CandidateSearchCriteria;
import org.talentlink.talentlink.dto.CandidateSummaryDto;
import org.talentlink.talentlink.entity.StudentProfile;
import org.talentlink.talentlink.service.CandidateSearchService;

import java.util.List;

@RestController
@RequestMapping(value = "/api/candidates", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Partner Candidate API", description = "API tìm kiếm danh sách ứng viên công khai dành cho đối tác")
@SecurityRequirement(name = "PartnerApiKey")
@PreAuthorize("hasRole('PARTNER')")
public class CandidateApiController {

    private final CandidateSearchService candidateSearchService;

    public CandidateApiController(CandidateSearchService candidateSearchService) {
        this.candidateSearchService = candidateSearchService;
    }

    @GetMapping
    @Operation(
            summary = "Tìm kiếm ứng viên công khai",
            description = "Trả về danh sách hồ sơ ứng viên trạng thái PUBLIC theo bộ lọc từ khóa, địa điểm, kỹ năng và phân trang."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Lấy danh sách ứng viên thành công",
                    content = @Content(schema = @Schema(implementation = CandidatePageResponse.class))
            ),
            @ApiResponse(responseCode = "401", description = "Thiếu hoặc sai API key của đối tác"),
            @ApiResponse(responseCode = "403", description = "Tài khoản không có quyền PARTNER")
    })
    public ResponseEntity<CandidatePageResponse> searchCandidates(
            @Parameter(description = "Từ khóa tìm theo họ tên hoặc vị trí mong muốn", example = "Java")
            @RequestParam(name = "keyword", required = false) String keyword,

            @Parameter(description = "Địa điểm làm việc mong muốn", example = "Hồ Chí Minh")
            @RequestParam(name = "location", required = false) String location,

            @Parameter(description = "Danh sách ID kỹ năng cần lọc (có thể truyền nhiều lần: ?skillIds=1&skillIds=2)")
            @RequestParam(name = "skillIds", required = false) List<Long> skillIds,

            @Parameter(description = "Danh sách trình độ tối thiểu tương ứng với từng skillIds (vd: ?minLevels=3&minLevels=2)")
            @RequestParam(name = "minLevels", required = false) List<Integer> minLevels,

            @Parameter(description = "Tiêu chí sắp xếp: newest, oldest, completion", example = "newest")
            @RequestParam(name = "sort", defaultValue = "newest") String sort,

            @Parameter(description = "Chỉ số trang (bắt đầu từ 0)", example = "0")
            @RequestParam(name = "page", defaultValue = "0") int page,

            @Parameter(description = "Số lượng mỗi trang (1 - 50)", example = "10")
            @RequestParam(name = "size", defaultValue = "10") int size
    ) {
        CandidateSearchCriteria criteria = buildCriteria(keyword, location, skillIds, minLevels, sort, page, size);

        Page<StudentProfile> profilePage = candidateSearchService.searchPublicCandidates(criteria);
        Page<CandidateSummaryDto> dtoPage = profilePage.map(profile ->
                CandidateSummaryDto.from(profile, candidateSearchService.calculateCompletionScore(profile))
        );

        return ResponseEntity.ok(CandidatePageResponse.from(dtoPage));
    }

    private CandidateSearchCriteria buildCriteria(
            String keyword,
            String location,
            List<Long> skillIds,
            List<Integer> minLevels,
            String sort,
            int page,
            int size
    ) {
        CandidateSearchCriteria criteria = new CandidateSearchCriteria();
        criteria.setKeyword(keyword);
        criteria.setLocation(location);
        criteria.setSort(sort);
        criteria.setPage(page);
        criteria.setSize(size);

        if (skillIds != null) {
            criteria.setSkillIds(skillIds);
        }
        if (minLevels != null) {
            criteria.setMinLevels(minLevels);
        }
        return criteria;
    }
}