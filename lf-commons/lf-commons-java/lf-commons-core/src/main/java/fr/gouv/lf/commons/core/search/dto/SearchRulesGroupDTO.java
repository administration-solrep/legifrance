package fr.gouv.lf.commons.core.search.dto;

import java.util.ArrayList;
import java.util.List;

import fr.gouv.lf.commons.core.search.enums.GroupOperator;
import fr.gouv.lf.commons.core.search.enums.TargetType;

public class SearchRulesGroupDTO {

  private GroupOperator operator = GroupOperator.AND;
  private List<SearchRulesDTO> rules = new ArrayList<>();
  private List<SearchRulesGroupDTO> groups = new ArrayList<>();
  private TargetType groupTarget;

  public List<SearchRulesDTO> getRules() {
      return rules;
  }

  public void setRules(List<SearchRulesDTO> rules) {
      this.rules = rules;
  }

  public List<SearchRulesGroupDTO> getGroups() {
      return groups;
  }

  public void setGroups(List<SearchRulesGroupDTO> groups) {
      this.groups = groups;
  }

  public GroupOperator getOperator() {
      return operator;
  }

  public void setOperator(GroupOperator operator) {
      this.operator = operator;
  }

  public TargetType getGroupTarget() {
      return groupTarget;
  }

  public void setGroupTarget(TargetType groupTarget) {
      this.groupTarget = groupTarget;
  }

}
