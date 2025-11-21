package fr.gouv.lf.commons.impl.model.notification;

import java.util.Date;

import fr.gouv.lf.commons.core.enums.notification.NotificationStatusEnum;
import fr.gouv.lf.commons.core.enums.notification.NotificationTypeEnum;

public interface Notification {

  NotificationStatusEnum getStatus();

  NotificationTypeEnum getNotificationType();

  Date getCreationDate();

  Date getStatusDate();

}
