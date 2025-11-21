package fr.gouv.lf.commons.impl.model.texte;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Objet représentant un sommaire")
public class TexteSommaire {

  @Schema(example="",description="Identifiant")
  private String id;

  @Schema(example="",description="Abstracts")
  private String abstrats;

  @Schema(example="",description="Résumé principal")
  private String resumePrincipal;

  @Schema(example="",description="Autre résumé")
  private String autreResume;

  public TexteSommaire() {
      super();
  }

  public TexteSommaire(String id) {
      this.id = id;
  }

  public String getAbstrats() {
      return abstrats;
  }

  public void setAbstrats(String abstrats) {
      this.abstrats = abstrats;
  }

  public String getResumePrincipal() {
      return resumePrincipal;
  }

  public void setResumePrincipal(String resumePrincipal) {
      this.resumePrincipal = resumePrincipal;
  }

  public String getAutreResume() {
      return autreResume;
  }

  public void setAutreResume(String autreResume) {
      this.autreResume = autreResume;
  }

  public String getId() {
      return id;
  }

}
