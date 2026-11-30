package org.example.bean;

import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletRequest;
import org.example.dto.AuthenticatedUser;
import org.example.service.SessionService;

@Named
@RequestScoped
public class CurrentUserBean {

    @Inject
    private SessionService sessionService;

    public boolean isAuthenticated() {
        return sessionService.isAuthenticated(getRequest());
    }

    public boolean isAdmin() {
        return sessionService.isAdmin(getRequest());
    }

    public String getUsername() {
        return sessionService.getCurrentUser(getRequest())
                .map(AuthenticatedUser::username)
                .orElse("");
    }

    public String logout() {
        sessionService.logout(getRequest());

        return "/login.xhtml?faces-redirect=true";
    }

    private HttpServletRequest getRequest() {
        return (HttpServletRequest) FacesContext.getCurrentInstance()
                .getExternalContext().getRequest();
    }
}