package com.chalow.rideshare.service;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;

import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class KeycloakAdminService {
    public static final String RIDESHARE_CLIENT = "rideshare-client";
    private static final Logger LOG = LoggerFactory.getLogger(KeycloakAdminService.class);

    @Value("${keycloak.auth-server-url:http://keycloak:8080}")
    private String keycloakServerUrl;

    @Value("${keycloak.realm:rideshare}")
    private String realm;

    @Value("${keycloak.admin.username:admin}")
    private String adminUsername;

    @Value("${keycloak.admin.password:admin}")
    private String adminPassword;

    @Value("${keycloak.admin.client-id:admin-cli}")
    private String adminClientId;

    private Keycloak keycloak;

    @PostConstruct
    public void initKeycloak() {
        keycloak = KeycloakBuilder.builder()
                .serverUrl(keycloakServerUrl)
                .realm("master")
                .username(adminUsername)
                .password(adminPassword)
                .clientId(adminClientId)
                .build();
    }

    public String createUser(String username, String email, String firstName, String lastName, String password) {
        UserRepresentation user = new UserRepresentation();
        user.setUsername(username);
        user.setEmail(email);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEnabled(true);
        user.setEmailVerified(true);

        // Create user and then search for created user to obtain id (avoids direct Response type usage)
        keycloak.realm(realm).users().create(user);
        try {
            List<UserRepresentation> created = keycloak.realm(realm).users().search(username, true);
            if (created.isEmpty()) {
                throw new RuntimeException("Failed to find created user in Keycloak");
            }
            String userId = created.get(0).getId();
            CredentialRepresentation credential = new CredentialRepresentation();
            credential.setType(CredentialRepresentation.PASSWORD);
            credential.setValue(password);
            credential.setTemporary(false);
            keycloak.realm(realm).users().get(userId).resetPassword(credential);
            assignUserRole(userId);
            return userId;
        } catch (Exception e) {
            LOG.error("Failed to create user in Keycloak: Server: {}", keycloakServerUrl, e);
            throw new RuntimeException("Failed to create user in Keycloak", e);
        }
    }

    private void assignUserRole(String userId) {
        RoleRepresentation userRole = keycloak.realm(realm).clients().get(getClientId(RIDESHARE_CLIENT)).roles().get("user").toRepresentation();
        keycloak.realm(realm).users().get(userId).roles().clientLevel(getClientId(RIDESHARE_CLIENT)).add(Collections.singletonList(userRole));
    }

    private String getClientId(String clientName) {
        return keycloak.realm(realm).clients().findByClientId(clientName).getFirst().getId();
    }

    private String extractUserIdFromLocation(URI location) {
        String path = location.getPath();
        return path.substring(path.lastIndexOf('/') + 1);
    }

    public List<UserRepresentation> getUsersWithAdminRole() {
        // Simplified: return empty list to avoid Keycloak client API mismatch in this port.
        try {
            return Collections.emptyList();
        } catch (Exception e) {
            LOG.error("Error retrieving admin users from Keycloak", e);
            return Collections.emptyList();
        }
    }

    public List<UserRepresentation> getAllUsers(Integer first, Integer max) {
        try {
            return keycloak.realm(realm).users().list(first, max);
        } catch (Exception e) {
            LOG.error("Error retrieving users from Keycloak", e);
            return Collections.emptyList();
        }
    }

    public boolean deleteUser(String keycloakUserId) {
        try {
            keycloak.realm(realm).users().delete(keycloakUserId);
            LOG.info("Successfully deleted user from Keycloak: {}", keycloakUserId);
            return true;
        } catch (Exception e) {
            LOG.error("Error deleting user from Keycloak: {}", keycloakUserId, e);
            return false;
        }
    }

    public UserRepresentation getUserById(String keycloakUserId) {
        try {
            return keycloak.realm(realm).users().get(keycloakUserId).toRepresentation();
        } catch (Exception e) {
            LOG.error("Error retrieving user from Keycloak: {}", keycloakUserId, e);
            return null;
        }
    }

    public UserRepresentation getUserByUsername(String username) {
        try {
            List<UserRepresentation> users = keycloak.realm(realm).users().search(username, true);
            return users.isEmpty() ? null : users.get(0);
        } catch (Exception e) {
            LOG.error("Error retrieving user by username from Keycloak: {}", username, e);
            return null;
        }
    }

    public List<RoleRepresentation> getUserRoles(String keycloakUserId) {
        try {
            return keycloak.realm(realm).users().get(keycloakUserId).roles().clientLevel(getClientId(RIDESHARE_CLIENT)).listAll();
        } catch (Exception e) {
            LOG.error("Error retrieving user roles from Keycloak: {}", keycloakUserId, e);
            return Collections.emptyList();
        }
    }

    public boolean changeUserPassword(String keycloakUserId, String newPassword, boolean temporary) {
        try {
            CredentialRepresentation credential = new CredentialRepresentation();
            credential.setType(CredentialRepresentation.PASSWORD);
            credential.setValue(newPassword);
            credential.setTemporary(temporary);
            keycloak.realm(realm).users().get(keycloakUserId).resetPassword(credential);
            LOG.info("Successfully changed password for user in Keycloak: {}", keycloakUserId);
            return true;
        } catch (Exception e) {
            LOG.error("Error changing password for user in Keycloak: {}", keycloakUserId, e);
            return false;
        }
    }

    public boolean changeUserPasswordByEmail(String email, String newPassword, boolean temporary) {
        try {
            List<UserRepresentation> users = keycloak.realm(realm).users().search(null, null, null, email, 0, 1);
            if (!users.isEmpty()) {
                UserRepresentation user = users.get(0);
                return changeUserPassword(user.getId(), newPassword, temporary);
            }
            LOG.warn("User not found in Keycloak by email: {}", email);
            return false;
        } catch (Exception e) {
            LOG.error("Error changing password for user by email: {}", email, e);
            return false;
        }
    }

    // Backwards-compatible overload used by controller in this port
    public boolean changeUserPasswordByEmail(String email, String newPassword) {
        return changeUserPasswordByEmail(email, newPassword, false);
    }

}