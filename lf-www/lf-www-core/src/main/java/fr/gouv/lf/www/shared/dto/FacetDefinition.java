package fr.gouv.lf.www.shared.dto;

public class FacetDefinition {
  private String name;
  private String id;
  private String valueName;
  private String type;
  private String additionalClass;

  public FacetDefinition(String name, String id, String valueName, String type) {
      this(name, id, valueName, type, "");

  }

  public FacetDefinition(String name, String id, String valueName, String type,
        String additionalClass) {
      this.name = name;
      this.id = id;
      this.type = type;
      this.valueName = valueName;
      this.additionalClass = additionalClass;

  }

  public String getName() {
      return name;
  }

  public void setName(String name) {
      this.name = name;
  }

  public String getType() {
      return type;
  }

  public void setType(String type) {
      this.type = type;
  }

  public String getAdditionalClass() {
      return additionalClass;
  }

  public void setAdditionalClass(String additionalClass) {
      this.additionalClass = additionalClass;
  }

  public String getValueName() {
      return valueName;
  }

  public void setValueName(String valueName) {
      this.valueName = valueName;
  }

  public String getId() {
      return id;
  }

}
