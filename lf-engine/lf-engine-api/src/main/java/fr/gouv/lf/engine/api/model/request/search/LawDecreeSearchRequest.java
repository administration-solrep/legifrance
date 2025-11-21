package fr.gouv.lf.engine.api.model.request.search;

import java.util.ArrayList;
import java.util.List;

import fr.gouv.lf.commons.core.DatePeriod;

public abstract class LawDecreeSearchRequest extends PaginatedSearchRequest {

  private static final long serialVersionUID = -5169987543276790055L;

  // Commun
  private DatePeriod signatureDate;
  private DatePeriod publicationDate;
  private List<String> natures = new ArrayList<>();
  private String numArticle;
  private String numTexte;
  private String nor;

  public DatePeriod getSignatureDate() {
      return signatureDate;
  }

  public void setSignatureDate(DatePeriod signatureDate) {
      this.signatureDate = signatureDate;
  }

  public DatePeriod getPublicationDate() {
      return publicationDate;
  }

  public void setPublicationDate(DatePeriod publicationDate) {
      this.publicationDate = publicationDate;
  }

  public List<String> getNatures() {
      return natures;
  }

  public void setNatures(List<String> natures) {
      this.natures = natures;
  }

  public String getNumArticle() {
      return numArticle;
  }

  public void setNumArticle(String numArticle) {
      this.numArticle = numArticle;
  }

  public String getNumTexte() {
      return numTexte;
  }

  public void setNumTexte(String numTexte) {
      this.numTexte = numTexte;
  }

  public String getNor() {
      return nor;
  }

  public void setNor(String nor) {
      this.nor = nor;
  }

}
