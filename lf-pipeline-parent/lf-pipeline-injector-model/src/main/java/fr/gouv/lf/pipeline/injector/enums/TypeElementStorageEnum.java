package fr.gouv.lf.pipeline.injector.enums;

/**
 * Enumération des emplacements des fichiers selon le type de l'élément
 *
 * @author bflores
 *
 */
public enum TypeElementStorageEnum {
  ARTICLE("article"),
  CONTENEUR("conteneur"),
  SECTION_TA("section_ta"),
  TEXTE_STRUCT("texte/struct"),
  TEXTE_VERSION("texte/version"),
  TEXTE_JUDI("texte/juri/judi"),
  TEXTE_CONS("texte/juri/constit"),
  TEXTE_ADMIN("texte/juri/admin"),
  TEXTE_JUFI("texte/juri/jufi"),
  TEXTE_CNIL("texte/cnil"),
  TEXTE_ACCO("texte/acco"),
  TEXTE_ANSE("debats"),
  DOLE("dossiers_legislatifs"),
  CIRCULAIRE("circulaires/xml"),
  CIRCULAIRE_PDF("circulaires/pdf"),
  DESINDEX("indexation"),
  TEXTE_ANQUE_SENQUE ("parution_qr"),
  BOCC("bocc"),
  BODMR("bodmr"),
  NOMENCLATURE_JURI("nomenclature/judi/"),
  NOMENCLATURE_CETA("nomenclature/admin/"),
  LIEN_SP("sp"),
  LEGI_KALI_PDF("pdf");

  private String path;

  private TypeElementStorageEnum(String path) {
      this.path = path;
  }

  public String getPath() {
      return this.path;
  }

  @Override
  public String toString() {
      return path;
  }
}
