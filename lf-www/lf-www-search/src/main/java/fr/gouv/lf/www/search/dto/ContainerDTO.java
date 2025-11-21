package fr.gouv.lf.www.search.dto;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

import fr.gouv.lf.www.shared.dto.Base;

public class ContainerDTO {

  private String title;
  private String id;
  private Base origin;
  private String nature;
  private String url;
  private List<SnippetDTO> snippet = new ArrayList<>();

  public List<SnippetDTO> getSnippet() {
      return snippet;
  }

  public void setSnippet(List<SnippetDTO> snippet) {
      this.snippet = snippet;
  }

  public String getTitle() {
      return title;
  }

  public void setTitle(String title) {
      this.title = title;
  }

  public String getId() {
      if (id != null && id.contains("_")) {
        return id.substring(0, id.indexOf('_'));
      } else {
        return id;
      }
  }

  public void setId(String id) {
      String idClean = id;
      if (idClean != null && idClean.contains("_")) {
        idClean = idClean.substring(0, idClean.indexOf('_'));
      }
      this.id = idClean;
  }

  public Base getOrigin() {
      return origin;
  }

  public void setOrigin(Base origin) {
      this.origin = origin;
  }

  public String getNature() {
      return nature;
  }

  public void setNature(String nature) {
      this.nature = nature;
  }

  public String getUrl() {
      return url;
  }

  public void setUrl(String url) {
      this.url = url;
  }

  public String getUrlWithHighlight(String highlightValue) {
    String defaultUrl = this.getUrl();
    String highlight = (StringUtils.isNotEmpty(highlightValue))?"?highlight="+highlightValue:"";

    if(StringUtils.isNotEmpty(this.url)) {
      if(this.getUrl().contains("/#")) defaultUrl = defaultUrl.replace("/#", highlight+"#");
      else if(this.getUrl().contains("#")) defaultUrl = defaultUrl.replace("#", highlight+"#");
      else defaultUrl = defaultUrl + highlight;
    }
    return defaultUrl;
  }

  @Override
  public int hashCode() {
      final int prime = 31;
      int result = 1;
      result = prime * result + ((id == null) ? 0 : id.hashCode());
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
      ContainerDTO other = (ContainerDTO) obj;
      if (id == null) {
        if (other.id != null)
            return false;
      } else if (!id.equals(other.id))
        return false;
      return true;
  }

  public boolean hasUrl() {
      return StringUtils.isNotBlank(url);
  }

}
