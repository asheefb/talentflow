package com.asheef.talentflow.modules.auth.security;

import com.asheef.talentflow.common.enums.Role;
import com.asheef.talentflow.modules.auth.entity.LoginUser;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;

public class CustomUserDetails implements UserDetails {

    private final LoginUser loginUser;

    public CustomUserDetails(LoginUser loginUser) {
        this.loginUser = loginUser;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        List<GrantedAuthority> list = new ArrayList<>();
        if (loginUser.getRoles() != null && !loginUser.getRoles().isEmpty()) {
            Set<Role> roles = loginUser.getRoles();

            for (Role role : roles) {
                list.add(new SimpleGrantedAuthority("ROLE_" + role.name()));
            }
        }

        return list;
    }

    @Override
    public @Nullable String getPassword() {

        return loginUser.getPassword();
    }

    @Override
    public String getUsername() {
        return loginUser.getEmail();
    }

    public Long getId() {
        return loginUser.getId();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {

        if (loginUser.isAccountNonLocked()) {
            return true;
        }

        return loginUser.getLockedUntil() != null &&
                !loginUser.getLockedUntil().isAfter(LocalDateTime.now());
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return loginUser.isActive();
    }
}
