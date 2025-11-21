/**
 *
 */
package fr.gouv.lf.engine.api.model.response.user;

import fr.gouv.lf.engine.api.model.response.Response;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Date;

/**
 * User response. This object is sharing between front app and back app
 *
 * @author lreignat
 *
 */
@Schema(description = "Objet décrivant un utilisateur")
public class UserResponse extends Response {

  @Schema(description="Identifiant")
  private String id;

  @Schema(description="Civilité",example="Mr")
  private String civility;

  @Schema(description="Adresse email", example="jean.dupond@mail.fr")
  private String mail;

  @Schema(description="Mot de passe")
  private String credentials;

  @Schema(description="Nom de famille", example="Dupond")
  private String lastName;

  @Schema(description="Prénom", example="Jean")
  private String firstName;

  @Schema(description="Identifie si l'utilisateur a validé son compte", example="true")
  private Boolean valid;

  @Schema(description="Date de création du compte")
  private Date creationDate;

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
  public void setFirstName(String foreName) {
      this.firstName = foreName;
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
