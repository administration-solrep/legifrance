package fr.gouv.lf.pipeline.injector.enums;

/**
 * Enumération des types d'actions des ordres
 *
 * @author bflores
 *
 */
public enum IndexOrderActionEnum {
  INSERTION_UPDATE("insertion_update"),
  DELETION("deletion"),
  DELETION_QUERY("deletion_query"),
  UNSENT("unsent");

  private String code;

  private IndexOrderActionEnum(String code) {
      this.code = code;
  }

  @Override
  public String toString() {
      return code;
  }
}
