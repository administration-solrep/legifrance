package fr.gouv.lf.www.consult.kali.dto;

import java.util.ArrayList;
import java.util.List;

import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.www.consult.legi.dto.SectionDTO;
import fr.gouv.lf.www.consult.legi.dto.SubPartDTO;

public class KaliSectionDTO extends SectionDTO {

  private String title;
  private String url;
  private List<KaliSectionDTO> lstSubSection = new ArrayList<>();
  private List<KaliArticleDTO> lstArticles = new ArrayList<>();

  @Override
  public boolean isArticle() {

      return false;
  }

  @Override
  public boolean isSection() {

      return true;
  }

  @Override
  public boolean containsArticle() {

      return !lstArticles.isEmpty();
  }

  @Override
  public boolean containsSection() {

      return !lstSubSection.isEmpty();
  }

  public List<KaliArticleDTO> getArticles() {
      return lstArticles;
  }

  public String calculClassePourArbre() {
      String style;
      if (isCurrentlySelected()) {
        style = "item-current";
      } else {
        if (isNoeudCheminSommaire()) {
            style = "opened montrer-noeud";
        } else {
            style = "closed cacher-noeud";
        }

        if (isAbrogated()) {
            style += " abrogated";
        }
      }
      return style;
  }

  public List<KaliSectionDTO> getSections() {
      return lstSubSection;
  }

  public String getTitle() {
      return title;
  }

  public void setTitle(String title) {
      this.title = title;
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

  public List<SubPartDTO> getLstSubPart() {
      List<SubPartDTO> lst = new ArrayList<>();

      lst.addAll(lstArticles);
      lst.addAll(lstSubSection);

      return lst;
  }

}
