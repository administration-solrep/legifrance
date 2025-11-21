package fr.gouv.lf.commons.core.enums;

/**
 * Chemin des icons
 *
 */
public enum IconPath {
    ARTICLE_2_SVG("/resources/images/article-2.svg"),
    TITLE_2_SVG("/resources/images/title-2.svg");

    private final String path;

    IconPath(String path) {
      this.path = path;
    }
    public String getPath() {
      return this.path;
    }
}
