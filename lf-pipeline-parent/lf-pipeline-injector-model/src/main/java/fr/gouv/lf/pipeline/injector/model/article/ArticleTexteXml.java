package fr.gouv.lf.pipeline.injector.model.article;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import fr.gouv.lf.commons.impl.model.article.DetailContext;

public class ArticleTexteXml {

  private String cid;
  private Date datePubli;
  private Date dateTexte;
  private String nature;
  private String nor;
  private String num;
  private String numParution;
  private String originePubli;
  private List<DetailContext> titresTM = new ArrayList<>();

  private List<ArticleTitreTexteXml> titres = new ArrayList<>();

  // Spécifique KALI
  private String appliGeo;
  private List<String> codesNomenclatures = new ArrayList<>();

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

  public Date getDateTexte() {
      return dateTexte;
  }

  public void setDateTexte(Date dateTexte) {
      this.dateTexte = dateTexte;
  }

  public String getNature() {
      return nature;
  }

  public void setNature(String nature) {
      this.nature = nature;
  }

  public String getNor() {
      return nor;
  }

  public void setNor(String nor) {
      this.nor = nor;
  }

  public String getNum() {
      return num;
  }

  public void setNum(String num) {
      this.num = num;
  }

  public String getAppliGeo() {
      return appliGeo;
  }

  public void setAppliGeo(String appliGeo) {
      this.appliGeo = appliGeo;
  }

  public List<String> getCodesNomenclatures() {
      return codesNomenclatures;
  }

  public List<ArticleTitreTexteXml> getTitres() {
      return titres;
  }

  public List<DetailContext> getTitresTM() {
      return titresTM;
  }

  public void setTitresTM(List<DetailContext> titresTM) {
      this.titresTM = titresTM;
  }

  public String getNumParution() {
      return numParution;
  }

  public void setNumParution(String numParution) {
      this.numParution = numParution;
  }

  public String getOriginePubli() {
      return originePubli;
  }

  public void setOriginePubli(String originePubli) {
      this.originePubli = originePubli;
  }

}
