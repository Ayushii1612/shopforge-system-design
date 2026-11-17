package com.shop.notification.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.shop.shared.domain.UserId;
import org.junit.jupiter.api.Test;

class NotificationTest {

    @Test
    void queuesAndSendsNotifications() {
        Notification notification = new Notification(
                UserId.random(),
                NotificationChannel.EMAIL,
                "Order confirmed",
                "Your order has been placed."
        );

        assertThat(notification.getStatus()).isEqualTo(NotificationStatus.QUEUED);

        notification.markSent();
        assertThat(notification.getStatus()).isEqualTo(NotificationStatus.SENT);
    }

    @Test
    void rejectsBlankSubjectOrBody() {
        assertThatThrownBy(() -> new Notification(
                UserId.random(),
                NotificationChannel.SMS,
                " ",
                "body"
        )).isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> new Notification(
                UserId.random(),
                NotificationChannel.PUSH,
                "subject",
                " "
        )).isInstanceOf(IllegalArgumentException.class);
    }
}
