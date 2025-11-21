/**
 *
 */
package fr.gouv.lf.commons.impl.model.section;

import fr.gouv.lf.commons.core.enums.ModificationType;

/**
 *
 */
public class ModifiedSection {

  private String id;
  private String title;
  private ModificationType modificationType;

  /**
   * DO NOT USE ! Jackson purpose only.
   */
  public ModifiedSection() {
      // Jackons
  }

  public ModifiedSection(String id, String title, ModificationType modificationType) {
      this.id = id;
      this.title = title;
      this.modificationType = modificationType;
  }

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public String getTitle() {
      return title;
  }

  public void setTitle(String title) {
      this.title = title;
  }

  public ModificationType getModificationType() {
      return modificationType;
  }

  public void setModificationType(ModificationType modificationType) {
      this.modificationType = modificationType;
  }

}
