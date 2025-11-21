package fr.gouv.lf.engine.builder.notification;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import fr.gouv.lf.commons.core.enums.notification.MailTypeEnum;
import fr.gouv.lf.commons.core.enums.notification.NotificationStatusEnum;
import fr.gouv.lf.commons.impl.model.notification.Email;
import fr.gouv.lf.commons.impl.model.notification.EmailDefaultImpl;
import fr.gouv.lf.commons.impl.model.notification.Recipient;

public class EmailBuilder {

  private NotificationStatusEnum status = NotificationStatusEnum.NEW;
  private List<Recipient> recipients = new ArrayList<>();
  private MailTypeEnum mailType;
  private Date creationDate;
  private Date statusDate;

  public static EmailBuilder create() {
      return new EmailBuilder();
  }

  public EmailBuilder withStatus(NotificationStatusEnum status) {
      this.status = status;
      return this;
  }

  public EmailBuilder withMailType(MailTypeEnum mailType) {
      this.mailType = mailType;
      return this;
  }

  public EmailBuilder withRecipient(Recipient recipient) {
      recipients.add(recipient);
      return this;
  }

  public EmailBuilder withCreationDate(Date creationDate) {
      this.creationDate = creationDate;
      return this;
  }

  public EmailBuilder withStatusDate(Date statusDate) {
      this.statusDate = statusDate;
      return this;
  }

  public Email build() {
      return new EmailDefaultImpl(recipients, mailType, status, creationDate, statusDate);
  }

}
