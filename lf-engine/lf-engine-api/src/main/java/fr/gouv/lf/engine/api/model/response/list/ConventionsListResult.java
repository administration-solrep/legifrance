package fr.gouv.lf.engine.api.model.response.list;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Objet représentant un résultat de texte de convention collective")
public class ConventionsListResult {

  @Schema(example="KALITEXT000005651341",description="Identifiant unique")
  private String id;

  @Schema(example="KALITEXT000005651341",description="Chronical ID")
  private String cid;

  @Schema(example="ABROGE",description="Etat juridique du texte")
  private String etat;

  @Schema(example="Convention collective nationale pour le personnel d'encadrement de l'industrie de la fabrication de la chaux du 27 avril 1981, mise à jour au 1er mars 1982.  Etendue par arrêté du 5 novembre 1982 JONC 21 décembre 1982.",
    description="Titre")
  private String titre;

  @Schema(example="1119",description="IDCC")
  private String idcc;

  @Schema(example="KALICONT000005635668",description="Chronical ID du conteneur")
  private String cidConteneur;

  private String pdfFileName;
  private String pdfFileSize;
  private String pdfFilePath;

  @Schema(description="Description de fusion")
  private String descriptionFusion;

  @Schema(description="Texte HTML de la description de fusion")
  private String descriptionFusionHtml;

  public String getIdcc() {
      return idcc;
  }

  public void setIdcc(String idcc) {
      this.idcc = idcc;
  }

  public String getCidConteneur() {
      return cidConteneur;
  }

  public void setCidConteneur(String cidConteneur) {
      this.cidConteneur = cidConteneur;
  }

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public String getCid() {
      return cid;
  }

  public void setCid(String cid) {
      this.cid = cid;
  }

  public String getEtat() {
      return etat;
  }

  public void setEtat(String etat) {
      this.etat = etat;
  }

  public String getTitre() {
      return titre;
  }

  public void setTitre(String titre) {
      this.titre = titre;
  }

public String getPdfFileName() {
  return pdfFileName;
}

public void setPdfFileName(String pdfFileName) {
  this.pdfFileName = pdfFileName;
}

public String getPdfFileSize() {
  return pdfFileSize;
}

public void setPdfFileSize(String pdfFileSize) {
  this.pdfFileSize = pdfFileSize;
}

public String getPdfFilePath() {
  return pdfFilePath;
}

public void setPdfFilePath(String pdfFilePath) {
  this.pdfFilePath = pdfFilePath;
}

  public String getDescriptionFusion() {
      return descriptionFusion;
  }

  public void setDescriptionFusion(String descriptionFusion) {
      this.descriptionFusion = descriptionFusion;
  }

  public String getDescriptionFusionHtml() {
      return descriptionFusionHtml;
  }

  public void setDescriptionFusionHtml(String descriptionFusionHtml) {
      this.descriptionFusionHtml = descriptionFusionHtml;
  }
}
