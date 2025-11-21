package fr.gouv.lf.engine.api.model.request.security;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * @author lreignat
 *
 */
@Schema(description = "Requête de validation de connexion d'un utilisateur. "
      + "La requête retourne les informations utilisateurs si la connexion est OK.")
public class SecurityRequest {

  @Schema(description="Mot de passe de l'utilisateur", requiredMode= Schema.RequiredMode.REQUIRED)
  private String credentials;

  @Schema(description="email de l'utilisateur", requiredMode= Schema.RequiredMode.REQUIRED)
  private String principal;

  /**
   * @return the credentials
   */
  public String getCredentials() {
      return credentials;
  }

  /**
   * @param credentials
   *           the credentials to set
   */
  public void setCredentials(String credentials) {
      this.credentials = credentials;
  }

  /**
   * @return the principal
   */
  public String getPrincipal() {
      return principal;
  }

  /**
   * @param principal
   *           the principal to set
   */
  public void setPrincipal(String principal) {
      this.principal = principal;
  }

}
