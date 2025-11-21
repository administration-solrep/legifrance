package fr.gouv.lf.commons.impl.model.notification;

import java.util.List;

import fr.gouv.lf.commons.core.enums.notification.MailTypeEnum;

public interface Email extends Notification {

  MailTypeEnum getMailType();

  List<Recipient> getRecipients();

  String getTemplateId();

}
