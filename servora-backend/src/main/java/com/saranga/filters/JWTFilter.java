package com.saranga.filters;

import com.saranga.dto.UserPrincipal;
import com.saranga.enums.UserRole;
import com.saranga.security.JsonAuthHandlers;
import com.saranga.service.JWTService;
import com.saranga.service.MyUserDetailsService;
import com.saranga.service.TokenDenylist;
import com.saranga.service.TokenVersionService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JWTFilter extends OncePerRequestFilter {

    @Autowired
    private JWTService jwtService;

    @Autowired
    private ApplicationContext context;

    @Autowired
    private TokenDenylist tokenDenylist;

    @Autowired
    private TokenVersionService tokenVersions;


    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer "))
        {
            filterChain.doFilter(request, response);
            return;
        }

        Claims claims;
        try {
            claims = jwtService.parse(authHeader.substring(7));
        }catch (JwtException | IllegalArgumentException e)
        {
            JsonAuthHandlers.write(response, HttpStatus.UNAUTHORIZED, "Your session has expired. Sign in again.");
            return;
        }

        if (tokenDenylist.isRevoked(claims))
        {
            JsonAuthHandlers.write(response, HttpStatus.UNAUTHORIZED, "You've been signed out. Sign in again.");
            return;
        }
        request.setAttribute(JWTService.CLAIMS_ATTRIBUTE, claims);

        Object uid = claims.get(JWTService.CLAIM_USER_ID);
        Object ver = claims.get(JWTService.CLAIM_VERSION);
        if (!(uid instanceof Number u) || !(ver instanceof Number v)
                || !tokenVersions.isCurrent(u.intValue(), v.intValue())) {
            JsonAuthHandlers.write(response, HttpStatus.UNAUTHORIZED, "You've been signed out. Sign in again.");
            return;
        }

        if (SecurityContextHolder.getContext().getAuthentication() == null)
        {
            UserDetails principal = principalFromClaims(claims);

            if (principal == null) {
                // Token issued before this change (no uid/role claims): look the user up once.
                try {
                    principal = context.getBean(MyUserDetailsService.class).loadUserByUsername(claims.getSubject());
                } catch (UsernameNotFoundException e) {
                    JsonAuthHandlers.write(response, HttpStatus.UNAUTHORIZED, "Your account could not be found. Sign in again.");
                    return;
                }
            }
            UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
            authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authToken);
        }

        filterChain.doFilter(request, response);
    }

    /** Builds the user from the token's uid and role claims, or returns null if they're missing. */
    private static UserPrincipal principalFromClaims(Claims claims) {
        Object uid = claims.get(JWTService.CLAIM_USER_ID);
        Object role = claims.get(JWTService.CLAIM_ROLE);
        if (!(uid instanceof Number number) || !(role instanceof String roleName) || claims.getSubject() == null) {
            return null;
        }
        try {
            return UserPrincipal.fromToken(number.intValue(), claims.getSubject(), UserRole.valueOf(roleName));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

}
