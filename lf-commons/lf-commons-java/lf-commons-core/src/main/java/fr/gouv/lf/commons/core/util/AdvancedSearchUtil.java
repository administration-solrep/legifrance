package fr.gouv.lf.commons.core.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;

import fr.gouv.lf.commons.core.search.dto.AdvancedSearchDTO;
import fr.gouv.lf.commons.core.search.dto.SearchRulesDTO;
import fr.gouv.lf.commons.core.search.dto.SearchRulesGroupDTO;
import fr.gouv.lf.commons.core.search.enums.GroupOperator;
import fr.gouv.lf.commons.core.search.enums.RuleType;
import fr.gouv.lf.commons.core.search.enums.TargetType;

public class AdvancedSearchUtil {

  private AdvancedSearchUtil() {
  }

  private static class AdvancedSearchUtilHolder {
      private static final AdvancedSearchUtil INSTANCE = new AdvancedSearchUtil();

      private AdvancedSearchUtilHolder() {
      }
  }

  public static AdvancedSearchUtil getInstance() {
      return AdvancedSearchUtilHolder.INSTANCE;
  }

  public String computeSearchValueForAggregationFilter(String searchValue) {
      AdvancedSearchDTO dto = AdvancedSearchUtil.getInstance()
            .generateSearchDtoFromQuery(searchValue);
      if (AdvancedSearchUtil.getInstance().isAdvancedSearch(dto, searchValue)) {
        List<String> partialQueries = new ArrayList<>();
        for (SearchRulesGroupDTO group : dto.getGroup().getGroups()) {
            String partialQuery = AdvancedSearchUtil.getInstance()
                  .generateStringFromGroupDto(group);
            partialQueries.add(partialQuery);
        }
        Boolean isChildAlone = dto.getGroup().getRules() != null
              && dto.getGroup().getRules().size() == 1
              && (dto.getGroup().getGroups() == null || dto.getGroup().getGroups().isEmpty());
        for (SearchRulesDTO rule : dto.getGroup().getRules()) {
            String partialQuery = AdvancedSearchUtil.getInstance().generateStringFromRuleDto(rule,
                  isChildAlone);
            partialQueries.add(partialQuery);
        }

        return StringUtils.join(partialQueries, " ");
      }
      return searchValue;
  }

  public boolean isAdvancedSearch(AdvancedSearchDTO dto, String searchValue) {
      if (dto == null) {
        return false;
      }

      SearchRulesGroupDTO group = dto.getGroup();

      boolean hasGroups = !group.getGroups().isEmpty();
      boolean hasMultipleRules = group.getRules().size() > 1;
      boolean hasDefaultOperator = GroupOperator.AND.equals(group.getOperator());

      SearchRulesDTO uniqueRule = group.getRules().get(0);

      // @formatter:off
      // Si TOUTES les règles suivantes sont respectées, on conisdère que la recherche SIMPLE
      // - 1 seule règle
      // - la règle a une target ALL
      // - la règle a un type ALL OU EXACT
      // - il n'y a pas de groupe au niveau 1
      // - l'opérateur du groupe racine est AND

      // Si on enfreint une des règles citées ci dessus, la recherche est avancée
      if ((searchValue != null && searchValue.contains("@"))
            || hasMultipleRules
            || !TargetType.ALL.equals(uniqueRule.getRuleTarget())
            || !RuleType.ONE.equals(uniqueRule.getType())
            || hasGroups
            || !hasDefaultOperator) {
        return true;
      }
      // @formatter:on

      // On respecte toutes les règles, la recherche est simple
      return false;
  }

  public AdvancedSearchDTO generateSearchDtoFromQuery(String query) {
      AdvancedSearchDTO dto;
      if (StringUtils.isBlank(query) || !query.contains("(") || !query.contains(")")) {
        dto = generateInitSearch(query);
      } else {
        dto = decodeQuery(query);
      }
      return dto;
  }

  public boolean hasRealQuery(AdvancedSearchDTO search) {
      boolean hasRealValue = false;

      if (search.getGroup() != null) {
        for (SearchRulesDTO rule : search.getGroup().getRules()) {
            if (StringUtils.isNotBlank(rule.getTerm()) && !"*".equals(rule.getTerm())) {
              hasRealValue = true;
            }
        }
        if (!hasRealValue) {
            hasRealValue = groupHasRealQuery(search.getGroup().getGroups());
        }
      }

      return hasRealValue;

  }

  private boolean groupHasRealQuery(List<SearchRulesGroupDTO> searchGroups) {
      boolean hasRealValue = false;

      for (SearchRulesGroupDTO group : searchGroups) {

        if (!hasRealValue) {
            for (SearchRulesDTO rule : group.getRules()) {
              if (StringUtils.isNotBlank(rule.getTerm()) && !"*".equals(rule.getTerm())) {
                  hasRealValue = true;
              }
            }

            if (!hasRealValue) {
              hasRealValue = groupHasRealQuery(group.getGroups());
            }
        } else {
            // On ne continue pas si on a une valeur de recherche
            return true;
        }

      }

      return hasRealValue;

  }

  protected AdvancedSearchDTO generateInitSearch(String query) {
      AdvancedSearchDTO dto = new AdvancedSearchDTO();
      SearchRulesGroupDTO group = new SearchRulesGroupDTO();
      SearchRulesDTO rule = new SearchRulesDTO();
      if (StringUtils.isNotBlank(query)) {
        rule.setTerm(query);
      }
      rule.setType(RuleType.ONE);
      rule.setRuleTarget(TargetType.ALL);
      group.getRules().add(rule);
      dto.setGroup(group);
      return dto;
  }

  protected AdvancedSearchDTO decodeQuery(String query) {
      Map<String, SearchRulesGroupDTO> map = new HashMap<>();
      AdvancedSearchDTO dto = new AdvancedSearchDTO();
      String[] charTab = query.replaceAll(" \\|\\| ", "||").replaceAll(" && ", "&&").split("");
      int level = 0;
      int position = 0;
      Boolean startTarget = false;
      Boolean isRuleTraitment = false;
      String targetStr = "";
      SearchRulesGroupDTO groupEnCours = null;
      String rule = "";
      for (String str : charTab) {

        if (str.equals("(")) {

            if (charTab[position + 1].equals("(") || charTab[position + 1].equals("@")) {
              level++;
              SearchRulesGroupDTO group = new SearchRulesGroupDTO();
              map.put(Integer.toString(level), group);
              groupEnCours = group;
              rule = "";
            } else {
              rule += str;
            }

        } else if (str.equals(")")) {
            if (charTab[position - 1].equals(")") || charTab[position - 1].equals("]")) {
              int levelParent = level - 1;
              if (map.containsKey(Integer.toString(levelParent))) {
                  SearchRulesGroupDTO parent = map.get(Integer.toString(levelParent));
                  if (groupEnCours != null) {
                    parent.getGroups().add(groupEnCours);
                  }
                  groupEnCours = parent;
              }
              isRuleTraitment = false;
              level--;

            } else {
              rule += str;
              SearchRulesDTO myRule = generateRuleFromString(rule);
              if (groupEnCours == null) {
                  groupEnCours = new SearchRulesGroupDTO();
              }
              if (myRule != null) {
                  groupEnCours.getRules().add(myRule);
              }
              isRuleTraitment = true;
              rule = "";
            }

        } else if (str.equals("@")) {
            startTarget = true;
        } else if (str.equals("[")) {
            startTarget = false;
        } else if (str.equals("]")) {
            TargetType target = TargetType.valueOf(targetStr);
            if (isRuleTraitment) {
              groupEnCours.getRules().get(groupEnCours.getRules().size() - 1)
                    .setRuleTarget(target);
            } else {
              groupEnCours.getGroups().get(groupEnCours.getGroups().size() - 1)
                    .setGroupTarget(target);
            }
            targetStr = "";
        } else {
            if (!startTarget) {
              if (StringUtils.isNotBlank(rule)) {
                  rule += str;
              } else {
                  if (groupEnCours != null) {
                    if ("&".equals(str) && "&".equals(charTab[position - 1])) {
                        groupEnCours.setOperator(GroupOperator.AND);
                    } else if ("|".equals(str) && "|".equals(charTab[position - 1])) {
                        groupEnCours.setOperator(GroupOperator.OR);
                    }
                  }
              }
            } else {
              targetStr += str;
            }
        }
        position++;
      }

      if (groupEnCours != null) {
        setTargetDefault(groupEnCours);
        dto.setGroup(groupEnCours);
      } else {
        dto = generateInitSearch(null);
      }
      return dto;
  }

  protected SearchRulesDTO generateRuleFromString(String query) {
      SearchRulesDTO rule = new SearchRulesDTO();
      if (query.contains("&&") && !query.contains("-\"")) {

        rule.setType(RuleType.ALL);
        String[] terms = query.split("\"");
        String finalTerm = "";
        for (String str : terms) {
            if (!str.contains("(") && !str.contains(")") && !str.contains("&&")) {
              finalTerm += str + " ";
            }
        }
        rule.setTerm(finalTerm.substring(0, finalTerm.length() - 1));
      } else if (query.contains("~")) {
        rule.setType(RuleType.ALL);
        String[] terms = query.split("\"");
        rule.setTerm(terms[1]);
        String proximity = terms[2].substring(1).substring(0, terms[2].length() - 2);
        Integer intProximity = Integer.parseInt(proximity);
        if (intProximity >= 0) {
            rule.setProximity(intProximity);
        }
      } else if (query.contains("-\"")) {
        rule.setType(RuleType.EXCEPT);
        String[] terms = query.split("\"");
        String finalTerm = "";
        for (String str : terms) {
            if (!str.contains("(") && !str.contains(")") && !str.contains("&&")) {
              finalTerm += str + " ";
            }
        }
        rule.setTerm(finalTerm.substring(0, finalTerm.length() - 1));
      } else if (query.contains("\"")) {
        rule.setType(RuleType.EXACT);
        String[] terms = query.split("\"");
        rule.setTerm(terms[1]);
      } else {
        rule.setType(RuleType.ONE);
        String[] terms = query.split("\\|\\|");
        String finalTerm = "";
        for (String str : terms) {
            if (!str.contains("||")) {
              finalTerm += str.replaceAll("\\(", "").replaceAll("\\)", "").trim() + " ";
            }
        }
        rule.setTerm(finalTerm.substring(0, finalTerm.length() - 1));
      }
      return rule;
  }

  protected void setTargetDefault(SearchRulesGroupDTO groupInitial) {
      for (SearchRulesGroupDTO group : groupInitial.getGroups()) {
        if (group.getGroupTarget() == null) {
            group.setGroupTarget(TargetType.ALL);
        }
      }
      for (SearchRulesDTO rule : groupInitial.getRules()) {
        if (rule.getRuleTarget() == null) {
            rule.setRuleTarget(TargetType.ALL);
        }
      }
  }

  public String generateStringFromGroupDto(SearchRulesGroupDTO group, boolean keepTargetField) {
      StringBuilder str = new StringBuilder();
      Boolean first = true;

      if (group == null) {
        return "";
      }

      Boolean isChildAlone = group.getRules() != null && group.getRules().size() == 1
            && (group.getGroups() == null || group.getGroups().isEmpty());
      for (SearchRulesDTO child : group.getRules()) {
        if (!first) {
            if (GroupOperator.OR.equals(group.getOperator())) {
              str.append(" || ");
            } else {
              str.append(" && ");
            }
        } else {
            first = false;
        }
        str.append(generateStringFromRuleDto(child, keepTargetField, isChildAlone));
      }
      for (SearchRulesGroupDTO child : group.getGroups()) {
        if (!first) {
            if (GroupOperator.OR.equals(group.getOperator())) {
              str.append(" || ");
            } else {
              str.append(" && ");
            }
        } else {
            first = false;
        }
        str.append(generateStringFromGroupDto(child, keepTargetField));
      }

      if (StringUtils.isBlank(str.toString())) {
        return "";
      }
      if (!group.getRules().isEmpty() && group.getRules() != null
            && (group.getGroups() == null || group.getGroups().isEmpty())
            && group.getRules().size() < 2
            && TargetType.ALL.equals(group.getRules().get(0).getRuleTarget())) {
        return str.toString();
      } else {
        return "(" + str.toString() + ")";
      }

  }

  public String generateStringFromGroupDto(SearchRulesGroupDTO group) {

      return generateStringFromGroupDto(group, false);
  }

  public String generateStringFromRuleDto(SearchRulesDTO rule, boolean keepTargetField,
        boolean isChildAlone) {

      String query = "";

      if (StringUtils.isBlank(rule.getTerm())) {
        return "";
      }

      // Si on contient un guillemet alors on ne découpera pas l'intérieur
      if (rule.getTerm().contains("\"") || rule.getTerm().contains("*")) {
        query = rule.getTerm();
      } else {
        switch (rule.getType()) {
        case ALL:
            query = generateALLQuery(rule);
            break;
        case EXCEPT:
            query = generateEXCEPTQuery(rule);
            break;

        case EXACT:
            query = generateEXACTQuery(rule);
            break;

        case EXACTEXCEPT:
            query = generateEXACTEXCEPTQuery(rule);
            break;

        case ONE:
            query = generateSEARCHQuery(rule);
            break;
        default:
            break;
        }
      }
      if (StringUtils.isNotBlank(query)
            && (!isChildAlone || (rule.getRuleTarget() != TargetType.ALL))) {

        query = "(" + query + ")";
        if (rule.getRuleTarget() != null && keepTargetField) {
            query = "@" + rule.getRuleTarget().toString() + "[" + query + "]";
        }
      }

      return query;
  }

  protected String generateSEARCHQuery(SearchRulesDTO rule) {

      return rule.getTerm();
  }

  public String generateStringFromRuleDto(SearchRulesDTO rule, boolean isChildAlone) {
      return generateStringFromRuleDto(rule, false, isChildAlone);
  }

  protected String generateALLQuery(SearchRulesDTO rule) {
      StringBuilder str = new StringBuilder();
      if (rule.getProximity() != null && rule.getProximity() >= 0) {
        str.append("\"" + rule.getTerm() + "\"");
        str.append("~" + rule.getProximity());
      } else {
        String[] terms = rule.getTerm().split(" ");
        Boolean first = true;
        for (String term : terms) {
            if (!first) {
              str.append(" && ");
            } else {
              first = false;
            }
            str.append("\"" + term + "\"");
        }
      }
      return str.toString();
  }

  protected String generateEXCEPTQuery(SearchRulesDTO rule) {
      StringBuilder str = new StringBuilder();
      String[] terms = rule.getTerm().split(" ");
      Boolean first = true;
      for (String term : terms) {
        if (!first) {
            str.append(" && ");
        } else {
            first = false;
        }
        str.append("-\"" + term + "\"");
      }
      return str.toString();
  }

  protected String generateEXACTQuery(SearchRulesDTO rule) {
      StringBuilder str = new StringBuilder();
      str.append("\"" + rule.getTerm() + "\"");
      return str.toString();
  }

  protected String generateEXACTEXCEPTQuery(SearchRulesDTO rule) {
      StringBuilder str = new StringBuilder();
      str.append("-\"" + rule.getTerm() + "\"");
      return str.toString();
  }
}
