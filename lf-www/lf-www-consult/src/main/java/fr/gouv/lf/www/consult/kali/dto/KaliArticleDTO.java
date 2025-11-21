package fr.gouv.lf.www.consult.kali.dto;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.www.consult.legi.dto.ArticleDTO;

public class KaliArticleDTO extends ArticleDTO {

  private String url;
  private String version;
  private String conditionDiff;
  private String historique;
  private String surtitre;
  private boolean removeFromSummary = false;
  private List<KaliArticleDTO> articlesRevision = new ArrayList<>();
  private List<KaliLienCitationDTO> citations = new ArrayList<>();
  private List<KaliLienCitationDTO> citeurs = new ArrayList<>();

  @Override
  public boolean isArticle() {
      return true;
  }

  @Override
  public boolean isSection() {
      return false;
  }

  @Override
  public boolean containsArticle() {
      return false;
  }

  @Override
  public boolean containsSection() {
      return false;
  }

  public List<KaliArticleDTO> getArticlesRevision() {
      return articlesRevision;
  }

  public boolean hasRevision() {
      return !articlesRevision.isEmpty();
  }

  @Override
  public boolean isAbrogated() {
      return (!EtatJuridique.VIGUEUR.toString().equals(getJurisState())
            && !EtatJuridique.VIGUEUR_ETEN.toString().equals(getJurisState())
            && !EtatJuridique.VIGUEUR_NON_ETEN.toString().equals(getJurisState()));
  }

  public String getUrl() {
      return url;
  }

  public void setUrl(String url) {
      this.url = url;
  }

  public String getVersion() {
      return version;
  }

  public void setVersion(String version) {
      this.version = version;
  }

  @Override
  public boolean isComporteLiens() {

      return !articlesRevision.isEmpty();
  }

  public String getConditionDiff() {
      return conditionDiff;
  }

  public void setConditionDiff(String conditionDiff) {
      this.conditionDiff = conditionDiff;
  }

  public List<KaliLienCitationDTO> getCitations() {
      return citations;
  }

  public String labelEtatJuridique() {
      EtatJuridique etat = EtatJuridique.getEnumFromString(getJurisState());

      if (etat != null) {
        return StringUtils.capitalize(etat.getPrepositionMasc());
      }
      return getJurisState();
  }

  public List<KaliLienCitationDTO> getCiteurs() {
      return citeurs;
  }

  public String getHistorique() {
      return historique;
  }

  public void setHistorique(String historique) {
      this.historique = historique;
  }

  public String getSurtitre() {
      return surtitre;
  }

  public void setSurtitre(String surtitre) {
      this.surtitre = surtitre;
  }

  public boolean isRemoveFromSummary() { return removeFromSummary; }

  public void setRemoveFromSummary(boolean removeFromSummary) { this.removeFromSummary = removeFromSummary; }

}
