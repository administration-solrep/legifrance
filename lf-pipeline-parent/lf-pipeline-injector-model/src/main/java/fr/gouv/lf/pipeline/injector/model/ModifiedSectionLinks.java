/**
 *
 */
package fr.gouv.lf.pipeline.injector.model;

import java.util.ArrayList;
import java.util.List;

import fr.gouv.lf.commons.impl.model.chrono.LienModification;

public class ModifiedSectionLinks {
  private List<StructureLienArticleXml> liensArticle = new ArrayList<>();
  private List<StructureLienSectionXml> liensSection = new ArrayList<>();
  private List<LienModification> lienModifications = new ArrayList<>();

  public List<StructureLienArticleXml> getLiensArticle() {
      return liensArticle;
  }

  public List<StructureLienSectionXml> getLiensSection() {
      return liensSection;
  }

  public List<LienModification> getLienModifications() {
      return lienModifications;
  }

}
