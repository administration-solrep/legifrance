package fr.gouv.lf.commons.core.util;

import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ArticleNumberExtractor {
  private ArticleNumberExtractor() {
  }

  // ── 1) Tokens
  private static final String HEADER_TOKEN     = "(Article|Art|Annexe)?";
  private static final String LEGAL_CODE_TOKEN = "(LO|A|L|R|D)?";

  // ── 2) Séparateurs
  private static final String FLEX_GAP = "\\s*[-\\*\\.,]*\\s*";  // tolérance entre tokens ("Art.", "Annexe,")
  private static final String REQ_SPACE = "\\s+";

  // ── 3) Primitives
  private static final String SINGLE_LETTER      = "[A-Za-z]";
  private static final String ONE_OR_TWO_LETTERS = "[A-Za-z]{1,2}";

  // ── 4) Noyaux de référence
  private static final String NUMBER_CORE = "\\d+(?:[./-]\\d+)*";
  private static final String ROMAN_CORE  = "[IVXLCDM]+";
  private static final String PAREN_NUMBER = "\\(\\d+\\)";

  // ── 5) Whitelist & token suffixe
  private static final String SUFFIX_WORD_WHITELIST =
    "(?:terdecies|undecies|quatervicies|septvicies|sexvicies|novovicies|"
      +   "quinquies|sexies|septies|quater|ter|bis|HA)";

  // mot suffixe, avec option "-0 <lettres>"
  private static final String SUFFIX_WORD_TOKEN =
    "(?:" + SUFFIX_WORD_WHITELIST + ")(?:-0" + REQ_SPACE + ONE_OR_TWO_LETTERS + ")?";

  // ── 6) Variantes de suffixes (ordre: du plus spécifique au plus simple)
  private static final String SUFFIX_VARIANTS_EXT =
    "(?:"
      +    SUFFIX_WORD_TOKEN + REQ_SPACE + SINGLE_LETTER + REQ_SPACE + SUFFIX_WORD_TOKEN
      +  "|" + SINGLE_LETTER + REQ_SPACE + SUFFIX_WORD_TOKEN
      +  "|" + SUFFIX_WORD_TOKEN + REQ_SPACE + SINGLE_LETTER
      +  "|" + SUFFIX_WORD_TOKEN
      +  "|" + PAREN_NUMBER
      +  "|" + SINGLE_LETTER
      + ")";

  // ── 7) Garde & assemblage suffixe
  private static final String SUFFIX_AFTER_REF_EXTENDED = REQ_SPACE + SUFFIX_VARIANTS_EXT;
  private static final String END_GUARD = "(?=\\W|$)";

  // ── 8) Références (nombre/romain + suffixe optionnel)
  private static final String NUMBER_WITH_OPTIONAL_SUFFIX =
    NUMBER_CORE + "(?:" + SUFFIX_AFTER_REF_EXTENDED + ")?" + END_GUARD;

  private static final String ROMAN_WITH_OPTIONAL_SUFFIX =
    ROMAN_CORE + "(?:" + SUFFIX_AFTER_REF_EXTENDED + ")?" + END_GUARD;

  // ── 9) Groupe référence + regex finale
  private static final String ARTICLE_REF_GROUP =
    "("
      +   NUMBER_WITH_OPTIONAL_SUFFIX
      +   "|" + ROMAN_WITH_OPTIONAL_SUFFIX
      +   "|" + PAREN_NUMBER + END_GUARD
      +   "|" + SINGLE_LETTER + END_GUARD
      + ")";
  private static final Pattern TITRE_ARTICLE = Pattern.compile("(.*)");
  private static final String FULL_REGEX =
    "^" + HEADER_TOKEN + FLEX_GAP + "(?:" + LEGAL_CODE_TOKEN + FLEX_GAP + ")?" + ARTICLE_REF_GROUP + TITRE_ARTICLE;

  private static final Pattern ARTICLE_NUM_PATTERN = Pattern.compile(
    FULL_REGEX, Pattern.CASE_INSENSITIVE);

  private static final Pattern NUMBER_PATTERN = Pattern.compile("\\d+");
  public static final String KEY_ARTICLE = "article";
  public static final String KEY_LETTRE = "lettre";
  public static final String KEY_NUMERO = "numero";
  public static final String KEY_TITRE = "titre";

  // On ne prend pas en compte les "/" qui sont utilisés par les annexes.
  private static final Pattern ARTICLE_NUM_PATTERN_WITH_HYPHEN = Pattern.compile("^\\d+(?:[.-]\\d+)*$");

  public static Map<String, String> searchNumArticleAndTitle(String searchText) {
    Map<String, String> searchTexteDecoupe = new HashMap<>();
    Matcher matcher = applyRegex(searchText);
    if (matcher != null) {
      searchTexteDecoupe.put(KEY_ARTICLE, StringUtils.isNotBlank(matcher.group(1)) ? matcher.group(1).trim().toLowerCase() : null);
      searchTexteDecoupe.put(KEY_LETTRE, StringUtils.isNotBlank(matcher.group(2)) ? matcher.group(2).trim().toLowerCase() : null);
      searchTexteDecoupe.put(KEY_NUMERO, StringUtils.isNotBlank(matcher.group(3)) ? matcher.group(3).trim().toLowerCase() : null);
      searchTexteDecoupe.put(KEY_TITRE, StringUtils.isNotBlank(matcher.group(4)) ? matcher.group(4).trim().toLowerCase() : null);
    }
    return searchTexteDecoupe;
  }

  public static boolean isValidNumeroArticle(Map<String, String> mapArticle) {
    if (mapArticle != null && !mapArticle.isEmpty()) {
      String numArticle = mapArticle.get(KEY_NUMERO);
      String articleName = mapArticle.get(KEY_ARTICLE);
      String lettreArticle = mapArticle.get(KEY_LETTRE);
      Matcher matcherWithHyphen = ARTICLE_NUM_PATTERN_WITH_HYPHEN.matcher(numArticle);
      boolean isWithHyphen = matcherWithHyphen.find();
      // retourne true : article L 111, Article 1, Lo 1, 111-1
      // retourne false : 111, annexe 1, art 11
      if (StringUtils.isNotBlank(articleName) && "article".equals(articleName.toLowerCase().trim())
              || StringUtils.isNotBlank(lettreArticle)) {
        return true;
      }
      if (isWithHyphen) {
        return true;
      }
    }
    return false;
  }

  private static Matcher applyRegex(String searchText) {
    if (StringUtils.isNotBlank(searchText)) {
      Matcher matcher = ARTICLE_NUM_PATTERN.matcher(searchText);
      if (matcher.find()) {
        String computedNumber = matcher.group(3);
        if (NUMBER_PATTERN.matcher(computedNumber).find()) {
          return matcher;
        }
      }
    }
    return null;
  }
}
