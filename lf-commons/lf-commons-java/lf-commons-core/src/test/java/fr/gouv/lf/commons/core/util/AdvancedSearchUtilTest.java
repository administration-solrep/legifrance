package fr.gouv.lf.commons.core.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.commons.lang3.tuple.ImmutableTriple;
import org.apache.commons.lang3.tuple.Triple;
import org.junit.Test;

import fr.gouv.lf.commons.core.search.dto.AdvancedSearchDTO;
import fr.gouv.lf.commons.core.search.dto.SearchRulesDTO;
import fr.gouv.lf.commons.core.search.dto.SearchRulesGroupDTO;
import fr.gouv.lf.commons.core.search.enums.GroupOperator;
import fr.gouv.lf.commons.core.search.enums.RuleType;
import fr.gouv.lf.commons.core.search.enums.TargetType;

public class AdvancedSearchUtilTest {

  @Test
  public void testGenerateRuleFromStringExcept() {
      testGenerateRuleFromString("(-\"titi\" && -\"toto\")", "((-\"titi\" && -\"toto\"))", null,
            "titi toto", RuleType.EXCEPT);
  }

  @Test
  public void testGenerateRuleFromStringAll() {
      testGenerateRuleFromString("(\"titi\" && \"toto\")", "((\"titi\" && \"toto\"))", null,
            "titi toto", RuleType.ALL);
  }

  @Test
  public void testGenerateRuleFromStringOne() {
      testGenerateRuleFromString("(titi || toto)", "((titi toto))", null, "titi toto",
            RuleType.ONE);
  }

  @Test
  public void testGenerateRuleFromStringExact() {
      testGenerateRuleFromString("(\"titi toto\")", "((\"titi toto\"))", null, "titi toto",
            RuleType.EXACT);
  }

  @Test
  public void testGenerateRuleFromStringProximityTwoWord() {
      testGenerateRuleFromString("(\"titi toto\"~2)", "((\"titi toto\"~2))", 2, "titi toto",
            RuleType.ALL);
  }

  @Test
  public void testGenerateRuleFromStringProximityOneWord() {
      testGenerateRuleFromString("(\"recherche\"~2)", "((\"recherche\"~2))", 2, "recherche",
            RuleType.ALL);
  }

  @Test
  public void testGenerateRuleFromStringProximityZero() {
      testGenerateRuleFromString("(\"recherche\"~0)", "((\"recherche\"~0))", 0, "recherche",
            RuleType.ALL);
  }

  private void testGenerateRuleFromString(String searchString, String searchStringBack,
        Integer expectedProximity, String expectedTerm, RuleType expectedType) {
      SearchRulesDTO rule = AdvancedSearchUtil.getInstance().generateRuleFromString(searchString);

      assertNotNull(rule);
      assertEquals(expectedProximity, rule.getProximity());
      assertEquals(expectedTerm, rule.getTerm());
      assertEquals(expectedType, rule.getType());

      SearchRulesGroupDTO group = new SearchRulesGroupDTO();
      group.getRules().add(rule);

      String strBack = AdvancedSearchUtil.getInstance().generateStringFromGroupDto(group);
      assertEquals(searchStringBack, strBack);
  }

  @Test
  public void testGenerateInitSearchNull() {
      testGenerateInitSearch(null, GroupOperator.AND, 0, 1, null, null, RuleType.ONE);
  }

  @Test
  public void testGenerateInitSearchBlank() {
      testGenerateInitSearch("", GroupOperator.AND, 0, 1, null, null, RuleType.ONE);
  }

  @Test
  public void testGenerateInitSearchTest() {
      testGenerateInitSearch("test", GroupOperator.AND, 0, 1, null, "test", RuleType.ONE);
  }

  private void testGenerateInitSearch(String query, GroupOperator operator, int groupSize,
        int rulesSize, Integer firstProximity, String firstTerm, RuleType firstType) {
      AdvancedSearchDTO search = AdvancedSearchUtil.getInstance().generateInitSearch(query);

      assertNotNull(search);
      assertNotNull(search.getGroup());
      assertEquals(operator, search.getGroup().getOperator());
      assertNotNull(search.getGroup().getGroups());
      assertEquals(groupSize, search.getGroup().getGroups().size());
      assertNotNull(search.getGroup().getRules());
      assertEquals(rulesSize, search.getGroup().getRules().size());
      assertEquals(firstProximity, search.getGroup().getRules().get(0).getProximity());
      assertEquals(firstTerm, search.getGroup().getRules().get(0).getTerm());
      assertEquals(firstType, search.getGroup().getRules().get(0).getType());
  }

  @Test
  public void testDecodeQuery() {
      String query = "(((-\"mot\" && -\"recherche\")) || ((\"tata\") && (\"tutu\")))";
      AdvancedSearchDTO search = AdvancedSearchUtil.getInstance().decodeQuery(query);

      assertNotNull(search);
      assertNotNull(search.getGroup());
      assertEquals(GroupOperator.OR, search.getGroup().getOperator());
      assertNotNull(search.getGroup().getGroups());
      assertEquals(2, search.getGroup().getGroups().size());
      assertNotNull(search.getGroup().getRules());
      assertEquals(0, search.getGroup().getRules().size());
      assertEquals(1, search.getGroup().getGroups().get(0).getRules().size());
      assertEquals(null, search.getGroup().getGroups().get(0).getRules().get(0).getProximity());
      assertEquals("mot recherche",
            search.getGroup().getGroups().get(0).getRules().get(0).getTerm());
      assertEquals(RuleType.EXCEPT,
            search.getGroup().getGroups().get(0).getRules().get(0).getType());

      String strBack = AdvancedSearchUtil.getInstance()
            .generateStringFromGroupDto(search.getGroup());
      assertEquals(query, strBack);
  }

  @Test
  public void testDecodeQueryX() {
      Map<Integer, Triple<Integer, String, RuleType>> groupRulesTriples = new HashMap<>();
      groupRulesTriples.put(0,
            new ImmutableTriple<Integer, String, RuleType>(null, "mot recherche", RuleType.EXCEPT));
      testDecodeAllQuery(
            "(@ALL[(-\"mot\" && -\"recherche\")] || (@ALL[(\"tata\")] && @ALL[(\"tutu\")]))",
            "(@ALL[(-\"mot\" && -\"recherche\")] || (@ALL[(\"tata\")] && @ALL[(\"tutu\")]))",
            GroupOperator.OR, 1, 1, groupRulesTriples);
  }

  @Test
  public void testDecodeQueryY() {
      Map<Integer, Triple<Integer, String, RuleType>> groupRulesTriples = new HashMap<>();
      groupRulesTriples.put(1,
            new ImmutableTriple<Integer, String, RuleType>(null, "tata", RuleType.EXACT));
      testDecodeAllQuery(
            "(@ALL[(-\"mot\" && -\"recherche\")] && @ALL[(\"tata\")] && @ALL[(\"tutu\")])",
            "(@ALL[(-\"mot\" && -\"recherche\")] && @ALL[(\"tata\")] && @ALL[(\"tutu\")])",
            GroupOperator.AND, 0, 3, groupRulesTriples);
  }

  @Test
  public void testDecodeQueryZ() {
      Map<Integer, Triple<Integer, String, RuleType>> groupRulesTriples = new HashMap<>();
      groupRulesTriples.put(0,
            new ImmutableTriple<Integer, String, RuleType>(null, null, RuleType.ONE));
      testDecodeQuery("", GroupOperator.AND, 0, 1, groupRulesTriples);
  }

  // Key : group rules index / Triple : proximity - term, type
  private void testDecodeQuery(String query, GroupOperator operator, int groupGroupsSize,
        int groupRulesSize, Map<Integer, Triple<Integer, String, RuleType>> groupRulesTriples) {
      AdvancedSearchDTO search = AdvancedSearchUtil.getInstance().decodeQuery(query);

      assertNotNull(search);
      assertNotNull(search.getGroup());
      assertEquals(operator, search.getGroup().getOperator());
      assertNotNull(search.getGroup().getGroups());
      assertEquals(groupGroupsSize, search.getGroup().getGroups().size());
      assertNotNull(search.getGroup().getRules());
      assertEquals(groupRulesSize, search.getGroup().getRules().size());
      for (Entry<Integer, Triple<Integer, String, RuleType>> groupRulesEntry : groupRulesTriples
            .entrySet()) {
        Integer key = groupRulesEntry.getKey();
        Triple<Integer, String, RuleType> triple = groupRulesEntry.getValue();

        assertEquals(triple.getLeft(), search.getGroup().getRules().get(key).getProximity());
        assertEquals(triple.getMiddle(), search.getGroup().getRules().get(key).getTerm());
        assertEquals(triple.getRight(), search.getGroup().getRules().get(key).getType());
      }
      String strBack = AdvancedSearchUtil.getInstance()
            .generateStringFromGroupDto(search.getGroup(), true);
      assertEquals(query, strBack);
  }

  private void testDecodeAllQuery(String query, String expectedBackQuery, GroupOperator operator,
        int groupGroupsSize, int groupRulesSize,
        Map<Integer, Triple<Integer, String, RuleType>> groupRulesTriples) {
      AdvancedSearchDTO search = AdvancedSearchUtil.getInstance().decodeQuery(query);

      assertNotNull(search);
      assertNotNull(search.getGroup());
      assertEquals(operator, search.getGroup().getOperator());
      assertNotNull(search.getGroup().getGroups());
      assertEquals(groupGroupsSize, search.getGroup().getGroups().size());
      assertNotNull(search.getGroup().getRules());
      assertEquals(groupRulesSize, search.getGroup().getRules().size());
      for (Entry<Integer, Triple<Integer, String, RuleType>> groupRulesEntry : groupRulesTriples
            .entrySet()) {
        Integer key = groupRulesEntry.getKey();
        Triple<Integer, String, RuleType> triple = groupRulesEntry.getValue();

        assertEquals(triple.getLeft(), search.getGroup().getRules().get(key).getProximity());
        assertEquals(triple.getMiddle(), search.getGroup().getRules().get(key).getTerm());
        assertEquals(triple.getRight(), search.getGroup().getRules().get(key).getType());
      }
      String strBack = AdvancedSearchUtil.getInstance()
            .generateStringFromGroupDto(search.getGroup(), true);
      assertEquals(expectedBackQuery, strBack);
  }

  @Test
  public void testGenerateStringFromRuleDto() {
      final String termSearch = "test";
      final String expectedDefault = String.format("(\"%s\")", termSearch);
      final String expectedWithKeepTargetField = String.format("@NUM_ARTICLE[(\"%s\")]",
            termSearch);
      SearchRulesDTO searchRulesDTO = new SearchRulesDTO();
      searchRulesDTO.setType(RuleType.ALL);
      searchRulesDTO.setTerm(termSearch);
      searchRulesDTO.setRuleTarget(TargetType.NUM_ARTICLE);
      assertEquals(expectedDefault,
            AdvancedSearchUtil.getInstance().generateStringFromRuleDto(searchRulesDTO, false));
      assertEquals(expectedWithKeepTargetField, AdvancedSearchUtil.getInstance()
            .generateStringFromRuleDto(searchRulesDTO, true, false));
  }

  @Test
  public void testGenerateSearchDtoFromQueryW() {
      Map<Integer, Triple<Integer, String, RuleType>> groupRulesTriples = new HashMap<>();
      groupRulesTriples.put(1,
            new ImmutableTriple<Integer, String, RuleType>(null, "tata", RuleType.EXACT));
      testGenerateSearchDtoFromQuery("((-\"mot\" && -\"recherche\") && (\"tata\") && (\"tutu\"))",
            "(@ALL[(-\"mot\" && -\"recherche\")] && @ALL[(\"tata\")] && @ALL[(\"tutu\")])",
            GroupOperator.AND, 0, 3, groupRulesTriples);
  }

  @Test
  public void testGenerateSearchDtoFromQueryX() {
      Map<Integer, Triple<Integer, String, RuleType>> groupRulesTriples = new HashMap<>();
      groupRulesTriples.put(0,
            new ImmutableTriple<Integer, String, RuleType>(null, null, RuleType.ONE));
      testGenerateSearchDtoFromQuery("", "", GroupOperator.AND, 0, 1, groupRulesTriples);
  }

  @Test
  public void testGenerateSearchDtoFromQueryY() {
      Map<Integer, Triple<Integer, String, RuleType>> groupRulesTriples = new HashMap<>();
      groupRulesTriples.put(0,
            new ImmutableTriple<Integer, String, RuleType>(null, null, RuleType.ONE));
      testGenerateSearchDtoFromQuery(null, "", GroupOperator.AND, 0, 1, groupRulesTriples);
  }

  @Test
  public void testGenerateSearchDtoFromQueryZ() {
      Map<Integer, Triple<Integer, String, RuleType>> groupRulesTriples = new HashMap<>();
      groupRulesTriples.put(0,
            new ImmutableTriple<Integer, String, RuleType>(null, "test", RuleType.ONE));
      testGenerateSearchDtoFromQuery("test", "test", GroupOperator.AND, 0, 1, groupRulesTriples);
  }

  private void testGenerateSearchDtoFromQuery(String query, String queryBack,
        GroupOperator operator, int groupGroupsSize, int groupRulesSize,
        Map<Integer, Triple<Integer, String, RuleType>> groupRulesTriples) {
      AdvancedSearchDTO search = AdvancedSearchUtil.getInstance().generateSearchDtoFromQuery(query);

      assertNotNull(search);
      assertNotNull(search.getGroup());
      assertEquals(operator, search.getGroup().getOperator());
      assertNotNull(search.getGroup().getGroups());
      assertEquals(groupGroupsSize, search.getGroup().getGroups().size());
      assertNotNull(search.getGroup().getRules());
      assertEquals(groupRulesSize, search.getGroup().getRules().size());

      for (Entry<Integer, Triple<Integer, String, RuleType>> groupRulesEntry : groupRulesTriples
            .entrySet()) {
        Integer key = groupRulesEntry.getKey();
        Triple<Integer, String, RuleType> triple = groupRulesEntry.getValue();

        assertEquals(triple.getLeft(), search.getGroup().getRules().get(key).getProximity());
        assertEquals(triple.getMiddle(), search.getGroup().getRules().get(key).getTerm());
        assertEquals(triple.getRight(), search.getGroup().getRules().get(key).getType());
      }
      String strBack = AdvancedSearchUtil.getInstance()
            .generateStringFromGroupDto(search.getGroup(), true);
      assertEquals(queryBack, strBack);

  }

}
