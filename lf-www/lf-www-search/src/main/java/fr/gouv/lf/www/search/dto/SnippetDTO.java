package fr.gouv.lf.www.search.dto;

import java.util.Set;
import java.util.TreeSet;

import org.apache.commons.lang3.StringUtils;

import fr.gouv.lf.www.shared.dto.Base;

public class SnippetDTO {

  private String id;
  private String title;
  private String nature;
  private Set<String> values;
  private String url;
  private Base origin;
  private String type;
  private String jurisState;
  private String searchFieldName;

  public SnippetDTO() {
      this("", "", "", new TreeSet<>(), Base.UNKNOWN, "");
  }

  public SnippetDTO(String id, String title, String nature, Set<String> values, Base origin,
        String type) {
      super();
      this.id = id;
      this.title = title;
      this.nature = nature;
      this.values = values;
      this.type = type;
      this.origin = origin;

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

  public String getNature() {
      return nature;
  }

  public void setNature(String nature) {
      this.nature = nature;
  }

  public Set<String> getValues() {
      return values;
  }

  public void setValues(Set<String> values) {
      this.values = values;
  }

  public String getUrl() {

      return url;
  }

  public void setUrl(String url) {
      this.url = url;
  }

  public Base getOrigin() {
      return origin;
  }

  public void setOrigin(Base origin) {
      this.origin = origin;
  }

  public String getType() {
      return type;
  }

  public void setType(String type) {
      this.type = type;
  }

  public boolean hasUrl() {
      return StringUtils.isNotBlank(url);
  }

  public String getUrlWithHighlight(String highlightValue) {
    String defaultUrl = this.getUrl();
    String highlight = (StringUtils.isNotEmpty(highlightValue))?"?highlight="+highlightValue:"";

    if(StringUtils.isNotEmpty(this.url)) {
      if(this.getUrl().contains("/#")) defaultUrl = defaultUrl.replace("/#", highlight+"#");
      else if(this.getUrl().contains("#")) defaultUrl = defaultUrl.replace("#", highlight+"#");
      else defaultUrl = defaultUrl+ highlight;
    }
    return defaultUrl;
  }

  public String getJurisState() {
      return jurisState;
  }

  public void setJurisState(String jurisState) {
      this.jurisState = jurisState;
  }

  public String getSearchFieldName() {
      return searchFieldName;
  }

  public void setSearchFieldName(String searchFieldName) {
      this.searchFieldName = searchFieldName;
  }

}
