package com.nexusbank.backend.auth.repository;

import com.nexusbank.backend.auth.entity.Role;
import com.nexusbank.backend.auth.enums.RoleName;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository
        extends JpaRepository<Role, Long> {

    Optional<Role> findByName(RoleName name);

}