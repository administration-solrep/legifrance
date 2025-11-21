package fr.gouv.lf.commons.impl.model.article;

import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.time.DateFormatUtils;

import java.util.Date;

@Schema(description = "Objet représentant le détail d'un élément du contexte")
public class DetailContext {

  @Schema(description="Date de début", example="1979-07-01")
  private String debut = "";

  @Schema(description="Date de fin", example="2999-01-01")
  private String fin = "";

  @Schema(description="Titre", example="2e Sous-section : Revenu global")
  private String titre = "";

  @Schema(description="Chemin pour arriver à l'élément dans le XML", example="/ARTICLE/CONTEXTE/TEXTE/TM/TM/TM/TM/TM/TM/TITRE_TM")
  private String xPath = "";

  @Schema(description="Chronical ID", example="LEGISCTA000006179574")
  private String cid = "";

  @Schema(description="Identifiant technique", example="LEGISCTA000006179574")
  private String id = "";

  @Schema(description="Etat juridique", example="VIGUEUR")
  private String etat = "";

  public DetailContext() {
      super();
  }

  public DetailContext(Date debut, Date fin, String titre, String xPath, String cid, String id) {
      this(DateFormatUtils.format(debut, "yyyy-MM-dd"), DateFormatUtils.format(fin, "yyyy-MM-dd"),
            titre, xPath, cid, id);
  }

  public DetailContext(String debut, String fin, String titre, String xPath, String cid,
        String id) {
      this.debut = debut;
      this.fin = fin;
      this.titre = titre;
      this.xPath = xPath;
      this.cid = cid;
      this.id = id;
  }

  public String getDebut() {
      return debut;
  }

  public void setDebut(String debut) {
      this.debut = debut;
  }

  public String getFin() {
      return fin;
  }

  public void setFin(String fin) {
      this.fin = fin;
  }

  public String getTitre() {
      return titre;
  }

  public void setTitre(String titre) {
      this.titre = titre;
  }

  public String getxPath() {
      return xPath;
  }

  public void setxPath(String xPath) {
      this.xPath = xPath;
  }

  public String getCid() {
      return cid;
  }

  public void setCid(String cid) {
      this.cid = cid;
  }

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public String getEtat() {
      return etat;
  }

  public void setEtat(String state) {
      this.etat = state;
  }
}
