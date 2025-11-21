package fr.gouv.lf.www.user.dto;

import jakarta.servlet.http.HttpServletRequest;

import java.io.Serializable;
import java.util.Date;

public class UserDTO implements Serializable {

  private static final long serialVersionUID = 3487433299445731462L;

  // userEmail, password, confirmPassword, lastName, foreName
  private String id;
  private String email;
  private String credentials;
  private String confirmation;
  private String lastName;
  private String firstName;
  private Boolean valid;
  private Date creationDate;
  private Date connexionDate;
  private Date lastConnexionDate;

  // Input Fields (from front to back)
  private String captcha;
  private String cgu;

  public UserDTO() {
      super();
  }

  public UserDTO(HttpServletRequest request) {

      this.email = request.getParameter("userEmail");
      this.credentials = request.getParameter("password");
      this.confirmation = request.getParameter("confirmPassword");
      this.lastName = request.getParameter("lastName");
      this.firstName = request.getParameter("firstName");

  }

  public UserDTO(String mail) {
      this.email = mail;
  }

  public void invalidPassword() {
      credentials = null;
      confirmation = null;
      captcha = null;
      cgu = "off";
  }

  /**
   * @return the id
   */
  public String getId() {
      return id;
  }

  /**
   * @param id
   *           the id to set
   */
  public void setId(String id) {
      this.id = id;
  }

  /**
   * @return the email
   */
  public String getEmail() {
      return email;
  }

  /**
   * @param email
   *           the email to set
   */
  public void setEmail(String email) {
      this.email = email;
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
   * @return the confirmation
   */
  public String getConfirmation() {
      return confirmation;
  }

  /**
   * @param confirmation
   *           the confirmation to set
   */
  public void setConfirmation(String confirmation) {
      this.confirmation = confirmation;
  }

  /**
   * @return the lastName
   */
  public String getLastName() {
      return lastName;
  }

  /**
   * @param lastName
   *           the lastName to set
   */
  public void setLastName(String lastName) {
      this.lastName = lastName;
  }

  /**
   * @return the firstName
   */
  public String getFirstName() {
      return firstName;
  }

  /**
   * @param foreName
   *           the firstName to set
   */
  public void setFirstName(String foreName) {
      this.firstName = foreName;
  }

  /**
   * @return the captcha
   */
  public String getCaptcha() {
      return captcha;
  }

  /**
   * @param captcha
   *           the captcha to set
   */
  public void setCaptcha(String captcha) {
      this.captcha = captcha;
  }

  /**
   * @return the cgu
   */
  public String getCgu() {
      return cgu;
  }

  /**
   * @param cgu
   *           the cgu to set
   */
  public void setCgu(String cgu) {
      this.cgu = cgu;
  }

  /**
   * @return the valid
   */
  public Boolean getValid() {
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

}
