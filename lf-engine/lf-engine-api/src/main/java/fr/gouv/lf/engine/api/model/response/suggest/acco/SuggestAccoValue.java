package fr.gouv.lf.engine.api.model.response.suggest.acco;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Element de suggestion
 *
 * @author gsimonet
 *
 */
@Schema(description = "Objet représentant une suggestion constituée d'un SIRET + raison sociale d'une entreprise pour les accords d'entreprises")
public class SuggestAccoValue {

  @Schema(description="SIRET")
  private String siret;

  @Schema(description="Raison sociale")
  private String raisonSociale;

  public String getSiret() {
      return siret;
  }

  public void setSiret(String siret) {
      this.siret = siret;
  }

  public String getRaisonSociale() {
      return raisonSociale;
  }

  public void setRaisonSociale(String raisonSociale) {
      this.raisonSociale = raisonSociale;
  }

}
