/**
 *
 */
package fr.gouv.lf.commons.impl.model.article;

/**
 *
 */
public class ModificatorArticle {
  private String id;
  private String num;
  private String textCid;
  private String textTitle;

  /**
   * DO NOT USE ! Jackson purpose only.
   */
  public ModificatorArticle() {
      // Jackson
  }

  public ModificatorArticle(String id, String num, String textCid, String textTitle) {
      super();
      this.id = id;
      this.num = num;
      this.textCid = textCid;
      this.textTitle = textTitle;
  }

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public String getNum() {
      return num;
  }

  public void setNum(String num) {
      this.num = num;
  }

  public String getTextCid() {
      return textCid;
  }

  public void setTextCid(String textCid) {
      this.textCid = textCid;
  }

  public String getTextTitle() {
      return textTitle;
  }

  public void setTextTitle(String textTitle) {
      this.textTitle = textTitle;
  }

  @Override
  public int hashCode() {
      final int prime = 31;
      int result = 1;
      result = prime * result + ((id == null) ? 0 : id.hashCode());
      result = prime * result + ((num == null) ? 0 : num.hashCode());
      result = prime * result + ((textCid == null) ? 0 : textCid.hashCode());
      result = prime * result + ((textTitle == null) ? 0 : textTitle.hashCode());
      return result;
  }

  @Override
  public boolean equals(Object obj) {
      if (this == obj)
        return true;
      if (obj == null)
        return false;
      if (getClass() != obj.getClass())
        return false;
      ModificatorArticle other = (ModificatorArticle) obj;
      if (id == null) {
        if (other.id != null)
            return false;
      } else if (!id.equals(other.id))
        return false;
      if (num == null) {
        if (other.num != null)
            return false;
      } else if (!num.equals(other.num))
        return false;
      if (textCid == null) {
        if (other.textCid != null)
            return false;
      } else if (!textCid.equals(other.textCid))
        return false;
      if (textTitle == null) {
        if (other.textTitle != null)
            return false;
      } else if (!textTitle.equals(other.textTitle))
        return false;
      return true;
  }

}
