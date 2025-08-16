package org.insurance_report_app.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "citizen_plan_info", schema = "insurance_schema")
public class CitizenPlanInfoEntity {

    @Id
    @Column(name = "citizen_id")
    private Integer citizenId;

    @Column(name = "citizen_name")
    private String citizenName;

    @Column(name = "gender")
    private String gender; // now String, not enum

    @Column(name = "email_id")
    private String emailId;

    @Column(name = "plan_name")
    private String planName; // String

    @Column(name = "plan_status")
    private String planStatus; // String

    @Column(name = "plan_start_date")
    private LocalDate planStartDate;

    @Column(name = "plan_end_date")
    private LocalDate planEndDate;

    @Column(name = "benefit_amount")
    private BigDecimal benefitAmount;

    @Column(name = "termination_reason")
    private String terminationReason; // String is most natural for a reason
}
