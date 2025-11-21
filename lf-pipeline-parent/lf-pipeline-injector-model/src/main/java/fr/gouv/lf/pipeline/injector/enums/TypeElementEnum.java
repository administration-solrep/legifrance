package fr.gouv.lf.pipeline.injector.enums;

/**
 * Enumération des types d'éléments
 *
 * @author bflores
 *
 */
public enum TypeElementEnum {
  CONTENEUR("CONT"),
  TEXTE("TEXT"),
  ARTICLE("ARTI"),
  SECTION_TA("SCTA"),
  JOPDF("JOPDF"),
  DOLE("DOLE"),
  BUREAUTIQUE_ACCO("BUREAUTIQUE_ACCO"),
  PDF_DEBAT("PDF_DEBAT"),
  PDF_CIRCULAIRE("PDF_CIRCULAIRE"),
  CIRCULAIRE("CIRCULAIRE"),
  ABROGATION_CIRCULAIRE("ABROGATION_CIRCULAIRE"),
  RESOURCE_XML(""),
  ANQUE_SENQUE("ANQUE_SENQUE"),
  PDF_QUESTIONS_ECRITES("PDF_QUESTIONS_ECRITES"),
  PDF_BOCC("PDF_BOCC"),
  PDF_BODMR("PDF_BODMR"),
  BOCC("BOCC"),
  BODMR("BODMR"),
  NOMENCLATURE("NOMENCLATURE"),
  LIEN_SP("SP"),
  LEGI_KALI_PDF("LEGIKALIPDF");

  private final String code;

  TypeElementEnum(String code) {
      this.code = code;
  }

  @Override
  public String toString() {
      return code;
  }
}
