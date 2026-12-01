package org.example.config;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.DependsOn;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.inject.Inject;
import org.example.entity.UserRole;
import org.example.service.UserService;

@Singleton
@Startup
@DependsOn("DatabaseMigration")
@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
public class UserBootstrap {

    @Inject
    private UserService userService;

    @PostConstruct
    public void initialize() {
        String adminUsername = System.getenv("INITIAL_ADMIN_USERNAME");
        String userUsername = System.getenv("INITIAL_USER_USERNAME");
        String userPassword = System.getenv("INITIAL_USER_PASSWORD");

        if (adminUsername != null && adminUsername.equals(userUsername)) {
            throw new IllegalArgumentException("Initial admin and user must have different usernames");
        }

        userService.ensureUser(
                adminUsername,
                System.getenv("INITIAL_ADMIN_PASSWORD"),
                UserRole.ADMIN
        );

        if ((userUsername != null && !userUsername.isBlank())
                || (userPassword != null && !userPassword.isBlank())) {
            userService.ensureUser(userUsername, userPassword, UserRole.USER);
        }
    }
}
