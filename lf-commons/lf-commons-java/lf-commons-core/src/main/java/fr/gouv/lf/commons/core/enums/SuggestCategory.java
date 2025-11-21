package fr.gouv.lf.commons.core.enums;

/**
 * Représente les différentes catégories de suggestions.
 *
 * Cette énumération est utilisée pour classifier les suggestions afin de permettre
 * un traitement ou un affichage spécifique en fonction du type de contenu suggéré.
 * Chaque catégorie est associée à une icône pour l'interface utilisateur.
 */
public enum SuggestCategory {

  ARTICLE(IconPath.ARTICLE_2_SVG.getPath()),
  SECTION(IconPath.TITLE_2_SVG.getPath()),
  TITLE(IconPath.TITLE_2_SVG.getPath()),
  DOCUMENT_DIT(IconPath.TITLE_2_SVG.getPath()),
  ACCO(IconPath.TITLE_2_SVG.getPath()),
  PDC(IconPath.TITLE_2_SVG.getPath());

  /**
   * Le chemin d'accès relatif vers l'icône représentant la catégorie.
   */
  private final String iconPath;

  /**
   * Constructeur privé pour initialiser chaque constante avec son chemin d'icône.
   *
   * @param iconPath Le chemin vers l'icône.
   */
  SuggestCategory(String iconPath) {
    this.iconPath = iconPath;
  }

  /**
   * Retourne le chemin d'accès à l'icône pour cette catégorie.
   *
   * @return Une chaîne de caractères représentant le chemin de l'icône.
   */
  public String getIconPath() {
    return iconPath;
  }
}
