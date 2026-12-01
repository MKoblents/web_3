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

@Named
@RequestScoped
public class UsersAdminBean {

    @Inject
    private SessionService sessionService;

    @Inject
    private UserService userService;

    private List<UserSummary> users;
    private Long selectedUserId;

    public List<UserSummary> getUsers() {
        if (users == null) {
            users = userService.getUsers(getAdminId());
        }
        return users;
    }

    public List<UserSummary> getPromotableUsers() {
        return getUsers().stream()
                .filter(user -> !user.isAdmin())
                .toList();
    }

    public void promote() {
        FacesContext context = FacesContext.getCurrentInstance();

        try {
            userService.promoteToAdmin(getAdminId(), selectedUserId);
            users = null;
            selectedUserId = null;
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
                    "Роль выдана. Она вступит в силу после следующего входа пользователя.", null));
        } catch (IllegalArgumentException e) {
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, e.getMessage(), null));
            context.validationFailed();
        }
    }

    public Long getSelectedUserId() {
        return selectedUserId;
    }

    public void setSelectedUserId(Long selectedUserId) {
        this.selectedUserId = selectedUserId;
    }

    private Long getAdminId() {
        var request = (HttpServletRequest) FacesContext.getCurrentInstance().getExternalContext().getRequest();
        return sessionService.requireUserId(request);
    }
}
