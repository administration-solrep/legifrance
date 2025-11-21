package fr.gouv.lf.commons.impl.model.article;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Date;

@Schema(description = "Objet représentant les métadonnées d'une version d'un article")
public class ArticleVersion implements Comparable<ArticleVersion> {

  @Schema(description="Identifiant de l'article")
  private String id;

  @Schema(description="Etat juridique")
  private String etat;

  @Schema(description="Version")
  private String version;

  @Schema(description="Date de début de la version")
  private Date dateDebut;

  @Schema(description="Date de fin de la version")
  private Date dateFin;

  @Schema(description="Numéro de l'article")
  private String numero;

  @Schema(description="Numéro d'ordre de l'article. Sert au tri des articles au sein de leur élément parent (section ou texte)")
  private Integer ordre;

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public String getEtat() {
      return etat;
  }

  public void setEtat(String etat) {
      this.etat = etat;
  }

  public String getVersion() {
      return version;
  }

  public void setVersion(String version) {
      this.version = version;
  }

  public Date getDateDebut() {
      return dateDebut;
  }

  public void setDateDebut(Date dateDebut) {
      this.dateDebut = dateDebut;
  }

  public Date getDateFin() {
      return dateFin;
  }

  public void setDateFin(Date dateFin) {
      this.dateFin = dateFin;
  }

  public String getNumero() {
      return numero;
  }

  public void setNumero(String numero) {
      this.numero = numero;
  }

  public Integer getOrdre() {
      return ordre;
  }

  public void setOrdre(Integer ordre) {
      this.ordre = ordre;
  }

  @Override
  public int compareTo(ArticleVersion arg0) {
      // comparer les dates de debut
      int cmpDebut = this.dateDebut.compareTo(arg0.dateDebut);
      int cmpFin = this.dateFin.compareTo(arg0.dateFin);

      // Si la version est initiale, on l'ajoute au debut du treeset
      if (this.getVersion().equals("INITIALE")) {
        cmpDebut = 0;
        cmpFin = -1;
      }
      if (cmpDebut != 0) {
        return cmpDebut;
      } else {
        if (cmpFin !=0 ) {
            // Si les dates debut sont les memes, on compare les dates de Fin
            return cmpFin;
        } else {
            // Si les dates debut sont identiques, on les garde les deux
            return Integer.compare(System.identityHashCode(this), System.identityHashCode(arg0));
        }
      }
  }
}
