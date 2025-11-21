package fr.gouv.lf.engine.api.model.request.search;

import java.util.ArrayList;
import java.util.List;

import fr.gouv.lf.commons.core.DatePeriod;
import fr.gouv.lf.commons.impl.enums.sort.JorfSort;

public class JorfSearchRequest extends PaginatedSearchRequest {

  private static final long serialVersionUID = -9207733188364416239L;

  private JorfSort sort;
  private DatePeriod signatureDate;
  private DatePeriod publicationDate;
  private List<String> natures = new ArrayList<>();
  private List<String> issuer = new ArrayList<>();
  private List<String> autority = new ArrayList<>();
  private List<String> decoration = new ArrayList<>();
  private List<String> delegation = new ArrayList<>();
  private String numArticle;
  private String numTexte;
  private String nor;
  private String ministere;

  @Override
  public JorfSort getSort() {
      return sort;
  }

  public void setSort(JorfSort sort) {
      this.sort = sort;
  }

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

  public JorfSearchRequest copy() {
      JorfSearchRequest copy = new JorfSearchRequest();

      copy.setDate(getDate());
      copy.setSearchText(getSearchText());

      copy.setSort(getSort());
      copy.setNor(getNor());
      copy.setNumArticle(getNumArticle());
      copy.setNumTexte(getNumTexte());
      copy.setMinistere(getMinistere());
      copy.setSignatureDate(getSignatureDate());
      copy.setPublicationDate(getPublicationDate());
      copy.getNatures().addAll(getNatures());
      copy.getIssuer().addAll(getIssuer());
      copy.getAutority().addAll(getAutority());
      copy.getDelegation().addAll(getDelegation());
      copy.getDecoration().addAll(getDecoration());

      return copy;
  }

  public List<String> getIssuer() {
      return issuer;
  }

  public List<String> getAutority() {
      return autority;
  }

  public List<String> getDecoration() {
      return decoration;
  }

  public List<String> getDelegation() {
      return delegation;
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

  public String getMinistere() {
      return ministere;
  }

  public void setMinistere(String ministere) {
      this.ministere = ministere;
  }

}
