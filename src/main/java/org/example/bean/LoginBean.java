package org.example.bean;

import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletRequest;
import org.example.dto.AuthenticatedUser;
import org.example.service.AuthService;
import org.example.service.SessionService;

import java.util.Optional;

@Named
@RequestScoped
public class LoginBean {

    @Inject
    private AuthService authService;

    @Inject
    private SessionService sessionService;

    private String username;
    private String password;

    public String login() {
        FacesContext context = FacesContext.getCurrentInstance();

        try {
            Optional<AuthenticatedUser> user = authService.authenticate(username, password);

            if (user.isEmpty()) {
                context.addMessage(null, new FacesMessage(
                        FacesMessage.SEVERITY_ERROR,
                        "Неверный логин или пароль",
                        null
                ));

                context.validationFailed();
                return null;
            }

            sessionService.login(getRequest(), user.get());

            return "/check.xhtml?faces-redirect=true";
        } finally {
            password = null;
        }
    }

    private HttpServletRequest getRequest() {
        return (HttpServletRequest) FacesContext.getCurrentInstance()
                .getExternalContext().getRequest();
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}