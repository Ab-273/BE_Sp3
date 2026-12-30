package com.bej.user.service;

import com.bej.common.exception.AppException;
import com.bej.user.exception.UserErrorCode;
import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.keycloak.admin.client.CreatedResponseUtil;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class KeycloakAdminService {

    private final Keycloak keycloak;

    @Value("${keycloak.admin.realm}")
    private String realm;

    public String createKeycloakUser(String phoneNumber, String password, String email, String fullName, List<String> roleNames) {
        RealmResource realmResource = keycloak.realm(realm);

        UserRepresentation user = new UserRepresentation();
        user.setUsername(phoneNumber);
        user.setEmail(email);
        user.setFirstName(fullName);
        user.setEnabled(true);
        user.setEmailVerified(true);

        CredentialRepresentation credential = new CredentialRepresentation();
        credential.setType(CredentialRepresentation.PASSWORD);
        credential.setValue(password);
        credential.setTemporary(false);
        user.setCredentials(List.of(credential));

        try (Response response = realmResource.users().create(user)) {
            if (response.getStatus() == 409) {
                throw new AppException(UserErrorCode.PHONE_ALREADY_EXISTS);
            }
            if (response.getStatus() < 200 || response.getStatus() >= 300) {
                log.error("Keycloak user creation failed with status {}", response.getStatus());
                throw new AppException(UserErrorCode.KEYCLOAK_CREATE_FAILED);
            }

            String userId = CreatedResponseUtil.getCreatedId(response);
            assignRealmRoles(userId, roleNames);
            return userId;
        }
    }

    public void assignRealmRoles(String keycloakUserId, List<String> roleNames) {
        if (roleNames == null || roleNames.isEmpty()) return;
        RealmResource realmResource = keycloak.realm(realm);

        List<RoleRepresentation> roles = roleNames.stream()
                .map(name -> {
                    try {
                        return realmResource.roles().get(name.toUpperCase()).toRepresentation();
                    } catch (Exception e) {
                        throw new AppException(UserErrorCode.ROLE_NOT_FOUND, "Role not found: " + name);
                    }
                })
                .toList();

        realmResource.users().get(keycloakUserId).roles().realmLevel().add(roles);
    }

    public void replaceRealmRoles(String keycloakUserId, List<String> roleNames) {
        RealmResource realmResource = keycloak.realm(realm);
        var roleScope = realmResource.users().get(keycloakUserId).roles().realmLevel();
        List<RoleRepresentation> existing = roleScope.listAll();
        if (!existing.isEmpty()) {
            roleScope.remove(existing);
        }
        assignRealmRoles(keycloakUserId, roleNames);
    }

    public void setEnabled(String keycloakUserId, boolean enabled) {
        var userResource = keycloak.realm(realm).users().get(keycloakUserId);
        UserRepresentation rep = userResource.toRepresentation();
        rep.setEnabled(enabled);
        userResource.update(rep);
    }
}
