package fr.gouv.lf.commons.core.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;

public class ArticleUtil {

  private ArticleUtil() {
  }

  private static final Pattern ARTICLE_NUM_PATTERN = Pattern.compile(
    "^(Article|Art|Annexe)?\\s*[-\\*\\.]*\\s*(LO|A|L|R|D)?\\s*[-\\*\\.]*\\s*([0-9A-Z-a-z\\\\-\\\\/\\.]*)",
    Pattern.CASE_INSENSITIVE);

  private static final Pattern NUMBER_PATTERN = Pattern.compile("\\d+");

  public static String computedArticleNum(String searchText) {
    String computedNum = StringUtils.EMPTY;
    Matcher matcher = applyRegex(searchText);
    if (matcher != null && StringUtils.isNotBlank(matcher.group(3))) {
      computedNum = matcher.group(3);
    }
    return computedNum;
  }

  public static String computedArticleLetterNum(String searchText) {
    String computedNum = StringUtils.EMPTY;
    Matcher matcher = applyRegex(searchText);
    if (matcher != null && StringUtils.isNotBlank(matcher.group(2))
      && StringUtils.isNotBlank(matcher.group(3))) {
      computedNum = matcher.group(2) + matcher.group(3);
    }
    return computedNum;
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
