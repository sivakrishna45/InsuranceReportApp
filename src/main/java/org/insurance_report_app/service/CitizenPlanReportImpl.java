// org/insurance_report_app/service/CitizenPlanReportImpl.java
package org.insurance_report_app.service;

import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.*;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.insurance_report_app.dto.SearchRequestDto;
import org.insurance_report_app.entity.CitizenPlanInfoEntity;
import org.insurance_report_app.repository.CitizenPlanRepository;
import org.springframework.stereotype.Service;

import java.io.OutputStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CitizenPlanReportImpl implements CitizenPlanReportService {

    private final CitizenPlanRepository repo;

    @PersistenceContext
    private EntityManager em;

    @Override public List<String> getPlanName()   { return repo.getPlanNames(); }
    @Override public List<String> getPlanStatus() { return repo.getPlanStatuses(); }
    @Override public List<String> getGenders()    { return repo.getGenders(); }

    @Override
    public List<CitizenPlanInfoEntity> searchData(SearchRequestDto dto) {
        // If no filters, return all (sorted)
        if (isEmpty(dto)) {
            CriteriaBuilder cb = em.getCriteriaBuilder();
            CriteriaQuery<CitizenPlanInfoEntity> cq = cb.createQuery(CitizenPlanInfoEntity.class);
            Root<CitizenPlanInfoEntity> root = cq.from(CitizenPlanInfoEntity.class);
            cq.select(root).orderBy(cb.desc(root.get("planStartDate")));
            return em.createQuery(cq).getResultList();
        }

        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<CitizenPlanInfoEntity> cq = cb.createQuery(CitizenPlanInfoEntity.class);
        Root<CitizenPlanInfoEntity> root = cq.from(CitizenPlanInfoEntity.class);

        List<Predicate> preds = new ArrayList<>();

        if (nb(dto.getPlanName()))   preds.add(cb.equal(root.get("planName"), dto.getPlanName()));
        if (nb(dto.getPlanStatus())) preds.add(cb.equal(root.get("planStatus"), dto.getPlanStatus()));
        if (nb(dto.getGender()))     preds.add(cb.equal(root.get("gender"), dto.getGender()));

        LocalDate start = dto.getPlanStartDate();
        LocalDate end   = dto.getPlanEndDate();

        // overlap-friendly window
        if (start != null && end != null) {
            preds.add(cb.lessThanOrEqualTo(root.get("planStartDate"), end));
            preds.add(cb.greaterThanOrEqualTo(root.get("planEndDate"), start));
        } else if (start != null) {
            preds.add(cb.greaterThanOrEqualTo(root.get("planEndDate"), start));
        } else if (end != null) {
            preds.add(cb.lessThanOrEqualTo(root.get("planStartDate"), end));
        }

        if (!preds.isEmpty()) cq.where(cb.and(preds.toArray(new Predicate[0])));
        cq.orderBy(cb.desc(root.get("planStartDate")));
        return em.createQuery(cq).getResultList();
    }

    // ===== Exports =====

    @Override
    public void exportExcel(SearchRequestDto dto, HttpServletResponse response) throws Exception {
        List<CitizenPlanInfoEntity> rows = searchData(dto);

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=citizen-plans.xlsx");

        try (Workbook wb = new XSSFWorkbook(); OutputStream os = response.getOutputStream()) {
            Sheet sheet = wb.createSheet("Plans");
            int r = 0;

            CellStyle headerStyle = wb.createCellStyle();
            org.apache.poi.ss.usermodel.Font bold = wb.createFont(); bold.setBold(true);
            headerStyle.setFont(bold);

            String[] cols = {"ID","Name","Gender","Email","Plan","Status","Start","End","Benefit","Termination Reason"};
            Row header = sheet.createRow(r++);
            for (int i = 0; i < cols.length; i++) {
                Cell c = header.createCell(i);
                c.setCellValue(cols[i]);
                c.setCellStyle(headerStyle);
            }

            for (CitizenPlanInfoEntity e : rows) {
                Row row = sheet.createRow(r++);
                int c = 0;
                row.createCell(c++).setCellValue(val(e.getCitizenId()));
                row.createCell(c++).setCellValue(val(e.getCitizenName()));
                row.createCell(c++).setCellValue(val(e.getGender()));
                row.createCell(c++).setCellValue(val(e.getEmailId()));
                row.createCell(c++).setCellValue(val(e.getPlanName()));
                row.createCell(c++).setCellValue(val(e.getPlanStatus()));
                row.createCell(c++).setCellValue(val(e.getPlanStartDate()));
                row.createCell(c++).setCellValue(val(e.getPlanEndDate()));
                row.createCell(c++).setCellValue(e.getBenefitAmount() == null ? "" : e.getBenefitAmount().toString());
                row.createCell(c++).setCellValue(val(e.getTerminationReason()));
            }

            for (int i = 0; i < cols.length; i++) sheet.autoSizeColumn(i);
            wb.write(os);
        }
    }

    @Override
    public void exportPdf(SearchRequestDto dto, HttpServletResponse response) throws Exception {
        List<CitizenPlanInfoEntity> rows = searchData(dto);

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=citizen-plans.pdf");

        Document doc = new Document(PageSize.A4.rotate(), 36, 36, 36, 36);
        PdfWriter.getInstance(doc, response.getOutputStream());
        doc.open();

        Paragraph title = new Paragraph("Citizen Plans Report", new Font(Font.HELVETICA, 14, Font.BOLD));
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(12f);
        doc.add(title);

        String[] cols = {"ID","Name","Gender","Email","Plan","Status","Start","End","Benefit","Termination Reason"};
        PdfPTable table = new PdfPTable(cols.length);
        table.setWidthPercentage(100);

        Font headFont = new Font(Font.HELVETICA, 10, Font.BOLD);
        for (String h : cols) {
            PdfPCell cell = new PdfPCell(new Phrase(h, headFont));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(cell);
        }

        Font cellFont = new Font(Font.HELVETICA, 9);
        for (CitizenPlanInfoEntity e : rows) {
            table.addCell(new Phrase(val(e.getCitizenId()), cellFont));
            table.addCell(new Phrase(val(e.getCitizenName()), cellFont));
            table.addCell(new Phrase(val(e.getGender()), cellFont));
            table.addCell(new Phrase(val(e.getEmailId()), cellFont));
            table.addCell(new Phrase(val(e.getPlanName()), cellFont));
            table.addCell(new Phrase(val(e.getPlanStatus()), cellFont));
            table.addCell(new Phrase(val(e.getPlanStartDate()), cellFont));
            table.addCell(new Phrase(val(e.getPlanEndDate()), cellFont));
            table.addCell(new Phrase(e.getBenefitAmount() == null ? "" : e.getBenefitAmount().toString(), cellFont));
            table.addCell(new Phrase(val(e.getTerminationReason()), cellFont));
        }

        doc.add(table);
        doc.close();
    }

    // ===== helpers =====
    private boolean isEmpty(SearchRequestDto d) {
        return !nb(d.getPlanName())
                && !nb(d.getPlanStatus())
                && !nb(d.getGender())
                && d.getPlanStartDate() == null
                && d.getPlanEndDate() == null;
    }
    private boolean nb(String s) { return s != null && !s.trim().isEmpty(); }
    private static String val(Object o) { return o == null ? "" : o.toString(); }
}
