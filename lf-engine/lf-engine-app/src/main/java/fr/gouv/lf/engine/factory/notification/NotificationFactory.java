package fr.gouv.lf.engine.factory.notification;

import java.util.Date;

import fr.gouv.lf.commons.core.enums.notification.MailTypeEnum;
import fr.gouv.lf.commons.core.enums.notification.NotificationStatusEnum;
import fr.gouv.lf.commons.impl.model.notification.Email;
import fr.gouv.lf.engine.api.model.request.user.UserRequest;
import fr.gouv.lf.engine.builder.notification.AccountCreationEmailRecipientBuilder;
import fr.gouv.lf.engine.builder.notification.EmailBuilder;

public class NotificationFactory {

  private static NotificationFactory instance;

  protected NotificationFactory() {
      super();
  }

  public static NotificationFactory getInstance() {
      if(instance == null) {
        instance = new NotificationFactory();
      }
      return instance;
  }

  public Email createAccountCreationEmail(UserRequest userRequest) {
      Date now = new Date();
      return EmailBuilder.create()
            .withMailType(MailTypeEnum.CREATION_COMPTE)
            .withStatus(NotificationStatusEnum.NEW)
            .withRecipient(AccountCreationEmailRecipientBuilder.create()
                  .withEmailAddress(userRequest.getEmail())
                  .withLink("http://test-url.example.com/utilisateur/activation/" + userRequest.getId())
                  .build())
            .withCreationDate(now)
            .withStatusDate(now)
            .build();
  }

}
