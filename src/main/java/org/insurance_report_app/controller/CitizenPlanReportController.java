// org/insurance_report_app/controller/CitizenPlanReportController.java
package org.insurance_report_app.controller;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.insurance_report_app.dto.SearchRequestDto;
import org.insurance_report_app.entity.CitizenPlanInfoEntity;
import org.insurance_report_app.service.CitizenPlanReportService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class CitizenPlanReportController {

    private final CitizenPlanReportService service;

    @GetMapping({"/", "/api"})
    public String index(Model model) {
        model.addAttribute("search", new SearchRequestDto());
        addDropdowns(model);
        model.addAttribute("results", List.of());  // show nothing initially
        return "index";
    }

    @PostMapping("/search")
    public String search(@ModelAttribute("search") SearchRequestDto search, Model model) {
        addDropdowns(model);

        boolean hasAny =
                (search.getPlanName() != null && !search.getPlanName().isBlank()) ||
                        (search.getPlanStatus() != null && !search.getPlanStatus().isBlank()) ||
                        (search.getGender() != null && !search.getGender().isBlank()) ||
                        search.getPlanStartDate() != null || search.getPlanEndDate() != null;

        if (!hasAny) {
            model.addAttribute("results", List.of());
            model.addAttribute("msg", "Please choose at least one filter before searching.");
            return "index";
        }

        List<CitizenPlanInfoEntity> results = service.searchData(search);
        model.addAttribute("results", results);
        return "index";
    }

    private void addDropdowns(Model model) {
        model.addAttribute("planNames",   service.getPlanName());
        model.addAttribute("planStatuses", service.getPlanStatus());
        model.addAttribute("genders",     service.getGenders());
    }

    @GetMapping("/excel")
    public void downloadExcel(
            @RequestParam(required = false) String planName,
            @RequestParam(required = false) String planStatus,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            HttpServletResponse response
    ) throws Exception {
        SearchRequestDto dto = SearchRequestDto.builder()
                .planName(planName)
                .planStatus(planStatus)
                .gender(gender)
                .planStartDate(startDate)
                .planEndDate(endDate)
                .build();
        service.exportExcel(dto, response);
    }

    @GetMapping("/pdf")
    public void downloadPdf(
            @RequestParam(required = false) String planName,
            @RequestParam(required = false) String planStatus,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            HttpServletResponse response
    ) throws Exception {
        SearchRequestDto dto = SearchRequestDto.builder()
                .planName(planName)
                .planStatus(planStatus)
                .gender(gender)
                .planStartDate(startDate)
                .planEndDate(endDate)
                .build();
        service.exportPdf(dto, response);
    }
}
