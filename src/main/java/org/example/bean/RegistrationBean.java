package org.example.bean;

import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import org.example.service.UserService;

@Named
@RequestScoped
public class RegistrationBean {

    @Inject
    private UserService userService;

    private String username;
    private String password;
    private String confirmation;

    public String register() {
        FacesContext context = FacesContext.getCurrentInstance();

        try {
            userService.register(username, password, confirmation);
            context.getExternalContext().getFlash().setKeepMessages(true);
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
                    "Аккаунт создан. Теперь можно войти.", null));
            return "/login.xhtml?faces-redirect=true";
        } catch (IllegalArgumentException e) {
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, e.getMessage(), null));
            context.validationFailed();
            return null;
        } finally {
            password = null;
            confirmation = null;
        }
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

    public String getConfirmation() {
        return confirmation;
    }

    public void setConfirmation(String confirmation) {
        this.confirmation = confirmation;
    }
}
