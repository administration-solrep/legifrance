package fr.gouv.lf.search.preprocessed;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.junit.Test;

import fr.gouv.lf.commons.core.search.dto.CritereDTO;

public class CritereTest {

  private static final String NO_PHRASE_1 = "premier morceau";
  private static final String NO_PHRASE_2 = "deuxième morceau avec un guillemet \" invalide";
  private static final String NO_PHRASE_3 = "troisième morceau";
  private static final String PHRASE_1 = "\"premiere phrase sans slop\"";
  private static final String PHRASE_2 = "\"deuxième phrase avec slop\"~2";

  @Test
  public void noPhraseInStringTest() {
      String critereValue = NO_PHRASE_1;
      Critere critere = generateCritereWithString(critereValue);
      assertFalse("Le critere ne devrait pas contenir de phrase", critere.containsPhrases());
      assertTrue("La liste des phrases doit être vide",
            CollectionUtils.isEmpty(critere.getPhrases()));
      assertEquals("La liste des phrases concaténées doit être une chaîne vide", "",
            critere.getPhrasesAsString());
      assertEquals(
            "La chaîne sans les phrases devrait être identique à la valeur du critère d'origine",
            critereValue, critere.getValeurWithoutPhrase());
  }

  @Test
  public void noPhraseWithOneDoubleQuoteInStringTest() {
      String critereValue = NO_PHRASE_2;
      Critere critere = generateCritereWithString(critereValue);
      assertFalse("Le critere ne devrait pas contenir de phrase", critere.containsPhrases());
      assertTrue("La liste des phrases doit être vide",
            CollectionUtils.isEmpty(critere.getPhrases()));
      assertEquals("La liste des phrases concaténées doit être une chaîne vide", "",
            critere.getPhrasesAsString());
      assertEquals(
            "La chaîne sans les phrases devrait être identique à la valeur du critère d'origine",
            critereValue, critere.getValeurWithoutPhrase());
  }

  @Test
  public void onePhraseWithoutSlopInStringTest() {
      String critereValue = PHRASE_1;
      Critere critere = generateCritereWithString(critereValue);
      assertTrue("Le critere devrait contenir une phrase", critere.containsPhrases());
      assertTrue("La liste des phrases ne doit pas être vide",
            CollectionUtils.isNotEmpty(critere.getPhrases()));
      assertEquals("La liste des phrases doit contenir un élément", 1, critere.getPhrases().size());
      assertEquals(
            "La liste des phrases concaténées doit être identique à la valeur du critère d'origine ",
            critereValue, critere.getPhrasesAsString());
      assertEquals("La chaîne sans les phrases devrait être une chaîne vide", "",
            critere.getValeurWithoutPhrase());
  }

  @Test
  public void onePhraseWithSlopInStringTest() {
      String critereValue = PHRASE_2;
      Critere critere = generateCritereWithString(critereValue);
      assertTrue("Le critere devrait contenir une phrase", critere.containsPhrases());
      assertTrue("La liste des phrases ne doit pas être vide",
            CollectionUtils.isNotEmpty(critere.getPhrases()));
      assertEquals("La liste des phrases doit contenir un élément", 1, critere.getPhrases().size());
      assertEquals(
            "La liste des phrases concaténées doit être identique à la valeur du critère d'origine ",
            critereValue, critere.getPhrasesAsString());
      assertEquals("La chaîne sans les phrases devrait être une chaîne vide", "",
            critere.getValeurWithoutPhrase());
  }

  @Test
  public void onePhraseAndOneNoPhraseWithoutSlopInStringTest() {
      String critereValue = String.format("%s %s", NO_PHRASE_1, PHRASE_2);
      Critere critere = generateCritereWithString(critereValue);
      assertTrue("Le critere devrait contenir une phrase", critere.containsPhrases());
      assertTrue("La liste des phrases ne doit pas être vide",
            CollectionUtils.isNotEmpty(critere.getPhrases()));
      assertEquals("La liste des phrases doit contenir un élément", 1, critere.getPhrases().size());
      assertEquals("La liste des phrases concaténées doit contenir la phrase", PHRASE_2,
            critere.getPhrasesAsString());
      assertEquals("La chaîne sans les phrases doit contenir l'autre morceau", NO_PHRASE_1,
            critere.getValeurWithoutPhrase());
  }

  @Test
  public void oneNoPhraseAndOnePhraseWithSlopInStringTest() {
      String critereValue = String.format("%s %s", PHRASE_1, NO_PHRASE_1);
      Critere critere = generateCritereWithString(critereValue);
      assertTrue("Le critere devrait contenir une phrase", critere.containsPhrases());
      assertTrue("La liste des phrases ne doit pas être vide",
            CollectionUtils.isNotEmpty(critere.getPhrases()));
      assertEquals("La liste des phrases doit contenir un élément", 1, critere.getPhrases().size());
      assertEquals("La liste des phrases concaténées doit contenir la phrase", PHRASE_1,
            critere.getPhrasesAsString());
      assertEquals("La chaîne sans les phrases doit contenir l'autre morceau", NO_PHRASE_1,
            critere.getValeurWithoutPhrase());
  }

  @Test
  public void concatenateAllStringsPartsTest() {
      String critereValue = String.format("%s %s %s %s %s", NO_PHRASE_1, PHRASE_1, NO_PHRASE_3,
            PHRASE_2, NO_PHRASE_2);
      Critere critere = generateCritereWithString(critereValue);
      String expectedPhrasesString = String.format("%s %s", PHRASE_1, PHRASE_2);
      String expectedNoPhraseString = String.format("%s  %s  %s", NO_PHRASE_1, NO_PHRASE_3,
            NO_PHRASE_2);
      assertTrue("Le critere devrait contenir une phrase", critere.containsPhrases());
      assertTrue("La liste des phrases ne doit pas être vide",
            CollectionUtils.isNotEmpty(critere.getPhrases()));
      assertEquals("La liste des phrases doit contenir deux éléments", 2,
            critere.getPhrases().size());
      assertEquals("La liste des phrases concaténées doit contenir la phrase",
            expectedPhrasesString, critere.getPhrasesAsString());
      assertEquals("La chaîne sans les phrases doit contenir l'autre morceau",
            expectedNoPhraseString, critere.getValeurWithoutPhrase());
  }

  public Critere generateCritereWithString(String... strings) {
      CritereDTO critereDTO = new CritereDTO();
      critereDTO.setValeur(StringUtils.join(strings, ' '));
      return new Critere(critereDTO);
  }

}
