package com.asheef.talentflow.modules.auth.repository;

import com.asheef.talentflow.modules.auth.entity.LoginUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LoginUserRepository extends JpaRepository<LoginUser, Long> {

    Optional<LoginUser> findByEmail(String email);

    boolean existsByEmail(String email);
}
