/**
 *
 */
package fr.gouv.lf.engine.builder.user;

import fr.gouv.lf.engine.api.model.response.user.UserResponse;
import fr.gouv.lf.engine.api.model.response.user.UserResponseField;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.Date;
import java.util.Map;

/**
 * @author lreignat
 *
 */
public class UserResponseBuilder {

  private static final Logger LOGGER = LoggerFactory.getLogger(UserResponseBuilder.class);

  private UserResponse response;

  public UserResponseBuilder() {
      super();
      response = new UserResponse();
  }

  public UserResponseBuilder civility(Object value) {
      if (value != null) {
        response.setCivility(getStringValue(value));
      }
      return this;
  }

  public UserResponseBuilder mail(Object value) {
      if (value != null) {
        response.setMail(getStringValue(value));
      }
      return this;
  }

  public UserResponseBuilder credentials(Object value) {
      if (value != null) {
        response.setCredentials(getStringValue(value));
      }
      return this;
  }

  public UserResponseBuilder firstName(Object value) {
      if (value != null) {
        response.setFirstName(getStringValue(value));
      }
      return this;
  }

  public UserResponseBuilder lastName(Object value) {
      if (value != null) {
        response.setLastName(getStringValue(value));
      }
      return this;
  }

  public UserResponseBuilder valid(Object value) {
      if (value != null) {
        response.setValid(getBooleanValue(value));
      }
      return this;
  }

  public UserResponseBuilder creationDate(Object value) {
      if (value != null) {
        response.setCreationDate(getDateValue(value));
      }
      return this;
  }

  public UserResponseBuilder connexionDate(Object value) {
      if (value != null) {
        response.setConnexionDate(getDateValue(value));
      }
      return this;
  }

  public UserResponseBuilder lastConnexionDate(Object value) {
      if (value != null) {
        response.setLastConnexionDate(getDateValue(value));
      }
      return this;
  }

  public UserResponse build() {
      return response;
  }

  public UserResponse build(Map<String, Object> user) {

      return civility(user.getOrDefault(UserResponseField.CIVILITY.getValue(), null))
            .mail(user.getOrDefault(UserResponseField.EMAIL.getValue(), null))
            .credentials(user.getOrDefault(UserResponseField.CREDENTIALS.getValue(), null))
            .firstName(user.getOrDefault(UserResponseField.FIRST_NAME.getValue(), null))
            .lastName(user.getOrDefault(UserResponseField.LAST_NAME.getValue(), null))
            .valid(user.getOrDefault(UserResponseField.VALID.getValue(), null))
            .creationDate(user.getOrDefault(UserResponseField.CREATION_DATE.getValue(), null))
            .connexionDate(user.getOrDefault(UserResponseField.CONNEXION_DATE.getValue(), null))
            .lastConnexionDate(user.getOrDefault(UserResponseField.LAS_CONNEXION_DATE, null))
            .build();
  }

  private String getStringValue(Object value) {
      if (!checkValue(value)) {
        return null;
      }
      return value.toString();
  }

  private Boolean getBooleanValue(Object value) {
      if (!checkValue(value)) {
        return null;
      }
      return Boolean.valueOf(getStringValue(value));
  }

  private Date getDateValue(Object value) {
      if (!checkValue(value)) {
        return null;
      }
      String stringValue = getStringValue(value);
      return Date.from(Instant.ofEpochMilli(Long.valueOf(stringValue)));
  }

  private boolean checkValue(Object value) {
      if (value == null) {
        LOGGER.warn("{}", "The value is null => return false");
        return false;
      }

      LOGGER.debug("Retrieve value of type {}", value.getClass().getName());
      return true;

  }

}
