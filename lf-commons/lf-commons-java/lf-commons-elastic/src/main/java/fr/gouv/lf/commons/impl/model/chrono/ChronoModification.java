/**
 *
 */
package fr.gouv.lf.commons.impl.model.chrono;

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

  public List<ModifiedArticle> getModifiedArticles() {
      return modifiedArticles;
  }

  public List<ModifiedSection> getModifiedSections() {
      return modifiedSections;
  }

}
