package org.insurance_report_app.service;


import jakarta.servlet.http.HttpServletResponse;
import org.insurance_report_app.dto.SearchRequestDto;
import org.insurance_report_app.entity.CitizenPlanInfoEntity;

import java.util.List;

public interface CitizenPlanReportService {
        List<String> getPlanName();

        List<String> getPlanStatus();

        List<String> getGenders();

        List<CitizenPlanInfoEntity> searchData(SearchRequestDto dto);

        void exportExcel(SearchRequestDto dto, HttpServletResponse response) throws Exception;

        void exportPdf(SearchRequestDto dto, HttpServletResponse response) throws Exception;
}