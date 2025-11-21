package fr.gouv.lf.pipeline.injector.model.article;

import java.util.Date;

public class ArticleConteneurXml {
  private String cid;
  private Date datePubli;
  private String etat;
  private String nature;
  private String num;
  private String numero;
  private String titre;

  public String getCid() {
      return cid;
  }

  public void setCid(String cid) {
      this.cid = cid;
  }

  public Date getDatePubli() {
      return datePubli;
  }

  public void setDatePubli(Date datePubli) {
      this.datePubli = datePubli;
  }

  public String getEtat() {
      return etat;
  }

  public void setEtat(String etat) {
      this.etat = etat;
  }

  public String getNature() {
      return nature;
  }

  public void setNature(String nature) {
      this.nature = nature;
  }

  public String getNum() {
      return num;
  }

  public void setNum(String num) {
      this.num = num;
  }

  public String getNumero() {
      return numero;
  }

  public void setNumero(String numero) {
      this.numero = numero;
  }

  public String getTitre() {
      return titre;
  }

  public void setTitre(String titre) {
      this.titre = titre;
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
      ArticleConteneurXml other = (ArticleConteneurXml) obj;
      if (cid == null) {
        if (other.cid != null)
            return false;
      } else if (!cid.equals(other.cid))
        return false;
      return true;
  }

}
