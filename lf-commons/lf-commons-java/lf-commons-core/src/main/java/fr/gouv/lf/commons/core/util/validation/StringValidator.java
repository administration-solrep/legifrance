
package fr.gouv.lf.commons.core.util.validation;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.StringTokenizer;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.text.WordUtils;

import com.google.common.base.Splitter;

import fr.gouv.lf.commons.core.DatePeriod;
import fr.gouv.lf.commons.core.Pair;
import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;

/**
 * Validator for {@code String} value
 *
 * Define several method to validate a {@code CharSequence}
 *
 * This class validate that CharSequence represent - a date - a boolean - an id
 *
 * @author flacreuse
 * @author lreignat
 *
 * @see CommonValidator
 * @see ValidatorFunction
 *
 */
public final class StringValidator {

  private static final String REGEX_ROMAN_NUMERALS = "^(M{0,4})(CM|CD|D?C{0,3})(XC|XL|L?X{0,3})(IX|IV|V?I{0,3})$";

  public abstract static class StringValidatorFunction<T extends CharSequence, U> extends ValidatorFunction<T, U> {
    @Override
    protected boolean missing(T value) {
      return super.missing(value) || StringUtils.isEmpty(value);
    }
  }

  private static final StringValidatorFunction<CharSequence, CharSequence> EMPTY = new StringValidatorFunction<CharSequence, CharSequence>() {
    @Override
    public Pair<Boolean, CharSequence> validate(CharSequence value) {
      return Pair.of(StringUtils.isEmpty(value), value);
    }
  };
  private static final StringValidatorFunction<CharSequence, CharSequence> NOT_EMPTY = new StringValidatorFunction<CharSequence, CharSequence>() {
    @Override
    public Pair<Boolean, CharSequence> validate(CharSequence value) {
      return Pair.of(StringUtils.isNotEmpty(value), value);
    }
  };
  private static final ValidatorFunction<CharSequence, CharSequence> ID = regex("^[a-zA-Z\\d]*$");

  private static final ValidatorFunction<CharSequence, CharSequence> TEXTE = CommonValidator.alwaysTrue();

  private static final ValidatorFunction<CharSequence, Boolean> BOOL = new ValidatorFunction<CharSequence, Boolean>() {
    @Override
    protected Pair<Boolean, Boolean> validate(CharSequence value) {
      if (value == null) {
        return Pair.of(true, false);
      }
      return Pair.of(true, Boolean.valueOf(new StringBuilder(value).toString()));
    }

    @Override
    protected MandatoryMode mandatoryMode() {
      return MandatoryMode.NONE;
    }
  };

  // --- Date validation
  private static final ValidatorFunction<String, Date> DATE = date("dd/MM/yyyy");
  private static final ValidatorFunction<String, Date> DATE_ISO = date("yyyy-MM-dd");
  private static final ValidatorFunction<String, String> DATE_RANGE = new ValidatorFunction<String, String>() {
    @Override
    protected Pair<Boolean, String> validate(String value) {
      if (StringUtils.isNotBlank(value)) {
        List<String> values = Splitter.on(LegifranceDateUtils.DATE_RANGE_SEPARATOR_TRIM).trimResults()
            .splitToList(value);
        if (values.size() == 1) {
          Pair<Boolean, Date> result = DATE.apply(values.get(0));
          DatePeriod period = new DatePeriod(result.getRight(), null);
          return Pair.of(result.getLeft(), period.toString());
        } else if (values.size() == 2) {
          Pair<Boolean, Date> resultStartDate = DATE.apply(values.get(0));
          Pair<Boolean, Date> resultEndDate = DATE.apply(values.get(1));

          DatePeriod period = new DatePeriod(resultStartDate.getRight(), resultEndDate.getRight());
          return Pair.of(resultStartDate.getLeft() && resultEndDate.getLeft(), period.toString());
        }
        return Pair.of(false, null);
      }
      return Pair.of(true, null);
    }
  };

  private static final <T extends CharSequence> ValidatorFunction<T, T> regex(String regex) {
    return regex(Pattern.compile(regex));
  }

  @SuppressWarnings("unchecked")
  public static final <T extends CharSequence> ValidatorFunction<T, T> empty() {
    return (ValidatorFunction<T, T>) EMPTY;
  }

  @SuppressWarnings("unchecked")
  public static final <T extends CharSequence> ValidatorFunction<T, T> notEmpty() {
    return (ValidatorFunction<T, T>) NOT_EMPTY;
  }

  @SuppressWarnings("unchecked")
  public static final <T extends CharSequence> ValidatorFunction<T, T> id() {
    return (ValidatorFunction<T, T>) ID;
  }

  @SuppressWarnings("unchecked")
  public static final <T extends CharSequence> ValidatorFunction<T, T> texte() {
    return (ValidatorFunction<T, T>) TEXTE;
  }

  @SuppressWarnings("unchecked")
  public static final <T extends CharSequence> ValidatorFunction<T, Boolean> bool() {
    return (ValidatorFunction<T, Boolean>) BOOL;
  }

  public static final ValidatorFunction<String, Date> date() {
    return DATE;
  }

  public static final ValidatorFunction<String, String> dateRange() {
    return DATE_RANGE;
  }

  public static final ValidatorFunction<String, Date> dateIso() {
    return DATE_ISO;
  }

  public static final ValidatorFunction<String, Date> date(String pattern) {
    return new ValidatorFunction<String, Date>() {
      @Override
      protected Pair<Boolean, Date> validate(String value) {
        try {
          DateFormat format = new SimpleDateFormat(pattern);
          return Pair.of(true, format.parse(value));
        } catch (ParseException e) {
          return Pair.of(false, null);
        }
      }
    };
  }

  public static final <T extends CharSequence> ValidatorFunction<T, T> regex(Pattern pattern) {
    return new ValidatorFunction<T, T>() {
      @Override
      protected Pair<Boolean, T> validate(T value) {
        return Pair.of(pattern.matcher(value).find(), value);
      }
    };
  }

  private StringValidator() {
    super();
  }

  /**
   *
   * @param originalValue
   * @return
   */
  public static String formatFacetValue(String originalValue) {
    StringTokenizer stringTokenizer = new StringTokenizer(originalValue);
    StringBuilder sb = new StringBuilder();
    if (StringUtils.isEmpty(originalValue)) {
      return sb.toString();
    }
    while (stringTokenizer.hasMoreTokens()) {
      String word = stringTokenizer.nextToken();
      if (!word.matches(REGEX_ROMAN_NUMERALS)) {
        addChainToStringBuilder(treatWord(word, originalValue), sb);
      } else {
        addChainToStringBuilder(word, sb);
      }
    }
    String updatedValue = sb.toString();
    return updatedValue.substring(0, 1).toUpperCase() + updatedValue.substring(1);
  }

  /**
   *
   * @param word
   * @param originalLine
   * @return
   */
  private static String treatWord(String word, String originalLine) {
    final char delimitor = '(';
    String computedWord = "";
    if (StringUtils.isNotEmpty(word)) {
      computedWord = word.toLowerCase();
      if (computedWord.contains("(")) {
        computedWord = WordUtils.capitalize(computedWord, delimitor);
      }
    }
    return computedWord;
  }

  /**
   *
   * @param chain
   * @param stringBuilder
   */
  private static void addChainToStringBuilder(String chain, StringBuilder stringBuilder) {
    if (StringUtils.isNotEmpty(chain)) {
      if (StringUtils.isNotEmpty(stringBuilder.toString())) {
        stringBuilder.append(" ");
        stringBuilder.append(chain);
      } else {
        stringBuilder.append(chain);
      }
    }
  }

  public static boolean isVersionVigueurOrInit(EtatJuridique e) {
    if (e == null || EtatJuridique.VIGUEUR.equals(e)
        || EtatJuridique.INITIALE.equals(e)) {
      return true;
    } else {
      return false;
    }
  }
}
