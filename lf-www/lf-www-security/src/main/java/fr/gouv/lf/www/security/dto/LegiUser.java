package fr.gouv.lf.www.security.dto;

import java.util.Collection;
import java.util.Collections;
import java.util.Date;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import fr.gouv.lf.engine.api.model.response.security.LoginResponse;

public class LegiUser implements UserDetails {

  private static final long serialVersionUID = 7900307984984061753L;

  private static final String DEFAULT_VALUE = "[SECRET]";

  private String id;
  private String civility;
  private String mail;
  private String lastName;
  private String firstName;
  private Date creationDate;
  private Date connexionDate;
  private Date lastConnexionDate;

  public LegiUser(LoginResponse response) {
      this.id = response.getId();
      this.civility = response.getCivility();
      this.mail = response.getMail();
      this.lastName = response.getLastName();
      this.firstName = response.getFirstName();
      this.creationDate = response.getCreationDate();
      this.connexionDate = response.getConnexionDate();
      this.lastConnexionDate = response.getLastConnexionDate();
  }

  @Override
  public Collection<? extends GrantedAuthority> getAuthorities() {
      return Collections.emptyList();
  }

  @Override
  public String getPassword() {
      return DEFAULT_VALUE;
  }

  @Override
  public String getUsername() {
      return lastName + " " + firstName;
  }

  @Override
  public boolean isAccountNonExpired() {
      return true;
  }

  @Override
  public boolean isAccountNonLocked() {
      return true;
  }

  @Override
  public boolean isCredentialsNonExpired() {
      return true;
  }

  @Override
  public boolean isEnabled() {
      return true;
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
   * @param firstName
   *           the firstName to set
   */
  public void setFirstName(String firstName) {
      this.firstName = firstName;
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
