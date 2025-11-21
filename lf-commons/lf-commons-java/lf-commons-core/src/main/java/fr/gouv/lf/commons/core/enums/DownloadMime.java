package fr.gouv.lf.commons.core.enums;

import java.util.ArrayList;
import java.util.List;

import fr.gouv.lf.commons.core.EnumWithValue;

public enum DownloadMime implements EnumWithValue {

  PDF("application/pdf"),
  SIG("application/pdf"),
  DOCX("application/vnd.openxmlformats-officedocument.wordprocessingml.document"),
  DOC("application/msword"),
  ODT("application/vnd.oasis.opendocument.text");

  private String value;

  private DownloadMime(String value) {
      this.value = value;
  }

  @Override
  public String getValue() {
      return value;
  }

  @Override
  public List<String> getAllValues() {
      List<String> lstAllValues = new ArrayList<>();

      for (DownloadMime enumElem : DownloadMime.values()) {
        lstAllValues.add(enumElem.getValue());
      }

      return lstAllValues;
  }
}
