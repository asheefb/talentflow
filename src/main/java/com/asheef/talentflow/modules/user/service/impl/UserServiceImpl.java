package com.asheef.talentflow.modules.user.service.impl;

import com.asheef.talentflow.common.constants.ChildModules;
import com.asheef.talentflow.common.constants.Constant;
import com.asheef.talentflow.common.constants.ControlModules;
import com.asheef.talentflow.entity.CommonModules;
import com.asheef.talentflow.modules.staffing.entity.StaffingCodeDetails;
import com.asheef.talentflow.modules.user.entity.User;
import com.asheef.talentflow.modules.user.dto.UserActivateDto;
import com.asheef.talentflow.common.repo.CommonModulesRepository;
import com.asheef.talentflow.modules.user.repository.UserRepository;
import com.asheef.talentflow.modules.user.service.UserService;

import jakarta.transaction.Transactional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final CommonModulesRepository commonModulesRepository;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder, CommonModulesRepository commonModulesRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.commonModulesRepository = commonModulesRepository;
    }

    @Override
    @Transactional(rollbackOn = Exception.class)
    public void createUser(StaffingCodeDetails staffingCodeDetails) {
        Optional<User> isUserExist = userRepository.findByType_ModuleCodeAndReferenceId(ChildModules.USER_EMPLOYEE, staffingCodeDetails.getId());

        if (isUserExist.isEmpty()) {
            User user = new User();
            user.setPassword(passwordEncoder.encode(Constant.DEFAULT_PASSWORD));
            resetUserToStaffingCode(user, staffingCodeDetails);

            CommonModules userTypeModule = commonModulesRepository.findChildByModuleCodes(ControlModules.USER_TYPE, ChildModules.USER_EMPLOYEE)
                    .orElseThrow(() -> new RuntimeException("Staffing Status module not found"));
            user.setType(userTypeModule);
            User createdBy = userRepository.findById(1)
                    .orElseThrow(() -> new NoSuchElementException(Constant.NOT_FOUND));

            user.setCreatedBy(createdBy);
            user.setModifiedBy(createdBy);

            User savedUser = userRepository.save(user);
            savedUser.setReferenceId(staffingCodeDetails.getId());
            userRepository.save(savedUser);

        } else
            throw new RuntimeException("User Already created for this Staffing Code");
    }

    @Override
    @Transactional(rollbackOn = Exception.class)
    public void activateUserForEmployee(User user, StaffingCodeDetails staffingCodeDetails) {
        String profileCode = Integer.valueOf(1).equals(staffingCodeDetails.getMembershipRequired())
                ? ChildModules.WEB_MOBILE_USER
                : ChildModules.MOBILE_ONLY_USER;
        CommonModules profile = commonModulesRepository.findChildByModuleCodes(ControlModules.USER_PROFIL, profileCode)
                .orElseThrow(() -> new NoSuchElementException("Employee user profile not found: " + profileCode));

        user.setProfil(profile);
        user.setReferenceId(staffingCodeDetails.getId());
    }

    @Override
    @Transactional(rollbackOn = Exception.class)
    public void resetUserToStaffingCode(User user, StaffingCodeDetails staffingCodeDetails) {
        String staffingCode = staffingCodeDetails.getStaffingCode();
        CommonModules disabledUserProfile = commonModulesRepository.findChildByModuleCodes(ControlModules.USER_PROFIL, ChildModules.DISABLED_USER)
                .orElseThrow(() -> new NoSuchElementException("Disabled User module not found"));
        User modifiedBy = userRepository.findById(1)
                .orElseThrow(() -> new NoSuchElementException(Constant.NOT_FOUND));

        user.setLogin(staffingCode);
        user.setName(staffingCode);
        user.setFirstname(staffingCode);
        user.setLastname(staffingCode);
        user.setEmailWork(null);
        user.setEmailHome(null);
        user.setPhoneWork(null);
        user.setPhoneHome(null);
        user.setCountryCode("00");
        user.setMobile(staffingCode);
        user.setDob(null);
        user.setProfil(disabledUserProfile);
        user.setReferenceId(staffingCodeDetails.getId());
        user.setIsEmployee("0");
        user.setModifiedBy(modifiedBy);
    }

    @Override
    @Transactional(rollbackOn = Exception.class)
    public String activateUserLogin(Integer userId, UserActivateDto userActivateDto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException(Constant.INVALID_USER_ID + userId));

        String login = userActivateDto.getUserLogin().trim();
        Optional<User> userWithLogin = userRepository.findByLogin(login);
        if (userWithLogin.isPresent() && !userWithLogin.get().getId().equals(userId)) {
            throw new IllegalArgumentException("Username is already in use: " + login);
        }

        CommonModules profile = commonModulesRepository.findActiveChildByRefModuleAndParentModuleCode(userActivateDto.getProfile().trim(), ControlModules.USER_PROFIL)
                .orElseThrow(() -> new IllegalArgumentException("Invalid user profile ref_module: " + userActivateDto.getProfile()));

        user.setLogin(login);
        user.setProfil(profile);
        userRepository.save(user);

        return Constant.SUCCESS;
    }
}
