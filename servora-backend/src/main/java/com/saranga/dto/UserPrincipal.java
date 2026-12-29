package com.saranga.dto;

import com.saranga.entity.User;
import com.saranga.enums.Status;
import com.saranga.enums.UserRole;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class UserPrincipal implements UserDetails {

    private User user;

    public UserPrincipal(User user)
    {
        this.user = user;
    }

    public UserPrincipal(Integer id, String email, String password, UserRole userRole)
    {
        user = user != null ? user : new User();
        user.setId(id);
        user.setEmail(email);
        user.setUserRole(userRole);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_"+ user.getUserRole().name() ));
    }

    @Override
    public @Nullable String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        return user.getEmail();
    }

    @Override
    public boolean isEnabled()
    {
        return user.getStatus() != Status.INACTIVE;
    }

    /** From a verified JWT: no database access, no password. */
    public static UserPrincipal fromToken(Integer id, String email, UserRole role) {
        return new UserPrincipal(id, email, null, role);
    }

    public User getUser() {
        return user;
    }
}
