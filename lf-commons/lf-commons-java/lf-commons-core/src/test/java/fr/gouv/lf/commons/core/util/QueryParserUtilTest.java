package fr.gouv.lf.commons.core.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;

import java.util.HashMap;
import java.util.Map;

import org.junit.Test;

import fr.gouv.lf.commons.core.exceptions.BusinessException;
import fr.gouv.lf.commons.core.search.dto.AdvancedSearchDTO;
import fr.gouv.lf.commons.core.search.dto.SearchRulesDTO;
import fr.gouv.lf.commons.core.search.dto.SearchRulesGroupDTO;
import fr.gouv.lf.commons.core.search.enums.GroupOperator;
import fr.gouv.lf.commons.core.search.enums.RuleType;
import fr.gouv.lf.commons.core.search.enums.TargetType;

public class QueryParserUtilTest {

  @Test
  public void testDeserializationError() {
      try {
        QueryParserUtil.getInstance().generateSearchDtoFromString("");
        fail("On devrait avoir une businessException de lancée");
      } catch (BusinessException e) {
        // Rien à faire
      }

      try {
        QueryParserUtil.getInstance().generateSearchDtoFromString("{}");
        fail("On devrait avoir une businessException de lancée");
      } catch (BusinessException e) {
        // Rien à faire
      }

      try {
        QueryParserUtil.getInstance().generateSearchDtoFromString("(@ALL[e\"test\"])");
        fail("On devrait avoir une businessException de lancée");
      } catch (BusinessException e) {
        // Rien à faire
      }

      try {
        QueryParserUtil.getInstance().generateSearchDtoFromString("{@ALL[e\"test\"]}");
        fail("On devrait avoir une businessException de lancée");
      } catch (BusinessException e) {
        // Rien à faire
      }

      try {
        QueryParserUtil.getInstance().generateSearchDtoFromString("(@POUET[e\"test\"])");
        fail("On devrait avoir une businessException de lancée");
      } catch (BusinessException e) {
        // Rien à faire
      }
  }

  @Test
  public void testSerializationAgainstDeserialization() {
      AdvancedSearchDTO dto = QueryParserUtil.getInstance().generateSearchDtoFromString(
            "{{@ALL[(e\"test\") && (s\"titi\")]} || {@TITLE[(e\"test\") && (s\"titi\")]}}");
      String finalQuery = QueryParserUtil.getInstance().generateStringFromSearchDto(dto);

      assertEquals(
            "On doit pouvoir revenir en version initiale après sérialization puis désérialization",
            "{{@ALL[(e\"test\") && (s\"titi\")]} || {@TITLE[(e\"test\") && (s\"titi\")]}}",
            finalQuery);

      AdvancedSearchDTO dto2 = QueryParserUtil.getInstance()
            .generateSearchDtoFromString("{(@TITLE[t\"\"composition du gouvernement\"\"])}");
      String finalQuery2 = QueryParserUtil.getInstance().generateStringFromSearchDto(dto2);

      assertEquals(
            "On doit pouvoir revenir en version initiale après sérialization puis désérialization",
            "{(@TITLE[t\"\"composition du gouvernement\"\"])}", finalQuery2);
  }

  @Test
  public void testSerialization() {
      AdvancedSearchDTO dto = new AdvancedSearchDTO();
      SearchRulesGroupDTO groupe0 = new SearchRulesGroupDTO();
      SearchRulesGroupDTO groupe1 = new SearchRulesGroupDTO();
      SearchRulesGroupDTO groupe2 = new SearchRulesGroupDTO();
      SearchRulesDTO rule1 = new SearchRulesDTO();
      SearchRulesDTO rule2 = new SearchRulesDTO();

      rule1.setType(RuleType.EXACT);
      rule1.setTerm("test");

      rule2.setType(RuleType.EXCEPT);
      rule2.setTerm("titi");

      groupe1.setGroupTarget(TargetType.ALL);
      groupe1.getRules().add(rule1);
      groupe1.getRules().add(rule2);

      groupe2.setGroupTarget(TargetType.TITLE);
      groupe2.getRules().add(rule1);
      groupe2.getRules().add(rule2);

      groupe0.setOperator(GroupOperator.OR);
      groupe0.getGroups().add(groupe1);
      groupe0.getGroups().add(groupe2);

      dto.setGroup(groupe0);

      String expectedQuery = "{{@ALL[(e\"test\") && (s\"titi\")]} || {@TITLE[(e\"test\") && (s\"titi\")]}}";

      assertEquals(expectedQuery, QueryParserUtil.getInstance().generateStringFromSearchDto(dto));
  }

  @Test
  public void testDeserialization() {
      String query1rule = "{(@ALL[t\"archi & cie\"~1])}";
      String query2rules0group = "{(@TITLE[t\"composition du gouvernement\"]) || (@ARTICLE[e\"Hulot\"])}";
      String query1rules1group = "{(@TITLE[t\"composition du gouvernement\"]) && {@ARTICLE[(t\"Nicolas Hulot\") || (t\"Edouard Philippe\")]}}";

      AdvancedSearchDTO search1 = QueryParserUtil.getInstance()
            .generateSearchDtoFromString(query1rule);
      AdvancedSearchDTO search2 = QueryParserUtil.getInstance()
            .generateSearchDtoFromString(query2rules0group);
      AdvancedSearchDTO search3 = QueryParserUtil.getInstance()
            .generateSearchDtoFromString(query1rules1group);

      checkSearchDtoValidity(search1, 1, 0);
      checkRule(search1.getGroup().getRules().get(0), "archi & cie", TargetType.ALL, 1,
            RuleType.ALL);
      assertEquals(GroupOperator.AND, search1.getGroup().getOperator());

      checkSearchDtoValidity(search2, 2, 0);
      checkRule(search2.getGroup().getRules().get(0), "composition du gouvernement",
            TargetType.TITLE, null, RuleType.ALL);
      checkRule(search2.getGroup().getRules().get(1), "Hulot", TargetType.ARTICLE, null,
            RuleType.EXACT);
      assertEquals(GroupOperator.OR, search2.getGroup().getOperator());

      checkSearchDtoValidity(search3, 1, 1);
      checkRule(search3.getGroup().getRules().get(0), "composition du gouvernement",
            TargetType.TITLE, null, RuleType.ALL);
      assertEquals(GroupOperator.AND, search3.getGroup().getOperator());
      assertEquals(GroupOperator.OR, search3.getGroup().getGroups().get(0).getOperator());

  }

  @Test
  public void testEscapeSpecialCharacters() {
    Map<String, String> m = new HashMap<>();
    m.put("test test !", "test test \\!");
    m.put("07/00004", "07\\/00004");
    m.forEach((k,v) -> assertsForEscaping(k, v, TargetType.NUM_AFFAIRE));
      /*assertsForEscaping("L .231-6", "L231\\-6", TargetType.NUM_ARTICLE);*/
  }

  @Test
  public void testSanitizeNumArticle() {
    String result = QueryParserUtil.sanitizeNumArticle("L .231-6");
    assertEquals("L231-6", result);
  }

  private void assertsForEscaping(String toTest, String expected, TargetType targetType) {
    String escapedToSearch = QueryParserUtil.escapeSpecialCharacters(toTest, targetType);
    assertNotNull(escapedToSearch);
    assertEquals(expected, escapedToSearch);
  }

  private void checkSearchDtoValidity(AdvancedSearchDTO search, int nbRules, int nbGroups) {
      assertNotNull(search);
      assertNotNull(search.getGroup());
      assertNotNull(search.getGroup().getOperator());

      assertNotNull(search.getGroup().getGroups());
      assertEquals(nbGroups, search.getGroup().getGroups().size());

      assertNotNull(search.getGroup().getRules());
      assertEquals(nbRules, search.getGroup().getRules().size());
  }

  private void checkRule(SearchRulesDTO actualRule, String expectedTerm, TargetType expectedTarget,
        Integer expectedProximity, RuleType expectedType) {
      assertNotNull(actualRule);
      assertEquals(expectedTerm, actualRule.getTerm());
      assertEquals(expectedTarget, actualRule.getRuleTarget());
      assertEquals(expectedType, actualRule.getType());
      assertEquals(expectedProximity, actualRule.getProximity());
  }

  @Test
  public void testHasRuleTarget() {
    AdvancedSearchDTO dto = new AdvancedSearchDTO();
    SearchRulesGroupDTO groupe = new SearchRulesGroupDTO();
    SearchRulesDTO rule = new SearchRulesDTO();

    rule.setRuleTarget(TargetType.TITLE);
    groupe.getRules().add(rule);
    dto.setGroup(groupe);

    assertEquals(true, QueryParserUtil.hasRuleTarget(dto, TargetType.TITLE));
    assertEquals(false, QueryParserUtil.hasRuleTarget(dto, TargetType.ALL));
  }
}
