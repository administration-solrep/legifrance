package fr.gouv.lf.engine.builder.notification;

import java.util.HashMap;
import java.util.Map;

import fr.gouv.lf.commons.impl.model.notification.Recipient;

public class AccountCreationEmailRecipientBuilder {

  private String emailAddress;

  private Map<String, Object> parameters = new HashMap<>();

  public static AccountCreationEmailRecipientBuilder create() {
      return new AccountCreationEmailRecipientBuilder();
  }

  public AccountCreationEmailRecipientBuilder withEmailAddress(String emailAddress) {
      this.emailAddress = emailAddress;
      return this;
  }

  public AccountCreationEmailRecipientBuilder withLink(String link) {
      parameters.put("link", link);
      return this;
  }

  public Recipient build() {
      return new Recipient(emailAddress, parameters);
  }
}
