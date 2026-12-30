package com.bej.common.security;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.*;

/**
 * Extracts Keycloak realm_access.roles and resource_access.*.roles into Spring Security GrantedAuthorities.
 * Each role is added both as "ROLE_<NAME>" (for hasRole) and "<NAME>" (for hasAuthority).
 */
public class KeycloakJwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        Set<GrantedAuthority> authorities = new HashSet<>();

        extractRoles(jwt.getClaim("realm_access"), authorities);

        Object resourceAccessObj = jwt.getClaim("resource_access");
        if (resourceAccessObj instanceof Map<?, ?> resourceAccess) {
            for (Object clientAccess : resourceAccess.values()) {
                extractRoles(clientAccess, authorities);
            }
        }

        String principalName = jwt.getSubject();
        return new JwtAuthenticationToken(jwt, authorities, principalName);
    }

    private void extractRoles(Object accessObj, Set<GrantedAuthority> authorities) {
        if (accessObj instanceof Map<?, ?> accessMap) {
            Object rolesObj = accessMap.get("roles");
            if (rolesObj instanceof Collection<?> roles) {
                for (Object role : roles) {
                    if (role instanceof String roleName && !roleName.isBlank()) {
                        String upper = roleName.toUpperCase();
                        authorities.add(new SimpleGrantedAuthority(upper));
                        if (!upper.startsWith("ROLE_")) {
                            authorities.add(new SimpleGrantedAuthority("ROLE_" + upper));
                        }
                    }
                }
            }
        }
    }
}
