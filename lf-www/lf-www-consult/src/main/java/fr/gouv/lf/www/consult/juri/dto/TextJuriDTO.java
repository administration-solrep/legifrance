package fr.gouv.lf.www.consult.juri.dto;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import fr.gouv.lf.commons.impl.model.nomenclature.Nomenclature;
import org.apache.commons.lang3.StringUtils;

import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.model.texte.DecisionAttaquee;
import fr.gouv.lf.commons.impl.model.texte.TexteLien;
import fr.gouv.lf.commons.impl.model.texte.TexteSommaire;

public class TextJuriDTO extends TextDTO {

  private String juridiction;
  private String formation;
  private String president;
  private String rapporteur;
  private String avocats;
  private String avocatsGl;

  private List<TexteSommaire> sommaire = new ArrayList<>();

  private String provenance;
  private String solution;
  private String publication;
  private String typePublicationBulletin;
  private DecisionAttaquee decision;
  private String citation;
  private Date dateLecture;
  private List<TexteLien> liensInterne = new ArrayList<>();
  private List<TexteLien> liensExterne = new ArrayList<>();
  private List<Nomenclature> listPlanClassement = new ArrayList<>();
  private long totalHitPdc;
  private String nature;
  private String origine;


public String getJuridiction() {
      if ("Tribunal des conflits".equalsIgnoreCase(juridiction)) {
        return juridiction;
      } else if ("CASR".equalsIgnoreCase(provenance) || "CASC".equalsIgnoreCase(provenance)) {
        return "Cour de cassation";
      }
      return juridiction;
  }

  public void setJuridiction(String juridiction) {
      this.juridiction = juridiction;
  }

  public String getFormation() {
      if (formation == null) {
        return "";
      }
      switch (formation) {
      case "JURIDICTION_NATIONALE_LIBERTE_CONDITIONNELLE":
        return "Juridiction nationale des libertés conditionnelles";

      case "ASSEMBLEE_PLENIERE":
        return "Assemblée plénière";

      case "COMMISSION_REEXAMEN":
        return "Commission de réexamen";

      case "ORDONNANCE_PREMIER_PRESIDENT":
        return "Ordonnance du premier président";

      case "CHAMBRES_REUNIES":
        return "Chambre réunies";

      case "COMMISSION_REVISION":
        return "Commission de révision";

      case "COMMISSION_REPARATION_DETENTION":
        return "Commission de réparation des détentions";

      case "COUR_REVISION":
        return "Cour de révision";

      default:
        return StringUtils.capitalize(formation.replaceAll("_", " ").toLowerCase(Locale.ROOT));
      }
  }

  public void setFormation(String formation) {
      this.formation = formation;
  }

  public String getPublicationStr() {
      String retour = null;
      if ("T".equalsIgnoreCase(typePublicationBulletin)) {
        retour = "Publié au bulletin";
      } else if (!"CAPP".equalsIgnoreCase(provenance)) {
        retour = "Non publié au bulletin";
      }

      return retour;
  }

  public String getPresident() {
      return president;
  }

  public void setPresident(String president) {
      this.president = president;
  }

  public String getRapporteur() {
      return rapporteur;
  }

  public void setRapporteur(String rapporteur) {
      this.rapporteur = rapporteur;
  }

  public String getAvocats() {
      return avocats;
  }

  public void setAvocats(String avocats) {
      this.avocats = avocats;
  }

  public String getAvocatsGl() {
      return avocatsGl;
  }

  public void setAvocatsGl(String avocatsGl) {
      this.avocatsGl = avocatsGl;
  }

  public Date getDateLecture() {
      return dateLecture;
  }

  public void setDateLecture(Date dateLecture) {
      this.dateLecture = dateLecture;
  }

  public String getProvenance() {
      return provenance;
  }

  public void setProvenance(String provenance) {
      this.provenance = provenance;
  }

  public String getTypePublicationBulletin() {
      return typePublicationBulletin;
  }

  public void setTypePublicationBulletin(String typePublicationBulletin) {
      this.typePublicationBulletin = typePublicationBulletin;
  }

  public String getSolution() {
      return solution;
  }

  public void setSolution(String solution) {
      this.solution = solution;
  }

  public DecisionAttaquee getDecision() {
      return decision;
  }

  public void setDecision(DecisionAttaquee decision) {
      this.decision = decision;
  }

  public String decisionToString() {
      if (decision == null || decision.getFormation() == null) {
        return null;
      } else {
        return decision.getFormation() + ", du "
              + LegifranceDateUtils.formatDate(decision.getDate(), "dd MMMM yyyy");
      }
  }

  public String getPublication() {
      return publication;
  }

  public void setPublication(String publication) {
      this.publication = publication;
  }

  public String getCitation() {
      if (StringUtils.isBlank(citation)) {
        return null;
      }
      return citation.replace("Sur le n", "<br />Sur le n")
            .replaceAll("N([1-9])\\\\s*>\\\\s*N([1-9])\\\\s*>", "<br />Sur les n° $1 et $2 : ")
            .replaceAll("N([1-9])\\\\s*>", "<br />Sur le n° $1 : ");
  }

  public void setCitation(String citation) {
      this.citation = citation;
  }

  public List<TexteLien> getLiensInterne() {
      return liensInterne;
  }

  public void setLiensInterne(List<TexteLien> liensInterne) {
      this.liensInterne = liensInterne;
  }

  public List<TexteLien> getLiensExterne() {
      return liensExterne;
  }

  public void setLiensExterne(List<TexteLien> liensExterne) {
      this.liensExterne = liensExterne;
  }

  public List<Nomenclature> getListPlanClassement() {
      return listPlanClassement;
  }

  public void setListPlanClassement(List<Nomenclature> listPlanClassement) {
      this.listPlanClassement = listPlanClassement;
  }

  public long getTotalHitPdc() {
      return totalHitPdc;
  }

  public void setTotalHitPdc(long totalHitPdc) {
      this.totalHitPdc = totalHitPdc;
  }

  public List<TexteSommaire> getSommaire() {
      return sommaire;
  }

  public String getNature() {
    return nature;
  }

  public void setNature(String nature) {
    this.nature = nature;
  }

  public String getOrigine() {
    return origine;
  }

  public void setOrigine(String origine) {
    this.origine = origine;
  }

  public boolean citationNonVide() {
      if (getCitation() == null) {
        return false;
      }
      String citationAVerifier = getCitation().replaceAll("<ANNEXE><EXEC><RESUME>", "");

      return (citationAVerifier.length() != 0);
  }

  public boolean sommaireNonVide() {
      boolean isSommaireNonVide = false;
      if (sommaire != null && !sommaire.isEmpty()
            && (StringUtils.isNotEmpty(sommaire.get(0).getAbstrats())
                  || StringUtils.isNotEmpty(sommaire.get(0).getResumePrincipal())
                  || StringUtils.isNotEmpty(sommaire.get(0).getAutreResume()))) {
        isSommaireNonVide = true;
      }
      return isSommaireNonVide;
  }

@Override
public String toString() {
  return "TextJuriDTO [juridiction=" + juridiction + ", formation=" + formation + ", president=" + president
      + ", rapporteur=" + rapporteur + ", avocats=" + avocats + ", avocatsGl=" + avocatsGl + ", sommaire="
      + sommaire + ", provenance=" + provenance + ", solution=" + solution + ", publication=" + publication
      + ", typePublicationBulletin=" + typePublicationBulletin + ", decision=" + decision + ", citation="
      + citation + ", dateLecture=" + dateLecture + ", liensInterne=" + liensInterne + ", liensExterne="
      + liensExterne + "]";
}



}
