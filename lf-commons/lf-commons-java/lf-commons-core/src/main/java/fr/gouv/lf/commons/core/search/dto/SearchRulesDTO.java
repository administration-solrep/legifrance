package fr.gouv.lf.commons.core.search.dto;

import fr.gouv.lf.commons.core.search.enums.RuleType;
import fr.gouv.lf.commons.core.search.enums.TargetType;
import fr.gouv.lf.commons.core.util.AdvancedSearchUtil;

public class SearchRulesDTO {

  private RuleType type = RuleType.ALL;
  private String term;
  private Integer proximity = null;
  private TargetType ruleTarget;

  public RuleType getType() {
      return type;
  }

  public void setType(RuleType type) {
      this.type = type;
  }

  public String getTerm() {
      return term;
  }

  public void setTerm(String term) {
      this.term = term;
  }

  public Integer getProximity() {
      return proximity;
  }

  public void setProximity(Integer proximity) {
      this.proximity = proximity;
  }

  public TargetType getRuleTarget() {
      return ruleTarget;
  }

  public void setRuleTarget(TargetType ruleTarget) {
      this.ruleTarget = ruleTarget;
  }

  public String stringify() {
      return AdvancedSearchUtil.getInstance().generateStringFromRuleDto(this, false, false)
            .replaceFirst("\\(", "").replaceFirst("\\)", "");
  }

}
