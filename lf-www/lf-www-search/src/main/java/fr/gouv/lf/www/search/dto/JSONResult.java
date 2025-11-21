package fr.gouv.lf.www.search.dto;

import java.io.Serializable;

import fr.gouv.lf.www.form.SearchForm;

public class JSONResult implements Serializable {
  /**
   *
   */
  private static final long serialVersionUID = 1L;
  private String content;
  private SearchForm formData;
  private Long nbResult;

  public String getContent() {
      return content;
  }

  public void setContent(String content) {
      this.content = content;
  }

  public SearchForm getFormData() {
      return formData;
  }

  public void setFormData(SearchForm formData) {
      this.formData = formData;
  }

  public Long getNbResult() {
      return nbResult;
  }

  public void setNbResult(Long nbResult) {
      this.nbResult = nbResult;
  }

}
