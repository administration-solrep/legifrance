package fr.gouv.lf.www.consult.jorf.dto;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

public class SummaryTitleDTO {

  private String label;
  private int level;
  private int order;
  private List<SummaryTitleDTO> lstSubTitles = new ArrayList<>();
  private List<TextLightDTO> lstTextes = new ArrayList<>();

  public String getLabel() {
      return label;
  }

  public void setLabel(String label) {
      this.label = label;
  }

  public int getLevel() {
      return level;
  }

  public void setLevel(int level) {
      this.level = level;
  }

  public int getOrder() {
      return order;
  }

  public void setOrder(int order) {
      this.order = order;
  }

  public List<SummaryTitleDTO> getLstSubTitles() {
      return lstSubTitles;
  }

  public List<TextLightDTO> getLstTextes() {
      return lstTextes;
  }

  public String preDefinedHtmlLabel() {
      if (StringUtils.isNotBlank(label)) {
        int hLevel = level > 0 ? level : 2;

        return "<h" + hLevel + ">" + label + "</h" + hLevel + ">";
      }
      return "";
  }

}
