package fr.gouv.lf.commons.core.enums;

import javax.xml.XMLConstants;

public enum DocumentBuilderSecureFeature {
  DOCTYPE("http://apache.org/xml/features/disallow-doctype-decl"),
  EXT_GEN_ENTITIE("http://xml.org/sax/features/external-general-entities"),
  EXT_PARAM_ENTITIE("http://xml.org/sax/features/external-parameter-entities"),
  EXT_DTD("http://apache.org/xml/features/nonvalidating/load-external-dtd"),
  DTD_GRAMMAR("http://apache.org/xml/features/nonvalidating/load-dtd-grammar"),
  NAMESPACES("http://xml.org/sax/features/namespaces"),
  VALIDATION("http://xml.org/sax/features/validation"),
  SECURE_PROCESSING(XMLConstants.FEATURE_SECURE_PROCESSING);

  private String value;

  private DocumentBuilderSecureFeature(String value) {
      this.value = value;
  }

  public String getValue() {
      return value;
  }


}
