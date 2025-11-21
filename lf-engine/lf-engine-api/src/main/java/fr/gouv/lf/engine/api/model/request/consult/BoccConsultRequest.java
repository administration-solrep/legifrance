package fr.gouv.lf.engine.api.model.request.consult;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

public class BoccConsultRequest implements Serializable{

  private static final long serialVersionUID = 1L;

  @Schema(example = "boc_20200028_0001_p000.pdf")
  private String id;

  private boolean isForGlobalBocc;

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public boolean isForGlobalBocc() {
    return isForGlobalBocc;
  }

  public void setForGlobalBocc(boolean isForGlobalBocc) {
    this.isForGlobalBocc = isForGlobalBocc;
  }

}
