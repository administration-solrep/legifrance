package fr.gouv.lf.pipeline.injector.model.article;

import java.util.Date;

import fr.gouv.lf.pipeline.injector.model.LienXml;

public class ArticleLienCitationXml extends LienXml {

  String parentCid;
  private String numTexte;

  public String getParentCid() {
      return parentCid;
  }

  public void setParentCid(String parentId) {
      this.parentCid = parentId;
  }

  public String getNumTexte() {
      return numTexte;
  }

  public void setNumTexte(String numTexte) {
      this.numTexte = numTexte;
  }

}
