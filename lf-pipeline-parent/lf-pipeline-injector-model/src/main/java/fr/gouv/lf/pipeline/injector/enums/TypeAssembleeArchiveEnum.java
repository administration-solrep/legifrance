package fr.gouv.lf.pipeline.injector.enums;

/**
 * Enumération des types d'assemblées et de leur correspondance en tant qu'archive (pdf)
 *
 * @author bflores
 *
 */
public enum TypeAssembleeArchiveEnum {
  AN("AN", "AN"),
  AN_BIS("AN", "AN_BIS"),
  CG("CG", "CG"),
  SN("SEN", "SN");

  private String prefix;
  private String prefixStockage;

  private TypeAssembleeArchiveEnum(String prefix, String prefixStockage) {
      this.prefix = prefix;
      this.prefixStockage = prefixStockage;
  }

  /**
   * Retourne la valeur de l'énumération correspondant aux paramètres donnés
   *
   * @param prefix
   *           préfix
   * @param prefixStockage
   *           préfix stockage
   * @return la valeur de l'énumération, si déterminée
   */
  public TypeAssembleeArchiveEnum typeAssemblee(String prefix, String prefixStockage) {
      switch (prefix) {
      case "AN":
        if (TypeAssembleeArchiveEnum.AN_BIS.prefixStockage.equals(prefixStockage)) {
            return TypeAssembleeArchiveEnum.AN_BIS;
        } else {
            return TypeAssembleeArchiveEnum.AN;
        }
      case "SEN":
        return TypeAssembleeArchiveEnum.SN;
      case "CG":
        return TypeAssembleeArchiveEnum.CG;
      default:
        throw new IllegalArgumentException();
      }
  }

  /**
   * Get the prefix
   *
   * @return the prefix
   */
  public String getPrefix() {
      return this.prefix;
  }

  /**
   * Get the prefixStockage
   *
   * @return the prefixStockage
   */
  public String getPrefixStockage() {
      return this.prefixStockage;
  }

  @Override
  public String toString() {
      return prefix;
  }
}
