package com.asheef.talentflow.modules.user.repository;

import com.asheef.talentflow.modules.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {

    Optional<User> findByLogin(String login);

    Optional<User> findByEmail(String email);

    Optional<User> findByType_ModuleCodeAndReferenceId(String moduleCode, Integer referenceId);
}
