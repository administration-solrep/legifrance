package fr.gouv.lf.pipeline.injector.enums;

/**
 * Enumération des fonds juridiques
 *
 * @author bflores
 *
 */
public enum FondsEnum {
  JORF("JORF"),
  LEGI("LEGI"),
  KALI("KALI"),
  CNIL("CNIL"),
  CETA("CETA"),
  JURI("JURI"),
  JUFI("JUFI"),
  CONS("CONS"),
  ACCO("ACCO"),
  DOLE("DOLE"),
  ANSE("ANSE"),
  JOPDF("JOPDF"),
  CIRCULAIRE("CIRCULAIRE"),
  DESINDEX(""),
  ANQUE_SENQUE("ANQUE_SENQUE"),
  BOCC("BOCC"),
  BODMR("BODMR"),
  LEGIKALIPDF("LEGIKALIPDF"),
  NOMENCLATURE_JURI("NOMENCLATURE_JURI"),
  NOMENCLATURE_CETA("NOMENCLATURE_CETA"),
  LIEN_SP("SP");

  private String code;

  private FondsEnum(String code) {
      this.code = code;
  }

  public String getCode() {
      return this.code;
  }

  @Override
  public String toString() {
      return code;
  }
}
