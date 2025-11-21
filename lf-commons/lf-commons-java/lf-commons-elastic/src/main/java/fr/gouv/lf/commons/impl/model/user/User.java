/**
 *
 */
package fr.gouv.lf.commons.impl.model.user;

import java.io.Serializable;
import java.util.Date;

/**
 * @author lreignat
 *
 */
public class User implements Serializable {

  private static final long serialVersionUID = 591110437561053573L;

  private String civility;
  private String mail;
  private String credentials;
  private String token;
  private String firstName;
  private String lastName;
  private Boolean valid;
  private Date creationDate;
  private Date connexionDate;
  private Date lastConnexionDate;

  public User() {
      super();
  }

  public User(String email) {
      this();
      this.mail = email;
      this.valid = false;
      this.creationDate = new Date();
  }

  /**
   * @return the civility
   */
  public String getCivility() {
      return civility;
  }

  /**
   * @param civility
   *           the civility to set
   */
  public void setCivility(String civility) {
      this.civility = civility;
  }

  /**
   * @return the mail
   */
  public String getMail() {
      return mail;
  }

  /**
   * @param mail
   *           the mail to set
   */
  public void setMail(String mail) {
      this.mail = mail;
  }

  /**
   * @return the credentials
   */
  public String getCredentials() {
      return credentials;
  }

  /**
   * @param credentials
   *           the password to set
   */
  public void setCredentials(String credentials) {
      this.credentials = credentials;
  }

  /**
   * @return the firstName
   */
  public String getFirstName() {
      return firstName;
  }

  /**
   * @param firstName
   *           the firstName to set
   */
  public void setFirstName(String firstName) {
      this.firstName = firstName;
  }

  /**
   * @return the name
   */
  public String getLastName() {
      return lastName;
  }

  /**
   * @param name
   *           the name to set
   */
  public void setLastName(String lastName) {
      this.lastName = lastName;
  }

  /**
   * @return the connexionDate
   */
  public Date getConnexionDate() {
      return connexionDate;
  }

  /**
   * @param connexionDate
   *           the connexionDate to set
   */
  public void setConnexionDate(Date connexionDate) {
      this.connexionDate = connexionDate;
  }

  /**
   * @return the lastConnexionDate
   */
  public Date getLastConnexionDate() {
      return lastConnexionDate;
  }

  /**
   * @param lastConnexionDate
   *           the lastConnexionDate to set
   */
  public void setLastConnexionDate(Date lastConnexionDate) {
      this.lastConnexionDate = lastConnexionDate;
  }

  /**
   * @return the valid
   */
  public Boolean isValid() {
      return valid;
  }

  /**
   * @param valid
   *           the valid to set
   */
  public void setValid(Boolean valid) {
      this.valid = valid;
  }

  /**
   * @return the creationDate
   */
  public Date getCreationDate() {
      return creationDate;
  }

  /**
   * @param creationDate
   *           the creationDate to set
   */
  public void setCreationDate(Date creationDate) {
      this.creationDate = creationDate;
  }

  /**
   * @return the token
   */
  public String getToken() {
      return token;
  }

  /**
   * @param token
   *           the token to set
   */
  public void setToken(String token) {
      this.token = token;
  }
}
