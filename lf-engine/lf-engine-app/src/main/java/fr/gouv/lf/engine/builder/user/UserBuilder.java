/**
 *
 */
package fr.gouv.lf.engine.builder.user;

import java.util.Date;

import fr.gouv.lf.commons.impl.model.user.User;
import fr.gouv.lf.engine.api.model.request.user.UserRequest;

/**
 * @author lreignat
 *
 */
public class UserBuilder {

  private User user;

  public UserBuilder() {
      super();
      this.user = new User();
  }

  public UserBuilder civility(String civility) {
      user.setCivility(civility);
      return this;
  }

  public UserBuilder mail(String mail) {
      user.setMail(mail);
      return this;
  }

  public UserBuilder password(String credentials) {
      user.setCredentials(credentials);
      return this;
  }

  public UserBuilder lastName(String lastName) {
      user.setLastName(lastName);
      return this;
  }

  public UserBuilder firstName(String firstName) {
      user.setFirstName(firstName);
      return this;
  }

  public UserBuilder valid(boolean valid) {
      user.setValid(valid);
      return this;
  }

  public UserBuilder creationDate(Date creationDate) {
      user.setCreationDate(creationDate);
      return this;
  }

  public UserBuilder connexionDate(Date connexionDate) {
      user.setConnexionDate(connexionDate);
      return this;
  }

  public UserBuilder lastConnexionDate(Date lastConnexionDate) {
      user.setLastConnexionDate(lastConnexionDate);
      return this;
  }

  public User build() {
      return user;
  }

  public User build(UserRequest request) {
      return civility(request.getCivility()).mail(request.getEmail())
            .password(request.getCredentials()).lastName(request.getLastName())
            .firstName(request.getFirstName()).connexionDate(request.getConnexionDate())
            .lastConnexionDate(request.getLastConnexionDate()).valid(false).creationDate(new Date())
            .build();
  }
}
