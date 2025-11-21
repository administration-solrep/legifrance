package fr.gouv.lf.commons.impl.model.texte;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Objet représentant un signataire KALI")
public class SignataireKali {

  @Schema(description="Fait A")
  private String faitA;

  @Schema(description="Patronat")
  private String patron;

  @Schema(description="Syndicat")
  private String syndic;

  @Schema(description="Adhésion")
  private String adhesion;

  @Schema(description="Dénonciation")
  private String denonciation;

  @Schema(description="Signataire extérieur")
  private String signExt;

  @Schema(description="Exécution")
  private String execution;

  public String getFaitA() {
      return faitA;
  }

  public void setFaitA(String faitA) {
      this.faitA = faitA;
  }

  public String getPatron() {
      return patron;
  }

  public void setPatron(String patron) {
      this.patron = patron;
  }

  public String getSyndic() {
      return syndic;
  }

  public void setSyndic(String syndic) {
      this.syndic = syndic;
  }

  public String getAdhesion() {
      return adhesion;
  }

  public void setAdhesion(String adhesion) {
      this.adhesion = adhesion;
  }

  public String getDenonciation() {
      return denonciation;
  }

  public void setDenonciation(String denonciation) {
      this.denonciation = denonciation;
  }

  public String getSignExt() {
      return signExt;
  }

  public void setSignExt(String signExt) {
      this.signExt = signExt;
  }

  public String getExecution() {
      return execution;
  }

  public void setExecution(String execution) {
      this.execution = execution;
  }

}
