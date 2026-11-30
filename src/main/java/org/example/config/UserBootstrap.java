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
        userService.ensureUser(
                System.getenv("INITIAL_ADMIN_USERNAME"),
                System.getenv("INITIAL_ADMIN_PASSWORD"),
                UserRole.ADMIN
        );

        userService.ensureUser(
                System.getenv("INITIAL_USER_USERNAME"),
                System.getenv("INITIAL_USER_PASSWORD"),
                UserRole.USER
        );
    }
}