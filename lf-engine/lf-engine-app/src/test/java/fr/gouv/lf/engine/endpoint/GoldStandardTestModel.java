package fr.gouv.lf.engine.endpoint;

import java.util.ArrayList;
import java.util.List;

public class GoldStandardTestModel {

  private String id;
  private String searchText;
  private Integer expectedNbResult;
  private List<String> requiredTextId = new ArrayList<>();
  private List<String> forbiddenTextId = new ArrayList<>();

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public String getSearchText() {
      return searchText;
  }

  public void setSearchText(String searchText) {
      this.searchText = searchText;
  }

  public Integer getExpectedNbResult() {
      return expectedNbResult;
  }

  public void setExpectedNbResult(Integer expectedNbResult) {
      this.expectedNbResult = expectedNbResult;
  }

  public List<String> getRequiredTextId() {
      return requiredTextId;
  }

  public void setRequiredTextId(List<String> requiredTextId) {
      this.requiredTextId = requiredTextId;
  }

  public List<String> getForbiddenTextId() {
      return forbiddenTextId;
  }

  public void setForbiddenTextId(List<String> forbiddenTextId) {
      this.forbiddenTextId = forbiddenTextId;
  }

}
