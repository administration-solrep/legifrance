package fr.gouv.lf.www.suggestion.dto;

import java.io.Serializable;

public class SuggestionDTO implements Serializable {

  /**
   *
   */
  private static final long serialVersionUID = 3628264336646616517L;
  private String displayLabel;
  private String inputLabel;
  private String className;
  private String icon;
  private String value;

  public SuggestionDTO() {
      super();
  }

  public String getDisplayLabel() {
      return displayLabel;
  }

  public void setDisplayLabel(String name) {
      this.displayLabel = name;
  }

  public String getIcon() {
      return icon;
  }

  public void setIcon(String icon) {
      this.icon = icon;
  }

  public String getValue() {
      return value;
  }

  public void setValue(String value) {
      this.value = value;
  }

  public String getInputLabel() {
      return inputLabel;
  }

  public void setInputLabel(String inputLabel) {
      this.inputLabel = inputLabel;
  }

  public String getClassName() {
      return className;
  }

  public void setClassName(String className) {
      this.className = className;
  }
}
