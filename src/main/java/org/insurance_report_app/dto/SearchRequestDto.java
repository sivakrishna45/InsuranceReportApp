package org.insurance_report_app.dto;

import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SearchRequestDto {

        private Integer citizenId;
        private String citizenName;
        private String gender;
        private String emailId;

        private String planName;
        private String planStatus;

        @DateTimeFormat(pattern = "yyyy-MM-dd")
        private LocalDate planStartDate;

        @DateTimeFormat(pattern = "yyyy-MM-dd")
        private LocalDate planEndDate;

        private BigDecimal benefitAmount;
        private String terminationReason;
}
