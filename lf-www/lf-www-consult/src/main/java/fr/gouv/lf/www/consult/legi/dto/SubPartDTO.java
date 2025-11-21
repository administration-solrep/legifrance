/**
 *
 */
package fr.gouv.lf.www.consult.legi.dto;

import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 *
 */
public abstract class SubPartDTO   {


  protected String id;
  protected String cid;
  private int level;
  protected boolean noeudCheminSommaire = false;
  protected boolean currentlySelected = false;
  private String jurisState;
  private boolean abrogated;
  private Date dateDebut;
  private Date dateFin;
  private String hrefLink;
  private String idSectionParent;

  public SubPartDTO() {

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

  public abstract boolean isArticle();

  public abstract boolean isSection();

  public abstract boolean containsArticle();

  public abstract boolean containsSection();

  public abstract boolean containsArticleWithRecursiveBrowse();

  public abstract Optional<SubPartDTO> getArticlePrunedTree(String idArticle);

  public abstract void setNoeudCheminSommaireDownToArticle(List<SubPartDTO> parentChain, String articleId);

  public int getLevel() {
      return level;
  }

  public void setLevel(int level) {
      this.level = level;
  }

  public boolean isNoeudCheminSommaire() {
      return noeudCheminSommaire;
  }

  public void setNoeudCheminSommaire(boolean noeudCheminSommaire) {
      this.noeudCheminSommaire = noeudCheminSommaire;
  }

  public boolean isCurrentlySelected() {
      return currentlySelected;
  }

  public void setCurrentlySelected(boolean currentlySelected) {
      this.currentlySelected = currentlySelected;
  }

  public String getJurisState() {
      return jurisState;
  }

  public void setJurisState(String jurisState) {
      this.jurisState = jurisState;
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

  public boolean isAbrogated() {
    return this.abrogated;
  }

  public void setAbrogated(boolean abrogated) {
    this.abrogated = abrogated;
  }

  public boolean isAbrogatedOnDate(Date date) {
    return this.getDateDebut() != null && this.getDateFin() != null &&
      date.after(this.getDateDebut()) && date.after(this.getDateFin());
  }

  public String getIdSectionParent() {
      return idSectionParent;
  }

  public void setIdSectionParent(String idSectionParent) {
      this.idSectionParent = idSectionParent;
  }

  @Override
  public int hashCode() {
      final int prime = 31;
      int result = 1;
      result = prime * result + ((cid == null) ? 0 : cid.hashCode());
      return result;
  }

  @Override
  public boolean equals(Object obj) {
      if (this == obj)
        return true;
      if (obj == null)
        return false;
      if (getClass() != obj.getClass())
        return false;
      SubPartDTO other = (SubPartDTO) obj;
      if (cid == null) {
        if (other.cid != null)
            return false;
      } else if (!cid.equals(other.cid))
        return false;
      return true;
  }

public String getHrefLink() {
  return hrefLink;
}

public void setHrefLink(String hrefLink) {
  this.hrefLink = hrefLink;
}
}
