package org.example.event;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.event.TransactionPhase;
import jakarta.inject.Inject;

import org.example.websocket.NotificationMessage;
import org.example.websocket.NotificationType;
import org.example.websocket.WebSocketNotificationService;

@ApplicationScoped
public class NotificationObserver {

    @Inject
    private WebSocketNotificationService notificationService;

    public void onHistoryUpdated(@Observes(during = TransactionPhase.AFTER_SUCCESS) HistoryUpdatedEvent event) {
        notificationService.notifyUser(event.userId(), new NotificationMessage(NotificationType.HISTORY_UPDATED));
    }

    public void onUserDeleted(@Observes(during = TransactionPhase.AFTER_SUCCESS) UserDeletedEvent event) {
        notificationService.disconnectUser(event.userId());
    }

    public void onAreaPublished(@Observes(during = TransactionPhase.AFTER_SUCCESS) AreaPublishedEvent event) {
        notificationService.notifyAll(new NotificationMessage(NotificationType.AREA_UPDATED));
    }
    public void onDraftUpdated(
            @Observes(during = TransactionPhase.AFTER_SUCCESS)
            DraftUpdatedEvent event) {

        notificationService.notifyAdmins(
                new NotificationMessage(NotificationType.DRAFT_UPDATED)
        );
    }
}
