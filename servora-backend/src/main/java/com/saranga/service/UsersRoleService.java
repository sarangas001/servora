package com.saranga.service;

import com.saranga.entity.UsersRole;
import com.saranga.exception.UsersRoleException;
import com.saranga.repo.IUsersRoleRepo;
import com.saranga.service.impl.IUsersRoleService;
import org.springframework.stereotype.Service;

@Service
public class UsersRoleService implements IUsersRoleService {

    private final IUsersRoleRepo repo;

    public UsersRoleService(IUsersRoleRepo repo) {
        this.repo = repo;
    }

    @Override
    public UsersRole addUsersRole(UsersRole usersRole) {
        UsersRole role = repo.findByRole(usersRole.getRole());
        if (role != null) throw UsersRoleException.AllReadyFoundUsersRoleException("All Ready have this Role");
        return repo.save(usersRole);
    }
}
