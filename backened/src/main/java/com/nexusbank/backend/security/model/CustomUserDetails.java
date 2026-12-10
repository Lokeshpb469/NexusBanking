package com.nexusbank.backend.security.model;

import com.nexusbank.backend.auth.entity.User;
import com.nexusbank.backend.auth.enums.UserStatus;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.CredentialsContainer;

import java.util.Collection;
import java.util.List;

public class CustomUserDetails implements UserDetails,CredentialsContainer {

    private final Long userId;

    private final String email;

    private String passwordHash;

    private final UserStatus status;

    private final boolean emailVerified;

    private final List<GrantedAuthority> authorities;

    public CustomUserDetails(User user) {

        this.userId = user.getId();

        this.email = user.getEmail();

        this.passwordHash = user.getPasswordHash();

        this.status = user.getStatus();

        this.emailVerified = user.isEmailVerified();

        this.authorities = user.getRoles()
                .stream()
                .map(role -> (GrantedAuthority)
                        new SimpleGrantedAuthority(
                                "ROLE_" + role.getName().name()
                        )
                )
                .toList();
    }

    public Long getUserId() {

        return userId;
    }

    @Override
    public void eraseCredentials() {

        this.passwordHash = null;
    }

    @Override
    public Collection<? extends GrantedAuthority>
    getAuthorities() {

        return authorities;
    }

    @Override
    public String getPassword() {

        return passwordHash;
    }

    @Override
    public String getUsername() {

        return email;
    }

    @Override
    public boolean isAccountNonExpired() {

        return true;
    }

    @Override
    public boolean isAccountNonLocked() {

        return status != UserStatus.LOCKED;
    }

    @Override
    public boolean isCredentialsNonExpired() {

        return true;
    }

    @Override
    public boolean isEnabled() {

        return status == UserStatus.ACTIVE
                && emailVerified;
    }
}