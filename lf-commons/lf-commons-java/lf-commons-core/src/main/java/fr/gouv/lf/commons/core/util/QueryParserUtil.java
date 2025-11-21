package fr.gouv.lf.commons.core.util;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.StringJoiner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;

import fr.gouv.lf.commons.core.exceptions.BusinessException;
import fr.gouv.lf.commons.core.search.dto.AdvancedSearchDTO;
import fr.gouv.lf.commons.core.search.dto.SearchRulesDTO;
import fr.gouv.lf.commons.core.search.dto.SearchRulesGroupDTO;
import fr.gouv.lf.commons.core.search.enums.GroupOperator;
import fr.gouv.lf.commons.core.search.enums.RuleType;
import fr.gouv.lf.commons.core.search.enums.TargetType;

public class QueryParserUtil {
  private static final String SERIALIZATION_EXCEPTION = "La requête passée en paramètre n'est pas valide";
  private static final String NUM_ARTICLE_REGEX = "(^LO| LO| lo|^lo| Lo|^Lo| lO|^lO|^[aAlLrRdD]| [aAlLrRdD]|^\\?| \\?|^\\*| \\*)([\\.]?)( ?)([\\*\\?\\d]+)((-[\\*\\?\\da-zA-Z]*)*)";
  private static final Pattern numArticlePattern = Pattern.compile(NUM_ARTICLE_REGEX);

  private QueryParserUtil() {
  }

  private static class QueryParserUtilHolder {
      private static final QueryParserUtil INSTANCE = new QueryParserUtil();

      private QueryParserUtilHolder() {
      }
  }

  public static QueryParserUtil getInstance() {
      return QueryParserUtilHolder.INSTANCE;
  }

  public String generateStringFromSearchDto(AdvancedSearchDTO dto) {

      if (dto != null && dto.getGroup() != null) {
        return generateStringFromGroupDto(dto.getGroup(), dto.getGroup().getOperator());
      }

      return "";
  }

  private String generateStringFromGroupDto(SearchRulesGroupDTO group, GroupOperator curOperator) {

      String query = "{";

      // si on a un champ ciblé on le rajoute
      if (group.getGroupTarget() != null) {
        query += "@" + group.getGroupTarget().toString() + "[";

      }

      // On traite d'abord les groupes enfants et on rajoute leur requêtes grâce au joiner
      if (group.getGroups() != null && !group.getGroups().isEmpty()) {
        StringJoiner groupChildrenQuery = new StringJoiner(
              " " + curOperator.getRepresentation() + " ");
        for (SearchRulesGroupDTO groupChild : group.getGroups()) {

            groupChildrenQuery
                  .add(generateStringFromGroupDto(groupChild, groupChild.getOperator()));
        }

        query += groupChildrenQuery.toString();

      }

      // Si on a des règles on les traites et les rajoute à la requête
      if (group.getRules() != null && !group.getRules().isEmpty()) {
        StringJoiner rulesChildrenQuery = new StringJoiner(
              " " + curOperator.getRepresentation() + " ");
        for (SearchRulesDTO ruleChild : group.getRules()) {

            rulesChildrenQuery.add(generateStringFromRulesDto(ruleChild));
        }

        query += rulesChildrenQuery.toString();

      }

      // On referme le champ si il était défini
      if (group.getGroupTarget() != null) {
        query += "]";
      }

      return query + "}";
  }

  private CharSequence generateStringFromRulesDto(SearchRulesDTO rule) {
      if (rule != null && StringUtils.isNotBlank(rule.getTerm())) {
        String query = "(";

        // si on a un champ ciblé on le rajoute
        if (rule.getRuleTarget() != null) {
            query += "@" + rule.getRuleTarget().toString() + "[";

        }

        query += rule.getType().getRepresentation();

        query += String.format("\"%s\"", rule.getTerm());

        if (rule.getProximity() != null && rule.getProximity() >= 0
              && rule.getType().getProximityEnable()) {
            query += "~" + Integer.toString(rule.getProximity());
        }

        // si on a un champ ciblé on le ferme
        if (rule.getRuleTarget() != null) {
            query += "]";

        }

        return query + ")";
      }

      return "";
  }

  private String removeFirstAndLastCharElem(String strToTrim, String firstCharToRemove,
        String lastCharToRemove) {

      int beginning = strToTrim.indexOf(firstCharToRemove) + 1;
      int end = strToTrim.lastIndexOf(lastCharToRemove);

      if (end > strToTrim.length() || beginning < 0 || end < 0) {
        throw new BusinessException(SERIALIZATION_EXCEPTION);
      }

      return strToTrim.substring(beginning, end);
  }

  public AdvancedSearchDTO generateDefaultAdvancedSearch() {
      SearchRulesDTO defaultRule = new SearchRulesDTO();
      AdvancedSearchDTO defaultSearch = new AdvancedSearchDTO();

      defaultRule.setRuleTarget(TargetType.ALL);
      defaultRule.setType(RuleType.ALL);
      defaultRule.setProximity(null);

      defaultSearch.setGroup(new SearchRulesGroupDTO());
      defaultSearch.getGroup().getRules().add(defaultRule);

      return defaultSearch;
  }

  public AdvancedSearchDTO generateSearchDtoFromString(String query) {
      AdvancedSearchDTO dto = new AdvancedSearchDTO();

      // En serialization on va toujours commencer par les groupes
      if (query.startsWith("{") && query.endsWith("}") && !"{}".equals(query)) {

        // Pour le groupe initial, on sait qu'il commence et se termine par une accolade donc on
        // les retire
        String groupQuery = query;
        SearchRulesGroupDTO groupInitial = generateGroupDtoFromString(groupQuery);
        dto.setGroup(groupInitial);
      } else {
        throw new BusinessException(SERIALIZATION_EXCEPTION);
      }

      return dto;

  }

  private SearchRulesGroupDTO generateGroupDtoFromString(String query) {
      Map<String, SearchRulesGroupDTO> map = new HashMap<>();
      String queryWithoutSpace = query.replaceAll(" \\|\\| ", "||").replaceAll(" && ", "&&");
      Integer lastParenthesis = queryWithoutSpace.lastIndexOf(")");
      String[] charTab = queryWithoutSpace.split("");
      int level = 0;
      int position = 0;
      Boolean startTarget = false;
      Boolean isRuleTraitment = false;
      StringBuilder targetStr = new StringBuilder();
      SearchRulesGroupDTO groupEnCours = null;
      StringBuilder rule = new StringBuilder();

      for (String str : charTab) {

        if ("{".equals(str)) {
            level++;
            SearchRulesGroupDTO group = new SearchRulesGroupDTO();
            map.put(Integer.toString(level), group);
            groupEnCours = group;
            rule = new StringBuilder();
            isRuleTraitment = false;

        } else if ("(".equals(str)) {
            rule.append(str);
            isRuleTraitment = true;

        } else if (str.equals(")")) {

            rule.append(str);
            if (position == lastParenthesis || ("&".equals(charTab[position + 1]) && "&".equals(charTab[position + 2]))
                    || ("|".equals(charTab[position + 1]) && "|".equals(charTab[position + 2]))
                    || ("}".equals(charTab[position + 1])) || ("]".equals(charTab[position + 1]))) {
              SearchRulesDTO myRule = generateRuleDtoFromString(rule.toString());

              if (myRule != null) {
                  groupEnCours.getRules().add(myRule);
              }

              rule = new StringBuilder();
              isRuleTraitment = false;
            }
            if (groupEnCours == null) {
              groupEnCours = new SearchRulesGroupDTO();
            }

        } else if ("}".equals(str)) {
            int levelParent = level - 1;
            if (map.containsKey(Integer.toString(levelParent))) {
              SearchRulesGroupDTO parent = map.get(Integer.toString(levelParent));
              if (groupEnCours != null) {
                  parent.getGroups().add(groupEnCours);
              }
              groupEnCours = parent;

            }
            level--;

        } else {
            if (isRuleTraitment) {
              rule.append(str);
            } else {
              if ("@".equals(str)) {
                  startTarget = true;

              } else if ("[".equals(str)) {
                  startTarget = false;

              } else if ("]".equals(str)) {
                  TargetType target = TargetType.valueOf(targetStr.toString());
                  if (!isRuleTraitment) {
                    groupEnCours.setGroupTarget(target);
                  }
                  targetStr = new StringBuilder();
              } else if (startTarget) {
                  targetStr.append(str);
              } else if ("&".equals(str) && "&".equals(charTab[position - 1])) {
                  groupEnCours.setOperator(GroupOperator.AND);
              } else if ("|".equals(str) && "|".equals(charTab[position - 1])) {
                  groupEnCours.setOperator(GroupOperator.OR);
              }
            }
        }
        position++;
      }

      if (groupEnCours == null
            || (groupEnCours.getGroups().isEmpty() && groupEnCours.getRules().isEmpty())) {
        throw new BusinessException(SERIALIZATION_EXCEPTION);
      }

      return groupEnCours;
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

  private SearchRulesDTO generateRuleDtoFromString(String ruleQuery) {
      String curQuery = removeFirstAndLastCharElem(ruleQuery, "(", ")");
      SearchRulesDTO rule = new SearchRulesDTO();
      if (!curQuery.contains("\"")) {

        throw new BusinessException(SERIALIZATION_EXCEPTION);
      }

      // D'abord on vérifie qu'on n'est pas dans un ruleTarget
      if (curQuery.startsWith("@")) {

        // on récupère la valeur de target
        String strTarget = curQuery.substring(0, curQuery.indexOf('[')).replace("@", "");
        if (StringUtils.isNotBlank(strTarget)) {
            try {
              TargetType target = TargetType.valueOf(strTarget);

              rule.setRuleTarget(target);
            } catch (Exception e) {

              throw new BusinessException(SERIALIZATION_EXCEPTION);
            }

        }
        curQuery = cleanQuery(curQuery, "@" + strTarget + "\\[");
        curQuery = cleanQuery(curQuery, "\\]");

      }
      String firstChar = curQuery.substring(0, 1);
      RuleType type = null;

      for (RuleType ruleType : RuleType.values()) {
        if (ruleType.getRepresentation().equals(firstChar)) {
            type = ruleType;
        }
      }
      if (type == null) {
        throw new BusinessException(SERIALIZATION_EXCEPTION);
      }

      rule.setType(type);

      curQuery = cleanQuery(curQuery, type.getRepresentation() + "\"");

      String trailingChars = curQuery.substring(curQuery.lastIndexOf('"') + 1);
      if (trailingChars.contains("~")) {
        try {
            Integer proximity = Integer.parseInt(trailingChars.replace("~", ""));
            rule.setProximity(proximity.intValue());
        } catch (Exception e) {

            throw new BusinessException(SERIALIZATION_EXCEPTION);
        }

        curQuery = cleanQuery(curQuery, "\"" + trailingChars);
      } else {
        curQuery = curQuery.substring(0, curQuery.lastIndexOf('"'));
      }



      rule.setTerm(curQuery);

      return rule;
  }

  private String cleanQuery(String query, String strToRemove) {
      return query.replaceFirst(strToRemove, "").trim();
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

  /**
   * Methode permettant d'echapper les caracteres speciaux contenant dans une chaine.
   *
   * @param toSearch Chaine saisie par l'utilisateur.
   * @return La chaine de caracteres nettoyee.
   */
  public static String escapeSpecialCharacters(String toSearch, TargetType TargetType) {
        if(TargetType.NUM_ARTICLE.equals(TargetType)) {
          String num = getNumArticle(toSearch);
          if(num != null) {
              //Mantis 18128 : Ce traitement est fait pour éviter les effets de bords sur les numéros d'article de type bis, ter, quater etc ...
            String numSanitize = StringUtils.replaceAll(num,"(?:[\\.]?)(?: ?)", "");
            toSearch = StringUtils.replace(toSearch, num, numSanitize);
          }
        }
    final String regExSpecialChars = TargetType.NUM_AFFAIRE.equals(TargetType) ? "<([{\\^=$!|]})\\/+>"
        : "<([{\\^-=$!|]})\\/+.>";
    final String regExSpecialCharsRE = regExSpecialChars.replaceAll(".", "\\\\$0");
    final Pattern reCharsREP = Pattern.compile("[" + regExSpecialCharsRE + "]");
    Matcher m = reCharsREP.matcher(toSearch);
    return m.replaceAll("\\\\$0");
  }

  /**
   * Methode permettant de nettoyer un numero d'article avant
   * requetage dans ES.
   *
   * @param numArticleToSanitize Numero d'article (e.g L231-6).
   * @return Le numero d'article sans espace et sans point.
   */
  public static String sanitizeNumArticle(String numArticleToSanitize) {
    String sanitizedValue = numArticleToSanitize.replaceAll("\\s", "");
    return StringUtils.replace(sanitizedValue, ".", "");
  }

  /**
   * Méthode permettant de chercher un target rule dans un AdvencedSearchDTO
   * @param dto
   * @param ruleTarget
   * @return
   */
  public static boolean hasRuleTarget(AdvancedSearchDTO dto, TargetType ruleTarget) {
    if(dto != null && dto.getGroup() != null && dto.getGroup().getRules() != null) {
      SearchRulesDTO result = dto.getGroup().getRules().stream().filter(rule -> rule.getRuleTarget() == ruleTarget).findFirst().orElse(null);
      return Objects.nonNull(result);
    }
    return false;
  }

  public static String getNumArticle(String toSearch) {
      String result = null;
      Matcher matcher = numArticlePattern.matcher(toSearch);
      if(matcher.find()) {
          result = matcher.group(0);
      }
      return result;
  }
}
