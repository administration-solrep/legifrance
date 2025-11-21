package fr.gouv.lf.pipeline.injector.enums;

/**
 * Enumération des états des circulaires
 *
 * @author bflores
 *
 */
public enum CirculaireStateEnum {
  ABROGE("A"),
  VIGUEUR("V"),
  SUPPRIME("S"),
  EMBARGO("E");

  private String code;

  private CirculaireStateEnum(String code) {
      this.code = code;
  }

  /**
   * Retourne le code correspondant à l'état
   *
   * @return le code correspondant à l'état
   */
  public String getCode() {
      return this.code;
  }

  @Override
  public String toString() {
      return code;
  }
}
