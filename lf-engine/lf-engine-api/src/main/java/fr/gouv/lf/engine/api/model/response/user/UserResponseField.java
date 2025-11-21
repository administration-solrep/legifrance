/**
 *
 */
package fr.gouv.lf.engine.api.model.response.user;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import fr.gouv.lf.commons.core.EnumWithValue;

/**
 * @author lreignat
 *
 */
public enum UserResponseField implements EnumWithValue {

  ID("id", String.class),
  CIVILITY("civility", String.class),
  EMAIL("mail", String.class),
  CREDENTIALS("credentials", String.class),
  LAST_NAME("lastName", String.class),
  FIRST_NAME("foreName", String.class),
  VALID("valid", Boolean.class),
  CREATION_DATE("creationDate", String.class),
  CONNEXION_DATE("connexionDate", Date.class),
  LAS_CONNEXION_DATE("lastConnexionDate", Date.class);

  private String value;
  private Class<?> type;

  UserResponseField(String value, Class<?> type) {
      this.value = value;
      this.type = type;
  }

  @Override
  public String getValue() {
      return value;
  }

  public Class<?> getType() {
      return type;
  }

  @Override
  public List<String> getAllValues() {

      List<String> lstAllValues = new ArrayList<>();

      for (UserResponseField enumElem : UserResponseField.values()) {
        lstAllValues.add(enumElem.getValue());
      }

      return lstAllValues;
  }

}
