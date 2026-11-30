package com.asheef.talentflow.modules.staffing.repository;

import com.asheef.talentflow.entity.StaffingCodeDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StaffingCodeRepository extends JpaRepository<StaffingCodeDetails, Integer> {
}
