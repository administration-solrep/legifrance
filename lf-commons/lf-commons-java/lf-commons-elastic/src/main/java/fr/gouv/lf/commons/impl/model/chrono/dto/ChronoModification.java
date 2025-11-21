/**
 *
 */
package fr.gouv.lf.commons.impl.model.chrono.dto;

import java.util.ArrayList;
import java.util.List;

import fr.gouv.lf.commons.impl.model.article.ModificatorArticle;
import fr.gouv.lf.commons.impl.model.article.ModifiedArticle;
import fr.gouv.lf.commons.impl.model.section.ModifiedSection;

/**
 *
 */
public class ChronoModification {
  private ModificatorArticle modificatorArticle;
  private List<ModifiedArticle> modifiedArticles = new ArrayList<>();
  private List<ModifiedSection> modifiedSections = new ArrayList<>();

  public ModificatorArticle getModificatorArticle() {
      return modificatorArticle;
  }

  public void setModificatorArticle(ModificatorArticle modificatorArticle) {
      this.modificatorArticle = modificatorArticle;
  }

  public List<ModifiedArticle> getModifiedArticles() {
      return modifiedArticles;
  }

  public void setModifiedArticles(List<ModifiedArticle> modifiedArticles) {
      this.modifiedArticles = modifiedArticles;
  }

  public List<ModifiedSection> getModifiedSections() {
      return modifiedSections;
  }

  public void setModifiedSections(List<ModifiedSection> modifiedSections) {
      this.modifiedSections = modifiedSections;
  }

}
