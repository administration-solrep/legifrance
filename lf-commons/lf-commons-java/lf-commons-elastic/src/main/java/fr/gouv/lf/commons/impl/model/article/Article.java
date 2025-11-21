package fr.gouv.lf.commons.impl.model.article;

import fr.gouv.lf.commons.es.intf.IIdentifiable;
import fr.gouv.lf.commons.impl.model.chrono.LienModification;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.StringUtils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Schema(description = "Objet représentant le détail d'un article")
public class Article extends SimpleArticle implements LecteurChrono, IIdentifiable {

  @Schema(description="Identifiant ELI")
  private String idEli;

  @Schema(description="Alias ELI")
  private String idEliAlias;

  @Schema(description="Liste des calipsos")
  private List<String> calipsos = new ArrayList<>();

  @Schema(description="Liste des versions du texte contenant l'article")
  private List<TextTitle> textTitles = new ArrayList<>();

  @Schema(description="Contenu nota")
  private String nota;

  @Schema(description="Contenu nota au format HTML")
  private String notaHtml;

  @Schema(description="Liste des activités")
  private List<String> activitePro = new ArrayList<>();

  @Schema(description="Liste des numéros de brochure")
  private List<String> numeroBrochure = new ArrayList<>();

  @Schema(description="Numéro du bulletin officiel")
  private String numeroBo;

  @Schema(description="Liste d'id de conteneurs")
  private List<Conteneur> conteneurs = new ArrayList<>();

  @Schema(description="Liste des liens de modification de l'article")
  private List<LienModification> lienModifications = new ArrayList<>();

  @Schema(description="Liste des liens de citation de l'article")
  private List<LienCitation> lienCitations = new ArrayList<>();

  @Schema(description="Liste des liens de concordance de l'article")
  private List<LienConcorde> lienConcordes = new ArrayList<>();

  @Schema(description="Autres liens de l'article")
  private List<Lien> lienAutres = new ArrayList<>();

  @Schema(description="Liste des versions de l'article")
  private List<ArticleVersion> articleVersions = new ArrayList<>();

  @Schema(description="Liste des numéros de l'article")
  private List<String> computedNums = new ArrayList<>();

  @Schema(description="Version précédente")
  private String versionPrecedente;

  @Schema(description="Condition différée => Spécifique conventions collectives")
  private String conditionDiffere;

  @Schema(description="Historique => Spécifique conventions collectives")
  private String historique;

  @Schema(description="Surtitre => Spécifique conventions collectives")
  private String surtitre;

  @Schema(description="Renvoi sur contenu d'article (Exemple : (1))")
  private String renvoi;

  @Schema(description="Informations complémentaires")
  private String infosComplementaires;

  @Schema(description="Texte HTML des informations complémentaires")
  private String infosComplementairesHtml;

  @Schema(description="Informations restructuration de branche")
  private String infosRestructurationBranche;

  @Schema(description="Texte HTML des informations restructuration de branche")
  private String infosRestructurationBrancheHtml;

  @Schema(description="Indique s'il y a plus qu'une version")
  private Boolean isMultipleVersions = false;

  @Schema(description="Determine si l'article possède des liens Service Public à afficher")
  private boolean comporteLiensSP=false;


  public String getIdEli() {
      return idEli;
  }

  public void setIdEli(String idEli) {
      this.idEli = idEli;
  }

  public String getIdEliAlias() {
      return idEliAlias;
  }

  public void setIdEliAlias(String idEliAlias) {
      this.idEliAlias = idEliAlias;
  }

  public List<String> getCalipsos() {
      return calipsos;
  }

  public void setCalipsos(List<String> calipsos) {
      this.calipsos = calipsos;
  }

  public String getNota() {
      return nota;
  }

  public void setNota(String nota) {
      this.nota = nota;
  }

  public String getNotaHtml() {
      return notaHtml;
  }

  public void setNotaHtml(String notaHtml) {
      this.notaHtml = notaHtml;
  }

  public List<String> getActivitePro() {
      return activitePro;
  }

  public void setActivitePro(List<String> activitePro) {
      this.activitePro = activitePro;
  }

  public List<String> getNumeroBrochure() {
      return numeroBrochure;
  }

  public void setNumeroBrochure(List<String> numeroBrochure) {
      this.numeroBrochure = numeroBrochure;
  }

  public String getNumeroBo() {
      return numeroBo;
  }

  public void setNumeroBo(String numeroBo) {
      this.numeroBo = numeroBo;
  }

  public List<Conteneur> getConteneurs() {
      return conteneurs;
  }

  public void setConteneurs(List<Conteneur> conteneurs) {
      this.conteneurs = conteneurs;
  }

  public List<TextTitle> getTextTitles() {
      return textTitles;
  }

  public void setTextTitles(List<TextTitle> textTitles) {
      this.textTitles = textTitles;
  }

  public List<LienModification> getLienModifications() {
      return lienModifications;
  }

  public void setLienModifications(List<LienModification> lienModifications) {
      this.lienModifications = lienModifications;
  }

  public boolean isComporteLiensSP() {
      return comporteLiensSP;
  }

  public void setComporteLiensSP(boolean comporteLiensSP) {
      this.comporteLiensSP = comporteLiensSP;
  }

  public List<LienCitation> getLienCitations() {
      return lienCitations;
  }

  public List<LienConcorde> getLienConcordes() {
      return lienConcordes;
  }

  public List<Lien> getLienAutres() {
      return lienAutres;
  }

  public List<String> getComputedNums() {
      return computedNums;
  }

  public String getHistorique() {
      return historique;
  }

  public void setHistorique(String historique) {
      this.historique = historique;
  }

  public boolean getIsMultipleVersions() {
      return isMultipleVersions;
  }

  public void setIsMultipleVersions(boolean isMultipleVersions) {
      this.isMultipleVersions = isMultipleVersions;
  }

  @Override
  public DetailLectureChrono detailLectureChrono() {
      DetailLectureChrono dlc = new DetailLectureChrono();

      // On gère la date de début
      dlc.setDateDebut(this.getDateDebut());
      if ("ENTIEREMENT_MODIF".equals(this.getType())) {
        // Il faut la calculer pour les entièrement modificateurs
        dlc.setDateDebut(calculDateDebutEntierementModif());

      }

      dlc.setDateFin(this.getDateFin());
      dlc.setContext(this.getContext());
      dlc.setId(this.getId());
      dlc.setCid(this.getCid());
      dlc.setNum(this.getNum());
      dlc.setEtatJuridique(this.getEtat());
      dlc.setLienModifications(this.getLienModifications());
      dlc.setVersionPrecedente(this.getVersionPrecedente());
      dlc.setNumeroOrdre(this.getOrdre());
      dlc.setPremiereVersion(this.determineSiPremiereversion());
      return dlc;
  }

  private Date calculDateDebutEntierementModif() {
      Date dateDebut = null;
      // On va garder la date de version du texte la plus petite
      boolean premiereDate = true;
      SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
      String datePlusPetite = "";
      try {
        for (DetailContext dc : this.getContext().getTitreTxt()) {
            if (premiereDate) {
              datePlusPetite = dc.getDebut();
            } else {
              if (dc.getDebut().compareTo(datePlusPetite) < 0) {
                  datePlusPetite = dc.getDebut();
              }
            }
            premiereDate = false;
        }
        dateDebut = formatter.parse(datePlusPetite);
      } catch (ParseException e) {
        // En cas de problème, on met la date de début de l'article
        dateDebut = this.getDateDebut();
      }

      return dateDebut;
  }

  public List<ArticleVersion> getArticleVersions() {
      return articleVersions;
  }

  public String getVersionPrecedente() {
      return versionPrecedente;
  }

  public void setVersionPrecedente(String versionPrecedente) {
      this.versionPrecedente = versionPrecedente;
  }

  public String getConditionDiffere() {
      return conditionDiffere;
  }

  public void setConditionDiffere(String conditionDiffere) {
      this.conditionDiffere = conditionDiffere;
  }



  public String getSurtitre() {
      return surtitre;
  }

  public void setSurtitre(String surtitre) {
      this.surtitre = surtitre;
  }

  /**
   * Détermine si la version en cours est la première c'est à dire
   * si sa date de début est la plus ancienne de toutes les versions
   *
   * @return
   */
  private boolean determineSiPremiereversion() {
      String idDateDebutPlusAncienne="";
      boolean premiereVersionEtudiee=true;
      Date datePlusAncienne=null;

      for (ArticleVersion versionCourante : this.getArticleVersions()) {
        if (premiereVersionEtudiee) {
            // C'est la première version, on part du principe que c'est la plus ancienne
            idDateDebutPlusAncienne=versionCourante.getId();
            datePlusAncienne=versionCourante.getDateDebut();
        } else {
            // Sinon on va voir s'il y en a une plus ancienne
            if (versionCourante.getDateDebut().before(datePlusAncienne)) {
              // C'est le cas on la conserve
              idDateDebutPlusAncienne=versionCourante.getId();
              datePlusAncienne=versionCourante.getDateDebut();
            }
        }
        premiereVersionEtudiee=false;
      }

      // C'est la première version si l'id correspond à l'id de
      // la version la plus ancienne
      return idDateDebutPlusAncienne.equals(this.getId());
  }

  public String getArticleVersionEtat(String id) {
    for (ArticleVersion av : this.articleVersions) {
      if (StringUtils.isNotEmpty(av.getId()) && id.equals(av.getId())) {
        return av.getEtat();
      }
    }
    return StringUtils.EMPTY;
  }

  public String getRenvoi() {
    return renvoi;
  }

  public void setRenvoi(String renvoi) {
    this.renvoi = renvoi;
  }

  public String getInfosComplementaires() { return infosComplementaires; }

  public void setInfosComplementaires(String infosComplementaires) { this.infosComplementaires = infosComplementaires; }

  public String getInfosComplementairesHtml() { return infosComplementairesHtml; }

  public void setInfosComplementairesHtml(String infosComplementairesHtml) { this.infosComplementairesHtml = infosComplementairesHtml; }

  public String getInfosRestructurationBranche() { return infosRestructurationBranche; }

  public void setInfosRestructurationBranche(String infosRestructurationBranche) { this.infosRestructurationBranche = infosRestructurationBranche; }

  public String getInfosRestructurationBrancheHtml() { return infosRestructurationBrancheHtml; }

  public void setInfosRestructurationBrancheHtml(String infosRestructurationBrancheHtml) { this.infosRestructurationBrancheHtml = infosRestructurationBrancheHtml; }

  @Override
  public String toString() {
    return "Article [idEli=" + idEli + ", idEliAlias=" + idEliAlias + ", calipsos=" + calipsos + ", textTitles="
        + textTitles + ", nota=" + nota + ", notaHtml=" + notaHtml + ", activitePro=" + activitePro
        + ", numeroBrochure=" + numeroBrochure + ", numeroBo=" + numeroBo + ", conteneurs=" + conteneurs
        + ", lienModifications=" + lienModifications + ", lienCitations=" + lienCitations + ", lienConcordes="
        + lienConcordes + ", lienAutres=" + lienAutres + ", articleVersions=" + articleVersions
        + ", computedNums=" + computedNums + ", versionPrecedente=" + versionPrecedente + ", conditionDiffere="
        + conditionDiffere + ", historique=" + historique + ", surtitre=" + surtitre + ", renvoi=" + renvoi
                + ", infosComplementaires=" + infosComplementaires + ", infosRestructurationBranche=" + infosRestructurationBranche
                + "]";
  }
}
