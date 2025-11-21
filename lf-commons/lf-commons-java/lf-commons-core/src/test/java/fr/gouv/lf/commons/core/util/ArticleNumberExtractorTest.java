package fr.gouv.lf.commons.core.util;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

/**
 * Test validant la regex d'extraction de référence d'article/annexe.
 *
 * Ce test cible directement le Pattern privé ArticleNumberExtractor.ARTICLE_NUM_PATTERN
 * (accès par réflexion), puis vérifie les groupes :
 *   - group(1) = en-tête ("Article" / "Art" / "Annexe"), optionnel
 *   - group(2) = code ("LO" / "A" / "L" / "R" / "D"), optionnel
 *   - group(3) = référence capturée (ex. "1 C", "6 bis", "12 quater A bis", "VIII", "(2)", "quater-0 ZL")
 *
 * NB : on utilise matcher.find() (la regex est ancrée au début ^ mais pas à la fin),
 *      afin d'autoriser du contexte textuel après la référence.
 */
public class ArticleNumberExtractorTest {

  /** Texte de contexte réaliste réutilisé dans les tests. */
  private static final String CONTEXTE =
    " Code général des impôts, annexe III — version consolidée au 01/01/2024.";

  /** Pattern résolu une fois pour toutes via réflexion (évite le coût à chaque test). */
  private static final Pattern PATTERN = resolveArticleNumPattern();

  /**
   * Résout le Pattern privé ArticleNumberExtractor.ARTICLE_NUM_PATTERN par réflexion.
   * Échoue le test immédiatement si inaccessible.
   */
  private static Pattern resolveArticleNumPattern() {
    try {
      Field f = ArticleNumberExtractor.class.getDeclaredField("ARTICLE_NUM_PATTERN");
      f.setAccessible(true);
      Pattern p = (Pattern) f.get(null); // champ static → receiver = null
      assertNotNull("ARTICLE_NUM_PATTERN should not be null", p);
      return p;
    } catch (Exception e) {
      fail("Unable to access ArticleNumberExtractor.ARTICLE_NUM_PATTERN via reflection: " + e);
      return null; // unreachable (fail lance une AssertionError)
    }
  }

  // ---------------------------------------------------------------------------
  // Helpers
  // ---------------------------------------------------------------------------

  /**
   * Lance le matcher sur la chaîne et renvoie Optional<Matcher> si find() == true.
   */
  private static Optional<Matcher> match(String s) {
    Matcher m = PATTERN.matcher(s);
    return m.find() ? Optional.of(m) : Optional.empty();
  }

  /**
   * Vérifie qu'il n'y a aucun match pour la chaîne donnée.
   * Émet un message explicite avec le texte effectivement matché si échec.
   */
  private static void assertNoMatch(String s) {
    Optional<Matcher> om = match(s);
    assertFalse("Expected NO match, but got: " + om.map(mm -> mm.group(0)).orElse("<none>"),
      om.isPresent());
  }

  /**
   * Vérifie uniquement la référence (group(3)) retournée par la regex.
   */
  private static void assertRef(String s, String expectedRef) {
    Optional<Matcher> om = match(s);
    assertTrue("Expected a match, but got none: " + s, om.isPresent());
    assertEquals("group(3) mismatch for: " + s, expectedRef, om.get().group(3));
  }

  /**
   * Vérifie group(1)=header, group(2)=code et group(3)=ref.
   */
  private static void assertGroups(String s, String expHeader, String expCode, String expRef) {
    Optional<Matcher> om = match(s);
    assertTrue("Expected a match, but got none: " + s, om.isPresent());
    Matcher m = om.get();
    assertEquals("group(1)/header mismatch for: " + s, expHeader, m.group(1));
    assertEquals("group(2)/code mismatch for: " + s, expCode,   m.group(2));
    assertEquals("group(3)/ref mismatch for: " + s, expRef,     m.group(3));
  }

  // ---------------------------------------------------------------------------
  // Cas “nombre + …”
  // ---------------------------------------------------------------------------

  /** nombre + lettre (ex. "1 C"). */
  @Test public void number_plus_letter() {
    assertRef("Article 1 C" + CONTEXTE, "1 C");
    assertRef("Art 12 A" + CONTEXTE, "12 A");
  }

  /** nombre + mot whitelisté (ex. "6 bis"). */
  @Test public void number_plus_word() {
    assertRef("Article 6 bis" + CONTEXTE, "6 bis");
    assertRef("Article 6 BiS" + CONTEXTE, "6 BiS"); // casse ignorée
  }

  /** espace entre lettre et numéro (ex. "6 bis"). */
  @Test public void space_number() {
    assertRef("Article A 111-1 code de", "111-1");
    assertRef("Article L  111-1 code de", "111-1");
  }

  /** nombre + lettre + mot (ex. "12 C sexies"). */
  @Test public void number_plus_letter_plus_word() {
    assertRef("Article 12 C sexies" + CONTEXTE, "12 C sexies");
    assertRef("Art 3 A quater" + CONTEXTE, "3 A quater");
  }

  /** nombre + mot + lettre (ex. "12 sexies C"). */
  @Test public void number_plus_word_plus_letter() {
    assertRef("Article 12 sexies C" + CONTEXTE, "12 sexies C");
    assertRef("Article 7 ter E" + CONTEXTE, "7 ter E");
  }

  /** nombre + mot + lettre + mot (ex. "12 quater A bis"). */
  @Test public void number_plus_word_plus_letter_plus_word() {
    assertRef("Article 12 quater A bis" + CONTEXTE, "12 quater A bis");
  }

  // ---------------------------------------------------------------------------
  // Codes (groupe 2)
  // ---------------------------------------------------------------------------

  /** Code = L (g2) + numéro segmenté. */
  @Test public void code_L() {
    assertGroups("Art L 123-4" + CONTEXTE, "Art", "L", "123-4");
  }

  /** Code = R (g2) + numéro + lettre. */
  @Test public void code_R() {
    assertGroups("Article R.123-4 C" + CONTEXTE, "Article", "R", "123-4 C");
  }

  /** Code = A (g2) + nombre + mot. */
  @Test public void code_A() {
    assertGroups("Article A 5 bis" + CONTEXTE, "Article", "A", "5 bis");
  }

  /** Code = LO (g2) + nombre + mot. */
  @Test public void code_LO() {
    assertGroups("Article LO 2 sexies" + CONTEXTE, "Article", "LO", "2 sexies");
  }

  // ---------------------------------------------------------------------------
  // Romains
  // ---------------------------------------------------------------------------

  /** Romain seul (ex. "VIII"). */
  @Test public void roman_only() {
    assertRef("Annexe VIII" + CONTEXTE, "VIII");
    assertRef("Annexe, I" + CONTEXTE,   "I");
  }

  /** Romain + lettre (ex. "I C"). */
  @Test public void roman_plus_letter() {
    assertRef("Annexe I C" + CONTEXTE, "I C");
  }

  /** Romain + mot (ex. "V sexies"). */
  @Test public void roman_plus_word() {
    assertRef("Annexe V sexies" + CONTEXTE, "V sexies");
  }

  /** Romain + lettre + mot (ex. "I A bis"). */
  @Test public void roman_plus_letter_plus_word() {
    assertRef("Annexe I A bis" + CONTEXTE, "I A bis");
  }

  /** Romain + mot + lettre (ex. "VIII sexies C"). */
  @Test public void roman_plus_word_plus_letter() {
    assertRef("Annexe VIII sexies C" + CONTEXTE, "VIII sexies C");
  }

  // ---------------------------------------------------------------------------
  // Cas spéciaux étendus
  // ---------------------------------------------------------------------------

  /** Mot avec suffixe "-0 <lettres>" (ex. "quater-0 ZL"). */
  @Test public void word_dash_zero_letters() {
    assertRef("Article 46 quater-0 ZL" + CONTEXTE, "46 quater-0 ZL");
    assertRef("Article 8 bis-0 A" + CONTEXTE,      "8 bis-0 A");
  }

  /** Parenthèse chiffrée acceptée comme suffixe et standalone. */
  @Test public void paren_number() {
    assertRef("Article 4 (1)" + CONTEXTE, "4 (1)");
    assertRef("Annexe (2)" + CONTEXTE,    "(2)");
  }

  /** Mot whitelisté “HA”. */
  @Test public void whitelist_HA_as_word() {
    assertRef("Article 5 HA" + CONTEXTE, "5 HA");
  }

  // ---------------------------------------------------------------------------
  // Lettre seule & ponctuation
  // ---------------------------------------------------------------------------

  /** Lettre seule (ex. "Art G") : group(3) = "G". */
  @Test public void single_letter_only() {
    assertGroups("Art G" + CONTEXTE, "Art", null, "G");
  }

  /** Ponctuation dans l’en-tête (ex. "Art.", "Annexe,") + nombre/romain. */
  @Test public void punctuation_and_gaps() {
    assertGroups("Art. 28" + CONTEXTE,   "Art",    null, "28");
    assertGroups("Annexe, I" + CONTEXTE, "Annexe", null, "I");
  }

  // ---------------------------------------------------------------------------
  // Négatifs & bords
  // ---------------------------------------------------------------------------

  /** Suffixe non whitelisté : on garde uniquement le nombre (ex. "1 ZZZ" -> "1"). */
  @Test public void non_whitelisted_suffix_keeps_only_number() {
    assertRef("Article 1 ZZZ" + CONTEXTE, "1");
  }

  /** "1C" sans espace n'est pas accepté dans cette regex. */
  @Test public void negative_number_adjacent_letter() {
    assertNoMatch("Article 1C" + CONTEXTE);
  }

  /** Nombres segmentés (., /, -) reconnus. */
  @Test public void segmented_numbers() {
    assertRef("Article 10-2-1 quater" + CONTEXTE, "10-2-1 quater");
    assertRef("Annexe 3/4 Z" + CONTEXTE,         "3/4 Z");
    assertRef("Article 1.2 C" + CONTEXTE,         "1.2 C");
  }

  /** “Article M 12 …” : la regex capture la lettre 'M' en group(3) (pas un code valide). */
  @Test public void unknown_code_token_before_number_is_captured_as_letter() {
    assertGroups("Article M 12" + CONTEXTE, "Article", null, "M");
  }

  @Test
  public void searchNumArticleAndTitle_test() {
    // Arrange
    String value = "article L 123-45 Un autre titre";

    // Act
    Map<String, String> map = ArticleNumberExtractor.searchNumArticleAndTitle(value);

    // Assert
    assertFalse(map.isEmpty());
    assertEquals("article", map.get(ArticleNumberExtractor.KEY_ARTICLE));
    assertEquals("L", map.get(ArticleNumberExtractor.KEY_LETTRE));
    assertEquals("123-45", map.get(ArticleNumberExtractor.KEY_NUMERO));
    assertEquals("Un autre titre", map.get(ArticleNumberExtractor.KEY_TITRE).trim());
  }

  @Test
  public void searchNumArticleAndTitle_test1() {
    // Arrange
    String value = "Article Lo. 123-4";

    // Act
    Map<String, String> map = ArticleNumberExtractor.searchNumArticleAndTitle(value);

    // Assert
    assertFalse(map.isEmpty());
    assertEquals("article", map.get(ArticleNumberExtractor.KEY_ARTICLE).toLowerCase());
    assertEquals("Lo", map.get(ArticleNumberExtractor.KEY_LETTRE));
    assertEquals("123-4", map.get(ArticleNumberExtractor.KEY_NUMERO));
    assertEquals("", map.get(ArticleNumberExtractor.KEY_TITRE).trim());
  }

  @Test
  public void searchNumArticleAndTitle_test2() {
    // Arrange
    String value = "art Lo. 123-4 titre aléatoire";

    // Act
    Map<String, String> map = ArticleNumberExtractor.searchNumArticleAndTitle(value);

    // Assert
    assertFalse(map.isEmpty());
    assertEquals("art", map.get(ArticleNumberExtractor.KEY_ARTICLE).toLowerCase());
    assertEquals("Lo", map.get(ArticleNumberExtractor.KEY_LETTRE));
    assertEquals("123-4", map.get(ArticleNumberExtractor.KEY_NUMERO));
    assertEquals("titre aléatoire", map.get(ArticleNumberExtractor.KEY_TITRE).trim());
  }

  @Test
  public void searchNumArticleAndTitle_test3() {
    // Arrange
    String value = "arti L 123-4 titre aléatoire";

    // Act
    Map<String, String> map = ArticleNumberExtractor.searchNumArticleAndTitle(value);

    // Assert
    assertTrue(map.isEmpty());
  }

  @Test
  public void searchNumArticleAndTitle_test4() {
    // Arrange
    String value = "121-1 titre aléatoire";

    // Act
    Map<String, String> map = ArticleNumberExtractor.searchNumArticleAndTitle(value);

    // Assert
    assertFalse(map.isEmpty());
    assertEquals(null, map.get(ArticleNumberExtractor.KEY_ARTICLE));
    assertEquals(null, map.get(ArticleNumberExtractor.KEY_LETTRE));
    assertEquals("121-1", map.get(ArticleNumberExtractor.KEY_NUMERO));
    assertEquals("titre aléatoire", map.get(ArticleNumberExtractor.KEY_TITRE).trim());
  }

  @Test
  public void searchNumArticleAndTitle_test5() {
    // Arrange
    String value = "1 titre aléatoire";

    // Act
    Map<String, String> map = ArticleNumberExtractor.searchNumArticleAndTitle(value);

    // Assert
    assertFalse(map.isEmpty());
    assertEquals(null, map.get(ArticleNumberExtractor.KEY_ARTICLE));
    assertEquals(null, map.get(ArticleNumberExtractor.KEY_LETTRE));
    assertEquals("1", map.get(ArticleNumberExtractor.KEY_NUMERO));
    assertEquals("titre aléatoire", map.get(ArticleNumberExtractor.KEY_TITRE).trim());
  }

  @Test
  public void isValidNumeroArticle_test1() {
    // Arrange
    String value = "article L 123-45 Un autre titre";

    // Act
    Map<String, String> map = ArticleNumberExtractor.searchNumArticleAndTitle(value);

    // Assert
    assertTrue(ArticleNumberExtractor.isValidNumeroArticle(map));
  }

  @Test
  public void isValidNumeroArticle_test2() {
    // Arrange
    String value = "art L 123-45 Un autre titre";

    // Act
    Map<String, String> map = ArticleNumberExtractor.searchNumArticleAndTitle(value);

    // Assert
    assertTrue(ArticleNumberExtractor.isValidNumeroArticle(map));
  }

  @Test
  public void isValidNumeroArticle_test3() {
    // Arrange
    String value = "art L 123 Un autre titre";

    // Act
    Map<String, String> map = ArticleNumberExtractor.searchNumArticleAndTitle(value);

    // Assert
    assertTrue(ArticleNumberExtractor.isValidNumeroArticle(map));
  }

  @Test
  public void isValidNumeroArticle_test4() {
    // Arrange
    String value = "art 123 Un autre titre";

    // Act
    Map<String, String> map = ArticleNumberExtractor.searchNumArticleAndTitle(value);

    // Assert
    assertFalse(ArticleNumberExtractor.isValidNumeroArticle(map));
  }

  @Test
  public void isValidNumeroArticle_test5() {
    // Arrange
    String value = "123-23 Un autre titre";

    // Act
    Map<String, String> map = ArticleNumberExtractor.searchNumArticleAndTitle(value);

    // Assert
    assertTrue(ArticleNumberExtractor.isValidNumeroArticle(map));
  }

  @Test
  public void isValidNumeroArticle_test6() {
    // Arrange
    String value = "Annexe Loi sur la fiscalité";

    // Act
    Map<String, String> map = ArticleNumberExtractor.searchNumArticleAndTitle(value);

    // Assert
    assertFalse(ArticleNumberExtractor.isValidNumeroArticle(map));
  }

  @Test
  public void isValidNumeroArticle_test7() {
    // Arrange
    String value = "Article Loi sur la fiscalité";

    // Act
    Map<String, String> map = ArticleNumberExtractor.searchNumArticleAndTitle(value);

    // Assert
    assertFalse(ArticleNumberExtractor.isValidNumeroArticle(map));
  }

  @Test
  public void isValidNumeroArticle_test8() {
    // Arrange
    String value = "123-23-1 Un autre titre";

    // Act
    Map<String, String> map = ArticleNumberExtractor.searchNumArticleAndTitle(value);

    // Assert
    assertTrue(ArticleNumberExtractor.isValidNumeroArticle(map));
  }

}
