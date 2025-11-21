package fr.gouv.lf.engine.api.model.request.user;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;
import java.util.Date;

/**
 * Shared object represented an User in order to request the engine application
 *
 * @author lreignat
 *
 */
@Schema(description = "Objet décrivant une requête sur les comptes utilisateurs")
public class UserRequest implements Serializable {

  private static final long serialVersionUID = -8888029928255059649L;

  @Schema(description="Identifiant")
  private String id;

  @Schema(description="Civilité",example="Mr")
  private String civility;

  @Schema(description="Adresse email", example="jean.dupond@mail.fr")
  private String email;

  @Schema(description="Mot de passe")
  private String credentials;

  @Schema(description="Nom de famille", example="Dupond")
  private String lastName;

  @Schema(description="Prénom", example="Jean")
  private String firstName;

  @Schema(description="Date de la connexion effective")
  private Date connexionDate;

  @Schema(description="Date de la dernière connexion")
  private Date lastConnexionDate;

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
  public void setFirstName(String forName) {
      this.firstName = forName;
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
   * @return the lasConnexionDate
   */
  public Date getLastConnexionDate() {
      return lastConnexionDate;
  }

  /**
   * @param lasConnexionDate
   *           the lasConnexionDate to set
   */
  public void setLastConnexionDate(Date lasConnexionDate) {
      this.lastConnexionDate = lasConnexionDate;
  }

}
