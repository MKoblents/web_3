package org.example.bean;

import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletRequest;
import org.example.dto.UserSummary;
import org.example.service.SessionService;
import org.example.service.UserService;

import java.util.List;
import java.util.function.BiConsumer;

@Named
@RequestScoped
public class UsersAdminBean {

    @Inject
    private SessionService sessionService;

    @Inject
    private UserService userService;

    private List<UserSummary> users;

    public List<UserSummary> getUsers() {
        if (users == null) {
            users = userService.getUsers(getAdminId());
        }
        return users;
    }

    public boolean canDelete(UserSummary account) {
        return userService.canDelete(getAdminId(), account.id(), account.username());
    }

    public String promote() {
        return updateAccount(userService::promoteToAdmin,
                "Роль выдана. Она вступит в силу после следующего входа пользователя.");
    }

    public String delete() {
        return updateAccount(userService::delete, "Аккаунт и история проверок удалены.");
    }

    private String updateAccount(BiConsumer<Long, Long> operation, String successMessage) {
        FacesContext context = FacesContext.getCurrentInstance();

        try {
            operation.accept(getAdminId(), getTargetUserId(context));
            context.getExternalContext().getFlash().setKeepMessages(true);
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, successMessage, null));
            return "/users.xhtml?faces-redirect=true";
        } catch (IllegalArgumentException e) {
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, e.getMessage(), null));
            context.validationFailed();
            return null;
        }
    }

    private Long getTargetUserId(FacesContext context) {
        String value = context.getExternalContext().getRequestParameterMap().get("managedUserId");
        try {
            return Long.valueOf(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Пользователь не найден.", e);
        }
    }

    private Long getAdminId() {
        var request = (HttpServletRequest) FacesContext.getCurrentInstance().getExternalContext().getRequest();
        return sessionService.requireUserId(request);
    }
}
