package fr.gouv.lf.commons.impl.model.notification;

import java.util.Date;
import java.util.List;

import fr.gouv.lf.commons.core.enums.notification.MailTypeEnum;
import fr.gouv.lf.commons.core.enums.notification.NotificationStatusEnum;
import fr.gouv.lf.commons.core.enums.notification.NotificationTypeEnum;

public class EmailDefaultImpl implements Email {

  private final List<Recipient> recipients;
  private final MailTypeEnum mailType;
  private final NotificationStatusEnum status;
  private final Date creationDate;
  private final Date statusDate;

  public EmailDefaultImpl(List<Recipient> recipients, MailTypeEnum mailType,
        NotificationStatusEnum status, Date creationDate, Date statusDate) {
      this.recipients = recipients;
      this.mailType = mailType;
      this.status = status;
      this.creationDate = creationDate;
      this.statusDate = statusDate;
  }

  @Override
  public NotificationStatusEnum getStatus() {
      return status;
  }

  @Override
  public NotificationTypeEnum getNotificationType() {
      return NotificationTypeEnum.MAIL;
  }

  @Override
  public MailTypeEnum getMailType() {
      return mailType;
  }

  @Override
  public List<Recipient> getRecipients() {
      return recipients;
  }

  @Override
  public Date getCreationDate() {
      return creationDate;
  }

  @Override
  public Date getStatusDate() {
      return statusDate;
  }

  @Override
  public String getTemplateId() {
      return mailType.getTemplateId();
  }

}
