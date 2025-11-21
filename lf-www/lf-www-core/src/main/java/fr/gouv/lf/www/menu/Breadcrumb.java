package fr.gouv.lf.www.menu;

public class Breadcrumb {
  private String text;
  private String url;
  private boolean last;

  public Breadcrumb(String text, String url, boolean last) {
      super();
      // On retire tout ce qui pourrait-être du html
      this.text = text.replaceAll("\\<.*?>", "");
      this.url = url;
      this.last = last;
  }

  public String getText() {
      return text;
  }

  public void setText(String text) {
      this.text = text;
  }

  public String getUrl() {
      return url;
  }

  public void setUrl(String url) {
      this.url = url;
  }

  public boolean isLast() {
      return last;
  }

  public void setLast(boolean last) {
      this.last = last;
  }

  @Override
  public int hashCode() {
      final int prime = 31;
      int result = 1;
      result = prime * result + ((url == null) ? 0 : url.hashCode());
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
      Breadcrumb other = (Breadcrumb) obj;
      if (url == null) {
        if (other.url != null)
            return false;
      } else if (!url.equals(other.url))
        return false;
      return true;
  }

}
