/**
 *
 */
package fr.gouv.lf.commons.impl.model.chrono;

/**
 *
 */
public class LienModificationChrono {
  private String modificatorTextCid;
  private String modificatorTextTitle;
  private String linkType;
  private String linkOrientation;
  private String modificatorArticleNum;
  private String modificatorArticleId;

  public LienModificationChrono(String modificatorTextCid, String modificatorTextTitle, String linkType,
        String linkOrientation, String modificatorArticleNum, String modificatorArticleId) {
      this.modificatorTextCid = modificatorTextCid;
      this.modificatorTextTitle = modificatorTextTitle;
      this.linkType = linkType;
      this.linkOrientation = linkOrientation;
      this.modificatorArticleNum = modificatorArticleNum;
      this.modificatorArticleId = modificatorArticleId;
  }

  public String getModificatorTextCid() {
      return modificatorTextCid;
  }

  public String getModificatorTextTitle() {
      return modificatorTextTitle;
  }

  public String getLinkType() {
      return linkType;
  }

  public String getLinkOrientation() {
      return linkOrientation;
  }

  public String getModificatorArticleNum() {
      return modificatorArticleNum;
  }

  public String getModificatorArticleId() {
      return modificatorArticleId;
  }

}
