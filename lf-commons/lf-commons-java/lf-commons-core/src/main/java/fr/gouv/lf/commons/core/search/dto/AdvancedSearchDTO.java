package fr.gouv.lf.commons.core.search.dto;

import fr.gouv.lf.commons.core.util.QueryParserUtil;

public class AdvancedSearchDTO {

  private SearchRulesGroupDTO group;

  public SearchRulesGroupDTO getGroup() {
      return group;
  }

  public void setGroup(SearchRulesGroupDTO group) {
      this.group = group;
  }

  public String toStringValue() {
      return QueryParserUtil.getInstance().generateStringFromSearchDto(this);
  }

}
