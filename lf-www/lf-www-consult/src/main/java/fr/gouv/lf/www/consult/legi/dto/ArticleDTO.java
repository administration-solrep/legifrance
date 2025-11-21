package fr.gouv.lf.www.consult.legi.dto;

import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

public class ArticleDTO extends SubPartDTO {

  private String num;
  private String content;
  private String nota;
  private String path;
  private List<String> pathTitle;
  private boolean comporteLiens = false;
  private boolean comporteLiensSP = false;
  private boolean isFullyModificator = false;
  private Boolean isMultipleVersions = false;
  private List<LienModificationDTO> lstLiensModif = new ArrayList<>();
  private List<LienModificationDTO> lstLiensModifPar = new ArrayList<>();
  private String infosComplementairesHtml;
  private String infosRestructurationBrancheHtml;
  private List<String> notaSectionsAafficher;

  public List<LienModificationDTO> getLstLiensModif() {
      return lstLiensModif;
  }

  public String getNum() {
      return StringUtils.stripToEmpty(num);
  }

  public void setNum(String num) {
      this.num = num;
  }

  public String getContent() {
      return content;
  }

  public void setContent(String content) {
      this.content = content;
  }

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

  public boolean isComporteLiens() {
      return comporteLiens;
  }

  public void setComporteLiens(boolean comporteLiens) {
      this.comporteLiens = comporteLiens;
  }

    public boolean isComporteLiensSP() {
        return comporteLiensSP;
    }

    public void setComporteLiensSP(boolean comporteLiensSP) {
        this.comporteLiensSP = comporteLiensSP;
    }

  public String getNota() {
      return nota;
  }

  public void setNota(String nota) {
      this.nota = nota;
  }

  public boolean isFullyModificator() {
      return isFullyModificator;
  }

  public void setFullyModificator(boolean isFullyModificator) {
      this.isFullyModificator = isFullyModificator;
  }

  public boolean isMultipleVersions() {
        return isMultipleVersions;
    }

  public void setMultipleVersions(boolean isMultipleVersions) {
        this.isMultipleVersions = isMultipleVersions;
    }

    public List<LienModificationDTO> getLstLiensModifPar() {
      return lstLiensModifPar;
  }

  public String getPath() {
    return path;
  }

  public void setPath(String path) {
    this.path = path;
  }

  public List<String> getPathTitle() {
    return pathTitle;
  }

  public void setPathTitle(List<String> pathTitle) {
    this.pathTitle = pathTitle;
  }

    private String versionLabel;

    public String getVersionLabel() {
        return versionLabel;
    }

    public void setVersionLabel(String versionLabel) {
        this.versionLabel = versionLabel;
    }

    public String getInfosComplementairesHtml() {
        return infosComplementairesHtml;
    }

    public void setInfosComplementairesHtml(String infosComplementairesHtml) {
        this.infosComplementairesHtml = infosComplementairesHtml;
    }

    public String getInfosRestructurationBrancheHtml() {
        return infosRestructurationBrancheHtml;
    }

    public void setInfosRestructurationBrancheHtml(String infosRestructurationBrancheHtml) {
        this.infosRestructurationBrancheHtml = infosRestructurationBrancheHtml;
    }

    public List<String> getNotaSectionsAafficher() { return notaSectionsAafficher; }

    public void setNotaSectionsAafficher(List<String> notaSectionsAafficher) { this.notaSectionsAafficher = notaSectionsAafficher; }

    @Override
  public boolean containsArticleWithRecursiveBrowse() {
      return false;
  }

  @Override
  public Optional<SubPartDTO> getArticlePrunedTree(String idArticle){
    if(idArticle!=null && idArticle.equals(getId())) {
      return Optional.of(this);
    }
    return Optional.empty();
  }

  @Override
  public void setNoeudCheminSommaireDownToArticle(List<SubPartDTO> parentChain, String articleId) {
    if (getId().equals(articleId)) {
      setNoeudCheminSommaire(true);
      parentChain.forEach(s -> s.setNoeudCheminSommaire(true));
    }
  }

    public boolean afficherSectionNota(Date sectionDateDebut) {
        return sectionDateDebut != null && sectionDateDebut.equals(this.getDateDebut());
    }

}
