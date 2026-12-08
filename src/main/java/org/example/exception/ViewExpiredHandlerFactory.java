package org.example.exception;

import jakarta.faces.FacesException;
import jakarta.faces.application.ViewExpiredException;
import jakarta.faces.context.ExceptionHandler;
import jakarta.faces.context.ExceptionHandlerFactory;
import jakarta.faces.context.ExceptionHandlerWrapper;
import jakarta.faces.context.FacesContext;

import java.io.IOException;

public class ViewExpiredHandlerFactory extends ExceptionHandlerFactory {

    public ViewExpiredHandlerFactory(ExceptionHandlerFactory wrapped) {
        super(wrapped);
    }

    @Override
    public ExceptionHandler getExceptionHandler() {
        return new ExceptionHandlerWrapper(getWrapped().getExceptionHandler()) {
            @Override
            public void handle() throws FacesException {
                var events = getUnhandledExceptionQueuedEvents().iterator();
                while (events.hasNext()) {
                    if (isExpiredView(events.next().getContext().getException()) && reloadView()) {
                        events.remove();
                        return;
                    }
                }
                super.handle();
            }
        };
    }

    private boolean isExpiredView(Throwable error) {
        for (Throwable cause = error; cause != null; cause = cause.getCause()) {
            if (cause instanceof ViewExpiredException) {
                return true;
            }
        }
        return false;
    }

    private boolean reloadView() {
        FacesContext context = FacesContext.getCurrentInstance();
        var external = context.getExternalContext();
        if (external.isResponseCommitted()) {
            return false;
        }

        try {
            external.redirect(external.getRequestContextPath() + external.getRequestServletPath());
            context.responseComplete();
            return true;
        } catch (IOException e) {
            throw new FacesException(e);
        }
    }
}
