package com.asheef.talentflow.modules.staffing.service.impl;

import com.asheef.talentflow.common.constants.ChildModules;
import com.asheef.talentflow.common.constants.Constant;
import com.asheef.talentflow.common.constants.ControlModules;
import com.asheef.talentflow.modules.employee.entity.Employee;
import com.asheef.talentflow.entity.HrmModules;
import com.asheef.talentflow.modules.staffing.entity.StaffingCodeDetails;
import com.asheef.talentflow.modules.staffing.entity.StaffingCodeEmployeeMap;
import com.asheef.talentflow.modules.user.entity.User;
import com.asheef.talentflow.modules.staffing.dto.StaffingCodeDto;
import com.asheef.talentflow.modules.staffing.dto.StaffingCodeUpdateDto;
import com.asheef.talentflow.common.response.HrmModulesResponseProjection;
import com.asheef.talentflow.common.repo.HrmModulesRepository;
import com.asheef.talentflow.modules.employee.repository.EmployeeRepository;
import com.asheef.talentflow.modules.staffing.repository.StaffingCodeEmployeeMapRepository;
import com.asheef.talentflow.modules.staffing.repository.StaffingCodeRepository;
import com.asheef.talentflow.modules.user.repository.UserRepository;
import com.asheef.talentflow.modules.staffing.service.StaffingCodeService;
import com.asheef.talentflow.modules.user.service.UserService;
import jakarta.transaction.Transactional;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;
import java.util.Objects;

@Service
public class StaffingCodeServiceImpl implements StaffingCodeService {

    private final StaffingCodeRepository staffingCodeRepository;

    private final StaffingCodeEmployeeMapRepository staffingCodeEmployeeMapRepository;

    private final EmployeeRepository employeeRepository;

    private final UserRepository userRepository;

    private final HrmModulesRepository hrmModulesRepository;

    private final UserService userService;


    public StaffingCodeServiceImpl(StaffingCodeRepository staffingCodeRepository,
                                   StaffingCodeEmployeeMapRepository staffingCodeEmployeeMapRepository,
                                   EmployeeRepository employeeRepository,
                                   UserRepository userRepository,
                                   HrmModulesRepository hrmModulesRepository,
                                   UserService userService) {
        this.staffingCodeRepository = staffingCodeRepository;
        this.staffingCodeEmployeeMapRepository = staffingCodeEmployeeMapRepository;
        this.employeeRepository = employeeRepository;
        this.userRepository = userRepository;
        this.hrmModulesRepository = hrmModulesRepository;
        this.userService = userService;
    }


    @Override
    public String createStaffingCode(StaffingCodeDto dto) {
        StaffingCodeDetails staffingCodeDetails = new StaffingCodeDetails();
        staffingCodeDetails.setManpowerCount(dto.getManpowerCount());
        staffingCodeDetails.setBudgetedCtc(dto.getBudgetedCtc());
        staffingCodeDetails.setStaffingCode(dto.getStaffingCode());

        User unitHead = userRepository.findById(dto.getUnitHead())
                .orElseThrow(() -> new NoSuchElementException(Constant.UNIT_HEAD + Constant.NOT_FOUND));

        staffingCodeDetails.setUnitHead(unitHead);

        User hrManager = userRepository.findById(dto.getHrManager())
                .orElseThrow(() -> new NoSuchElementException(Constant.HR_MANAGER + Constant.NOT_FOUND));

        staffingCodeDetails.setHrManager(hrManager);

        User dirApprover = userRepository.findById(dto.getDirApprover())
                .orElseThrow(() -> new NoSuchElementException(Constant.DIR_APPROVER + Constant.NOT_FOUND));

        staffingCodeDetails.setDirApprover(dirApprover);

        staffingCodeDetails.setNotes(dto.getNotes());

        HrmModules status = hrmModulesRepository.findChildByModuleCodes(ControlModules.STAFFING_STATUS, ChildModules.STAFFING_STATUS_IN_PREPARATION)
                .orElseThrow(() -> new NoSuchElementException("Staffing status InPreparation Not Configured."));

        staffingCodeDetails.setStatus(status);

        staffingCodeDetails.setMembershipRequired(dto.getMembershipRequired());

        User createdBy = userRepository.findById(1)
                .orElseThrow(() -> new NoSuchElementException(Constant.NOT_FOUND));

        staffingCodeDetails.setCreatedBy(createdBy);
        staffingCodeDetails.setModifiedBy(createdBy);
        staffingCodeRepository.save(staffingCodeDetails);
        return Constant.SUCCESS;
    }

    @Override
    public String updateStaffingCode(Integer id, StaffingCodeUpdateDto dto) {

        StaffingCodeDetails staffingCodeDetails = staffingCodeRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException(Constant.STAFFING_CODE + Constant.NOT_FOUND));

        if (dto.getManpowerCount() != null && staffingCodeDetails.getManpowerCount() != dto.getManpowerCount()) {
            staffingCodeDetails.setManpowerCount(dto.getManpowerCount());
        }

        if (dto.getBudgetedCtc() != null && staffingCodeDetails.getBudgetedCtc() != dto.getBudgetedCtc()) {
            staffingCodeDetails.setBudgetedCtc(dto.getBudgetedCtc());
        }

        if (dto.getStaffingCode() != null && !dto.getStaffingCode().isEmpty() && !staffingCodeDetails.getStaffingCode().equals(dto.getStaffingCode())) {
            staffingCodeDetails.setStaffingCode(dto.getStaffingCode());
        }

        if (dto.getUnitHead() != null && !staffingCodeDetails.getUnitHead().getId().equals(dto.getUnitHead())) {
            User unitHead = userRepository.findById(dto.getUnitHead())
                    .orElseThrow(() -> new NoSuchElementException(Constant.UNIT_HEAD + Constant.NOT_FOUND));
            staffingCodeDetails.setUnitHead(unitHead);
        }

        if (dto.getHrManager() != null && !staffingCodeDetails.getHrManager().getId().equals(dto.getHrManager())) {
            User hrManager = userRepository.findById(dto.getHrManager())
                    .orElseThrow(() -> new NoSuchElementException(Constant.HR_MANAGER + Constant.NOT_FOUND));
            staffingCodeDetails.setHrManager(hrManager);
        }


        if (dto.getDirApprover() != null && !staffingCodeDetails.getDirApprover().getId().equals(dto.getDirApprover())) {
            User dirApprover = userRepository.findById(dto.getDirApprover())
                    .orElseThrow(() -> new NoSuchElementException(Constant.DIR_APPROVER + Constant.NOT_FOUND));
            staffingCodeDetails.setDirApprover(dirApprover);
        }

        if (dto.getNotes() != null && !dto.getNotes().isEmpty() && !staffingCodeDetails.getNotes().equals(dto.getNotes())) {
            staffingCodeDetails.setNotes(dto.getNotes());
        }

        if (dto.getMembershipRequired() != null && !staffingCodeDetails.getMembershipRequired().equals(dto.getMembershipRequired())) {
            staffingCodeDetails.setMembershipRequired(dto.getMembershipRequired());
        }

        User modifiedBy = userRepository.findById(1)
                .orElseThrow(() -> new NoSuchElementException(Constant.NOT_FOUND));

        staffingCodeDetails.setModifiedBy(modifiedBy);
        staffingCodeRepository.save(staffingCodeDetails);

        return Constant.SUCCESS;
    }

    @Override
    public String activateInactivateStaffingCode(Integer id, String isActive) {

        StaffingCodeDetails staffingCodeDetails = staffingCodeRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException(Constant.STAFFING_CODE + Constant.NOT_FOUND));

        if (staffingCodeDetails.getIsActive().equals(Integer.parseInt(isActive))) {
            return Constant.STAFFING_CODE + " is already " + (isActive.equals("1") ? Constant.ACTIVATED : Constant.INACTIVATED);
        }

        staffingCodeDetails.setIsActive(isActive.equals("1") ? 1 : 0);
        staffingCodeDetails.setModifiedBy(userRepository.findById(1)
                .orElseThrow(() -> new NoSuchElementException(Constant.NOT_FOUND)));

        staffingCodeRepository.save(staffingCodeDetails);
        return Constant.STAFFING_CODE + " " + (isActive.equals("1") ? Constant.ACTIVATED : Constant.INACTIVATED);
    }

    @Override
    @Transactional(rollbackOn = Exception.class)
    public String approveStaffingCode(Integer id, String status) {
        StaffingCodeDetails staffingCodeDetails = staffingCodeRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException(Constant.STAFFING_CODE + Constant.NOT_FOUND));

        HrmModulesResponseProjection projection = hrmModulesRepository.findByIdAndCtrlModuleCode(Integer.parseInt(status), ControlModules.STAFFING_STATUS)
                .orElseThrow(() -> new NoSuchElementException(Constant.INVALID + Constant.STATUS));

        HrmModules stcStatus = new HrmModules();
        BeanUtils.copyProperties(projection, stcStatus);
        staffingCodeDetails.setStatus(stcStatus);

        Integer approvedSt = hrmModulesRepository.findChildByModuleCodes(ControlModules.STAFFING_STATUS, ChildModules.STAFFING_STATUS_APPROVED)
                .orElseThrow(() -> new NoSuchElementException(Constant.APPROVED + " " + Constant.STATUS + Constant.NOT_FOUND)).getId();

        if (Objects.equals(stcStatus.getId(), approvedSt))
            userService.createUser(staffingCodeDetails);

        staffingCodeRepository.save(staffingCodeDetails);


        return Constant.STAFFING_CODE + " " + projection.getDescription() + " " + Constant.SUCCESS;
    }

    @Override
    @Transactional(rollbackOn = Exception.class)
    public String mapStaffingCodeToEmployee(Integer staffingCodeId, Integer employeeId) {
        StaffingCodeDetails staffingCode = staffingCodeRepository.findById(staffingCodeId)
                .orElseThrow(() -> new NoSuchElementException(Constant.STAFFING_CODE + Constant.NOT_FOUND));

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new NoSuchElementException(Constant.EMPLOYEE_NOT_FOUND + employeeId));

        if (staffingCodeEmployeeMapRepository.existsByStaffingCodeDetails_IdAndIsActive(staffingCodeId, 1)) {
            throw new IllegalArgumentException(Constant.STAFFING_CODE + " is already mapped to an employee");
        }

        StaffingCodeEmployeeMap mapping = staffingCodeEmployeeMapRepository
                .findByStaffingCodeDetails_IdAndEmployee_IdAndIsActive(staffingCodeId, employeeId, 0)
                .orElseGet(StaffingCodeEmployeeMap::new);
        mapping.setStaffingCodeDetails(staffingCode);
        mapping.setEmployee(employee);
        mapping.setIsActive(1);

        User createdBy = userRepository.findById(1)
                .orElseThrow(() -> new NoSuchElementException(Constant.NOT_FOUND));

        if (mapping.getId() == null) {
            mapping.setCreatedBy(createdBy);
        }
        mapping.setModifiedBy(createdBy);
        staffingCodeEmployeeMapRepository.save(mapping);

        return Constant.STAFFING_CODE + " mapped to employee successfully";
    }
}
