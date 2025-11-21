package fr.gouv.lf.engine.api.model.request.search;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import fr.gouv.lf.commons.impl.enums.sort.AccoSort;

public class AccoSearchRequest extends PaginatedSearchRequest {

  private static final long serialVersionUID = 4184004171079002439L;

  private List<String> themes = new ArrayList<>();
  private List<String> signataires = new ArrayList<>();
  private Date dateSignature;
  private String activitePrincipale;
  private String codeApe;
  private String codeIdcc;
  private String ville;
  private String codePostal;

  private AccoSort sort;

  public Date getDateSignature() {
      return dateSignature;
  }

  public void setDateSignature(Date dateSignature) {
      this.dateSignature = dateSignature;
  }

  public String getActivitePrincipale() {
      return activitePrincipale;
  }

  public void setActivitePrincipale(String activitePrincipale) {
      this.activitePrincipale = activitePrincipale;
  }

  public String getCodeApe() {
      return codeApe;
  }

  public void setCodeApe(String codeApe) {
      this.codeApe = codeApe;
  }

  public String getCodeIdcc() {
      return codeIdcc;
  }

  public void setCodeIdcc(String codeIdcc) {
      this.codeIdcc = codeIdcc;
  }

  public String getVille() {
      return ville;
  }

  public void setVille(String ville) {
      this.ville = ville;
  }

  public String getCodePostal() {
      return codePostal;
  }

  public void setCodePostal(String codePostal) {
      this.codePostal = codePostal;
  }

  public List<String> getThemes() {
      return themes;
  }

  public List<String> getSignataires() {
      return signataires;
  }

  @Override
  public AccoSort getSort() {
      return sort;
  }

  public void setSort(AccoSort sort) {
      this.sort = sort;
  }

  public AccoSearchRequest copy() {
      AccoSearchRequest copy = new AccoSearchRequest();

      copy.setActivitePrincipale(getActivitePrincipale());
      copy.setCodeApe(getCodeApe());
      copy.setCodeIdcc(getCodeIdcc());
      copy.setCodePostal(getCodePostal());
      copy.setDateSignature(getDateSignature());
      copy.setVille(getVille());

      copy.getSignataires().addAll(getSignataires());
      copy.getThemes().addAll(getThemes());

      copy.setPageNumber(getPageNumber());
      copy.setPageSize(getPageSize());

      copy.setSearchText(getSearchText());
      copy.setDate(getDate());

      return copy;
  }

}
