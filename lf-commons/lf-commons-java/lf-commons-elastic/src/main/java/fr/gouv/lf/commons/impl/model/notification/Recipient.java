package fr.gouv.lf.commons.impl.model.notification;

import java.util.Map;

public class Recipient {

  private final String emailAddress;

  private final Map<String, Object> parameters;

  public Recipient(String emailAddress, Map<String, Object> parameters) {
      super();
      this.emailAddress = emailAddress;
      this.parameters = parameters;
  }

  public String getEmailAddress() {
      return emailAddress;
  }

  public Map<String, Object> getParameters() {
      return parameters;
  }

}
