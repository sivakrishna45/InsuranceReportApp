package org.insurance_report_app.repository;

import org.insurance_report_app.entity.CitizenPlanInfoEntity;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface CitizenPlanRepository extends
        JpaRepository<CitizenPlanInfoEntity, Integer>,
        JpaSpecificationExecutor<CitizenPlanInfoEntity> {

    @Query("select distinct c.planName from CitizenPlanInfoEntity c order by c.planName")
    List<String> getPlanNames();

    @Query("select distinct c.planStatus from CitizenPlanInfoEntity c order by c.planStatus")
    List<String> getPlanStatuses();

    @Query("select distinct c.gender from CitizenPlanInfoEntity c order by c.gender")
    List<String> getGenders();

    @Query("""
    select c from CitizenPlanInfoEntity c
    where (:planName is null or c.planName = :planName)
      and (:planStatus is null or c.planStatus = :planStatus)
      and (:gender is null or c.gender = :gender)
      and (:endDate is null or c.planEndDate >= :endDate)
      and (:startDate is null or c.planStartDate <= :startDate)
""")
    List<CitizenPlanInfoEntity> searchData(
            @Param("planName") String planName,
            @Param("planStatus") String planStatus,
            @Param("gender") String gender,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );


}
