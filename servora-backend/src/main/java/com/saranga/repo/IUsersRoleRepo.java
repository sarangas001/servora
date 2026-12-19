package com.saranga.repo;

import com.saranga.entity.UsersRole;
import com.saranga.enums.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IUsersRoleRepo extends JpaRepository<UsersRole, Integer> {
    UsersRole findByRole(UserRole role);
}
